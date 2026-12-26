package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.firebase.OperationType
import com.example.core.firebase.handleFirestoreError
import com.example.core.time.JalaliCalendar
import com.example.core.time.toPersianDigits
import com.example.data.ClinicConstants
import com.example.data.model.Appointment
import com.example.data.model.AppointmentStatus
import com.example.data.model.ChildProfile
import com.example.data.model.ClinicSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Secretary data layer strictly scoped to scheduling and clinic configuration.
 * Never reads or writes medical collections (growthRecords, vaccineEvents, visits, visitPrivate)
 * except in the explicit live privacy self-check which asserts PERMISSION_DENIED.
 */
class SecretaryRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید ابتدا وارد شود.")

    private fun <T> Flow<T>.handleStreamError(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            if (auth.currentUser?.uid == uid) {
                val roleChangedAway = if (fsErr?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    try {
                        val serverRole = db.collection("userRoles").document(uid)
                            .get(Source.SERVER).await().getString("role")
                        serverRole != "secretary" && serverRole != "doctor"
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (_: Exception) {
                        false
                    }
                } else false
                if (!roleChangedAway) {
                    handleFirestoreError(fsErr ?: error, op, path)
                }
            }
            throw error
        }

    fun observeClinicSettings(uid: String): Flow<ClinicSettings> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("clinicConfig").document("settings")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(ClinicSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: ClinicSettings()
                    } else {
                        ClinicSettings()
                    }
                }
                .handleStreamError(OperationType.GET, "clinicConfig/settings", uid)
        )
    }

    fun observeChildren(uid: String): Flow<List<ChildProfile>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("children")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChildProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<ChildProfile> { it.parentName }.thenBy { it.name })
                }
                .handleStreamError(OperationType.LIST, "children", uid)
        )
    }

    fun observeAppointments(uid: String): Flow<List<Appointment>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("appointments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Appointment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.slotEpochMillis }
                }
                .handleStreamError(OperationType.LIST, "appointments", uid)
        )
    }

    fun observeLockedTimesForDate(uid: String, gregorianDateIso: String): Flow<Set<String>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("slotLocks")
                .whereEqualTo("gregorianDate", gregorianDateIso)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.getString("timeHHmm") }.toSet()
                }
                .handleStreamError(OperationType.LIST, "slotLocks", uid)
        )
    }

    suspend fun ensureClinicSettings(): Result<Unit> {
        val path = "clinicConfig/settings"
        return try {
            val uid = requireUserId()
            val ref = db.collection("clinicConfig").document("settings")
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "clinicName" to ClinicConstants.CLINIC_NAME,
                        "doctorName" to ClinicConstants.DOCTOR_NAME,
                        "workingDays" to listOf(0, 1, 2, 3, 4), // Sat..Wed
                        "startTimeHHmm" to "09:00",
                        "endTimeHHmm" to "17:00",
                        "slotLengthMinutes" to 20,
                        "holidaysJalali" to emptyList<String>(),
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveClinicSettings(
        clinicName: String,
        doctorName: String,
        workingDays: List<Int>,
        startTimeHHmm: String,
        endTimeHHmm: String,
        slotLengthMinutes: Int,
        holidaysJalali: List<String>,
    ): Result<Unit> {
        val path = "clinicConfig/settings"
        return try {
            val uid = requireUserId()
            val cleanDays = workingDays.filter { it in 0..6 }.distinct().sorted()
            val cleanHolidays = holidaysJalali.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(100)
            val safeClinic = clinicName.trim().take(100)
            val safeDoctor = doctorName.trim().take(80)
            val ref = db.collection("clinicConfig").document("settings")
            val snap = ref.get().await()

            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "clinicName" to safeClinic,
                        "doctorName" to safeDoctor,
                        "workingDays" to cleanDays,
                        "startTimeHHmm" to startTimeHHmm,
                        "endTimeHHmm" to endTimeHHmm,
                        "slotLengthMinutes" to slotLengthMinutes,
                        "holidaysJalali" to cleanHolidays,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "clinicName" to safeClinic,
                        "doctorName" to safeDoctor,
                        "workingDays" to cleanDays,
                        "startTimeHHmm" to startTimeHHmm,
                        "endTimeHHmm" to endTimeHHmm,
                        "slotLengthMinutes" to slotLengthMinutes,
                        "holidaysJalali" to cleanHolidays,
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun bookAppointmentForChild(
        child: ChildProfile,
        date: JalaliCalendar.GregorianDate,
        timeHHmm: String,
        reason: String,
        confirmedImmediately: Boolean,
    ): Result<String> {
        var path = "appointments"
        return try {
            requireUserId()
            val parts = timeHHmm.split(":")
            val hh = parts[0].toInt()
            val mm = parts[1].toInt()
            val epochMs = date.toTehranEpochMillis(hh, mm)
            if (epochMs <= System.currentTimeMillis()) {
                return Result.failure(IllegalArgumentException("امکان رزرو نوبت در زمان گذشته وجود ندارد."))
            }
            val slotKey = JalaliCalendar.slotKey(date.formattedIso(), timeHHmm)
            val apptRef = db.collection("appointments").document()
            val lockRef = db.collection("slotLocks").document(slotKey)
            path = apptRef.path
            val status = if (confirmedImmediately) AppointmentStatus.CONFIRMED else AppointmentStatus.PENDING

            db.runTransaction { tx ->
                val lockSnap = tx.get(lockRef)
                if (lockSnap.exists()) {
                    throw FirebaseFirestoreException(
                        "این ساعت قبلاً رزرو شده است.",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS,
                    )
                }
                tx.set(
                    apptRef,
                    mapOf(
                        "childId" to child.id,
                        "childName" to child.name,
                        "parentUid" to child.parentUid,
                        "parentName" to child.parentName,
                        "gregorianDate" to date.formattedIso(),
                        "jalaliDate" to date.toJalali().formattedIso(),
                        "timeHHmm" to timeHHmm,
                        "slotKey" to slotKey,
                        "slotEpochMillis" to epochMs,
                        "reason" to reason.trim().take(120),
                        "status" to status.key,
                        "demoSeed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    lockRef,
                    mapOf(
                        "appointmentId" to apptRef.id,
                        "parentUid" to child.parentUid,
                        "gregorianDate" to date.formattedIso(),
                        "timeHHmm" to timeHHmm,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()

            createReminderBestEffort(
                parentUid = child.parentUid,
                childId = child.id,
                title = "ثبت نوبت برای ${child.name} توسط منشی",
                message = "نوبت «${reason.trim().take(60)}» برای تاریخ ${date.toJalali().formatted()} ساعت ${timeHHmm.toPersianDigits()} ثبت شد (${status.labelFa}).",
                dueJalali = date.toJalali().formattedIso(),
            )
            Result.success(apptRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun confirmAppointment(appointment: Appointment): Result<Unit> {
        val path = "appointments/${appointment.id}"
        return try {
            requireUserId()
            db.collection("appointments").document(appointment.id)
                .update(
                    mapOf(
                        "status" to AppointmentStatus.CONFIRMED.key,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()

            createReminderBestEffort(
                parentUid = appointment.parentUid,
                childId = appointment.childId,
                title = "تأیید نوبت ${appointment.childName}",
                message = "نوبت تاریخ ${appointment.jalaliDate.toPersianDigits()} ساعت ${appointment.timeHHmm.toPersianDigits()} توسط منشی تأیید شد.",
                dueJalali = appointment.jalaliDate,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun moveAppointment(
        appointment: Appointment,
        newDate: JalaliCalendar.GregorianDate,
        newTimeHHmm: String,
        newReason: String,
    ): Result<Unit> {
        val path = "appointments/${appointment.id}"
        return try {
            requireUserId()
            val parts = newTimeHHmm.split(":")
            val hh = parts[0].toInt()
            val mm = parts[1].toInt()
            val newEpochMs = newDate.toTehranEpochMillis(hh, mm)
            if (newEpochMs <= System.currentTimeMillis()) {
                return Result.failure(IllegalArgumentException("امکان انتقال نوبت به زمان گذشته وجود ندارد."))
            }
            val newSlotKey = JalaliCalendar.slotKey(newDate.formattedIso(), newTimeHHmm)
            val apptRef = db.collection("appointments").document(appointment.id)
            val oldLockRef = db.collection("slotLocks").document(appointment.slotKey)
            val newLockRef = db.collection("slotLocks").document(newSlotKey)

            db.runTransaction { tx ->
                if (newSlotKey != appointment.slotKey) {
                    val newLockSnap = tx.get(newLockRef)
                    if (newLockSnap.exists()) {
                        throw FirebaseFirestoreException(
                            "این ساعت قبلاً رزرو شده است.",
                            FirebaseFirestoreException.Code.ALREADY_EXISTS,
                        )
                    }
                }
                tx.update(
                    apptRef,
                    mapOf(
                        "gregorianDate" to newDate.formattedIso(),
                        "jalaliDate" to newDate.toJalali().formattedIso(),
                        "timeHHmm" to newTimeHHmm,
                        "slotKey" to newSlotKey,
                        "slotEpochMillis" to newEpochMs,
                        "reason" to newReason.trim().take(120),
                        "status" to AppointmentStatus.CONFIRMED.key,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                if (newSlotKey != appointment.slotKey) {
                    tx.set(
                        newLockRef,
                        mapOf(
                            "appointmentId" to appointment.id,
                            "parentUid" to appointment.parentUid,
                            "gregorianDate" to newDate.formattedIso(),
                            "timeHHmm" to newTimeHHmm,
                            "createdAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    tx.delete(oldLockRef)
                }
            }.await()

            createReminderBestEffort(
                parentUid = appointment.parentUid,
                childId = appointment.childId,
                title = "جابه‌جایی نوبت ${appointment.childName}",
                message = "نوبت شما توسط منشی به تاریخ ${newDate.toJalali().formatted()} ساعت ${newTimeHHmm.toPersianDigits()} منتقل و تأیید شد.",
                dueJalali = newDate.toJalali().formattedIso(),
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelAppointment(appointment: Appointment): Result<Unit> {
        val path = "appointments/${appointment.id}"
        return try {
            requireUserId()
            val apptRef = db.collection("appointments").document(appointment.id)
            val lockRef = db.collection("slotLocks").document(appointment.slotKey)
            db.runTransaction { tx ->
                val lockSnap = tx.get(lockRef)
                tx.update(
                    apptRef,
                    mapOf(
                        "status" to AppointmentStatus.CANCELLED.key,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                if (lockSnap.exists()) {
                    tx.delete(lockRef)
                }
            }.await()

            createReminderBestEffort(
                parentUid = appointment.parentUid,
                childId = appointment.childId,
                title = "لغو نوبت ${appointment.childName}",
                message = "نوبت تاریخ ${appointment.jalaliDate.toPersianDigits()} ساعت ${appointment.timeHHmm.toPersianDigits()} توسط منشی لغو شد.",
                dueJalali = appointment.jalaliDate,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun runPrivacySelfCheck(): List<SecurityCheckItem> {
        val checks = mutableListOf<Pair<String, String>>()
        checks += "یادداشت‌های خصوصی پزشک (visitPrivate)" to "visitPrivate"
        checks += "سوابق ویزیت و نسخه‌ها (visits)" to "visits"
        checks += "ثبت‌های رشد کودک (growthRecords)" to "growthRecords"

        return checks.map { (title, collection) ->
            try {
                db.collection(collection).limit(1).get().await()
                SecurityCheckItem(
                    titleFa = title,
                    passed = false,
                    detailFa = "هشدار: دسترسی خواندن به این مجموعه مسدود نشده است.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    SecurityCheckItem(
                        titleFa = title,
                        passed = true,
                        detailFa = "مسدود در پایگاه‌داده (PERMISSION_DENIED)",
                    )
                } else {
                    SecurityCheckItem(
                        titleFa = title,
                        passed = false,
                        detailFa = "خطای غیرمنتظره: ${e.code.name}",
                    )
                }
            } catch (e: Exception) {
                SecurityCheckItem(
                    titleFa = title,
                    passed = false,
                    detailFa = "خطا در بررسی دسترسی",
                )
            }
        }
    }

    private suspend fun createReminderBestEffort(
        parentUid: String,
        childId: String?,
        title: String,
        message: String,
        dueJalali: String,
    ) {
        try {
            val ref = db.collection("reminders").document()
            val payload = mutableMapOf<String, Any?>(
                "parentUid" to parentUid,
                "childId" to childId,
                "title" to title.take(100),
                "message" to message.take(400),
                "reminderType" to "appointment",
                "dueJalali" to dueJalali.take(10),
                "readFlag" to false,
                "demoSeed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
        } catch (_: Exception) {
            // Best-effort in-app reminder
        }
    }
}
