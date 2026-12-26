package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.firebase.OperationType
import com.example.core.firebase.handleFirestoreError
import com.example.core.time.JalaliCalendar
import com.example.data.ClinicConstants
import com.example.data.model.Appointment
import com.example.data.model.AppointmentStatus
import com.example.data.model.ChildProfile
import com.example.data.model.ClinicSettings
import com.example.data.model.GrowthRecord
import com.example.data.model.InAppReminder
import com.example.data.model.VaccineEvent
import com.example.data.model.VaccineTemplate
import com.example.data.model.VisitSummary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ParentRepository(private val db: FirebaseFirestore) {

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
                handleFirestoreError(fsErr ?: error, op, path)
            }
            throw error
        }

    fun observeChildren(uid: String): Flow<List<ChildProfile>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("children")
                .whereEqualTo("parentUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChildProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .handleStreamError(OperationType.LIST, "children", uid)
        )
    }

    fun observeGrowthRecords(uid: String): Flow<List<GrowthRecord>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("growthRecords")
                .whereEqualTo("parentUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GrowthRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.ageMonths }
                }
                .handleStreamError(OperationType.LIST, "growthRecords", uid)
        )
    }

    fun observeVaccineTemplates(uid: String): Flow<List<VaccineTemplate>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("vaccineTemplates")
                .snapshots()
                .map { snap ->
                    val list = snap.toObjects(VaccineTemplate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    if (list.isNotEmpty()) list.sortedBy { it.sortOrder }
                    else ClinicConstants.SAMPLE_VACCINE_TEMPLATES.map {
                        VaccineTemplate(
                            id = it.id,
                            name = it.name,
                            targetAgeMonths = it.targetAgeMonths,
                            doseLabel = it.doseLabel,
                            description = it.description,
                            sortOrder = it.sortOrder,
                            sampleData = true,
                            verifiedByDoctor = false,
                        )
                    }
                }
                .handleStreamError(OperationType.LIST, "vaccineTemplates", uid)
        )
    }

    fun observeVaccineEvents(uid: String): Flow<List<VaccineEvent>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("vaccineEvents")
                .whereEqualTo("parentUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VaccineEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamError(OperationType.LIST, "vaccineEvents", uid)
        )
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

    fun observeAppointments(uid: String): Flow<List<Appointment>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("appointments")
                .whereEqualTo("parentUid", uid)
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

    fun observeVisits(uid: String): Flow<List<VisitSummary>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("visits")
                .whereEqualTo("parentUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VisitSummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.visitGregorian }
                }
                .handleStreamError(OperationType.LIST, "visits", uid)
        )
    }

    fun observeReminders(uid: String): Flow<List<InAppReminder>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("reminders")
                .whereEqualTo("parentUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(InAppReminder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<InAppReminder> { it.readFlag }.thenByDescending { it.dueJalali })
                }
                .handleStreamError(OperationType.LIST, "reminders", uid)
        )
    }

    // ---- Children CRUD ----
    suspend fun saveChild(
        existingId: String?,
        parentName: String,
        name: String,
        sex: String,
        birthJalali: JalaliCalendar.JalaliDate,
        bloodType: String,
        allergies: String,
        chronicConditions: String,
    ): Result<String> {
        var path = "children"
        return try {
            val uid = requireUserId()
            val birthGreg = JalaliCalendar.jalaliToGregorian(birthJalali.year, birthJalali.month, birthJalali.day)
            val safeName = name.trim().take(80)
            val safeParent = parentName.trim().ifBlank { ClinicConstants.PARENT_KARIMI_NAME }.take(80)
            val safeAllergies = allergies.trim().take(300)
            val safeChronic = chronicConditions.trim().take(300)
            val safeBlood = if (bloodType in ClinicConstants.BLOOD_TYPES) bloodType else "unknown"

            if (existingId.isNullOrBlank()) {
                val ref = db.collection("children").document()
                path = ref.path
                val payload = mapOf(
                    "parentUid" to uid,
                    "parentName" to safeParent,
                    "name" to safeName,
                    "sex" to sex,
                    "birthGregorian" to birthGreg.formattedIso(),
                    "birthJalali" to birthJalali.formattedIso(),
                    "bloodType" to safeBlood,
                    "allergies" to safeAllergies,
                    "chronicConditions" to safeChronic,
                    "demoSeed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
                Result.success(ref.id)
            } else {
                val ref = db.collection("children").document(existingId)
                path = ref.path
                ref.update(
                    mapOf(
                        "parentName" to safeParent,
                        "name" to safeName,
                        "sex" to sex,
                        "birthGregorian" to birthGreg.formattedIso(),
                        "birthJalali" to birthJalali.formattedIso(),
                        "bloodType" to safeBlood,
                        "allergies" to safeAllergies,
                        "chronicConditions" to safeChronic,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                Result.success(existingId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChild(childId: String): Result<Unit> {
        val path = "children/$childId"
        return try {
            requireUserId()
            db.collection("children").document(childId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Growth Records ----
    suspend fun addGrowthRecord(
        child: ChildProfile,
        recordedJalali: JalaliCalendar.JalaliDate,
        weightKg: Double?,
        heightCm: Double?,
        headCm: Double?,
        note: String,
    ): Result<Unit> {
        var path = "growthRecords"
        return try {
            val uid = requireUserId()
            val recGreg = JalaliCalendar.jalaliToGregorian(recordedJalali.year, recordedJalali.month, recordedJalali.day)
            val ageMonths = JalaliCalendar.ageInMonths(child.birthGregorian, recGreg).coerceIn(0.0, 240.0)
            val ref = db.collection("growthRecords").document()
            path = ref.path
            val payload = mutableMapOf<String, Any?>(
                "childId" to child.id,
                "parentUid" to uid,
                "recordedGregorian" to recGreg.formattedIso(),
                "recordedJalali" to recordedJalali.formattedIso(),
                "ageMonths" to ((ageMonths * 10).toInt() / 10.0),
                "weightKg" to weightKg,
                "heightCm" to heightCm,
                "headCm" to headCm,
                "note" to note.trim().take(200).ifBlank { null },
                "demoSeed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGrowthRecord(recordId: String): Result<Unit> {
        val path = "growthRecords/$recordId"
        return try {
            requireUserId()
            db.collection("growthRecords").document(recordId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Vaccine Events ----
    suspend fun toggleVaccineCompleted(
        childId: String,
        vaccineId: String,
        existingEvent: VaccineEvent?,
        completed: Boolean,
        dateJalali: JalaliCalendar.JalaliDate,
    ): Result<Unit> {
        val eventId = existingEvent?.id?.takeIf { it.isNotBlank() } ?: "${childId}_${vaccineId}"
        val path = "vaccineEvents/$eventId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("vaccineEvents").document(eventId)
            val dateGreg = JalaliCalendar.jalaliToGregorian(dateJalali.year, dateJalali.month, dateJalali.day)
            if (existingEvent != null) {
                val updates = mutableMapOf<String, Any?>(
                    "completed" to completed,
                    "completedJalali" to if (completed) dateJalali.formattedIso() else null,
                    "completedGregorian" to if (completed) dateGreg.formattedIso() else null,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "childId" to childId,
                    "parentUid" to uid,
                    "vaccineId" to vaccineId,
                    "completed" to completed,
                    "completedJalali" to if (completed) dateJalali.formattedIso() else null,
                    "completedGregorian" to if (completed) dateGreg.formattedIso() else null,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Appointments (Atomic Transaction + No Double Booking + No Past Dates) ----
    suspend fun bookAppointment(
        child: ChildProfile,
        date: JalaliCalendar.GregorianDate,
        timeHHmm: String,
        reason: String,
    ): Result<String> {
        var path = "appointments"
        return try {
            val uid = requireUserId()
            val parts = timeHHmm.split(":")
            val hh = parts[0].toInt()
            val mm = parts[1].toInt()
            val epochMs = date.toTehranEpochMillis(hh, mm)
            if (epochMs <= System.currentTimeMillis()) {
                return Result.failure(IllegalArgumentException("امکان رزرو نوبت در تاریخ یا ساعت گذشته وجود ندارد."))
            }
            val slotKey = JalaliCalendar.slotKey(date.formattedIso(), timeHHmm)
            val apptRef = db.collection("appointments").document()
            val lockRef = db.collection("slotLocks").document(slotKey)
            path = apptRef.path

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
                        "parentUid" to uid,
                        "parentName" to child.parentName,
                        "gregorianDate" to date.formattedIso(),
                        "jalaliDate" to date.toJalali().formattedIso(),
                        "timeHHmm" to timeHHmm,
                        "slotKey" to slotKey,
                        "slotEpochMillis" to epochMs,
                        "reason" to reason.trim().take(120),
                        "status" to AppointmentStatus.PENDING.key,
                        "demoSeed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    lockRef,
                    mapOf(
                        "appointmentId" to apptRef.id,
                        "parentUid" to uid,
                        "gregorianDate" to date.formattedIso(),
                        "timeHHmm" to timeHHmm,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()

            // Create in-app reminder (best effort)
            createReminderInternal(
                parentUid = uid,
                childId = child.id,
                title = "ثبت نوبت جدید برای ${child.name}",
                message = "نوبت «${reason.trim().take(60)}» برای تاریخ ${date.toJalali().formatted()} ساعت $timeHHmm ثبت شد.",
                type = "appointment",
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

    suspend fun rescheduleAppointment(
        appointment: Appointment,
        newDate: JalaliCalendar.GregorianDate,
        newTimeHHmm: String,
        newReason: String,
    ): Result<Unit> {
        val path = "appointments/${appointment.id}"
        return try {
            val uid = requireUserId()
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
                        "status" to AppointmentStatus.PENDING.key,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                if (newSlotKey != appointment.slotKey) {
                    tx.set(
                        newLockRef,
                        mapOf(
                            "appointmentId" to appointment.id,
                            "parentUid" to uid,
                            "gregorianDate" to newDate.formattedIso(),
                            "timeHHmm" to newTimeHHmm,
                            "createdAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    tx.delete(oldLockRef)
                }
            }.await()

            createReminderInternal(
                parentUid = uid,
                childId = appointment.childId,
                title = "تغییر زمان نوبت ${appointment.childName}",
                message = "نوبت شما به تاریخ ${newDate.toJalali().formatted()} ساعت $newTimeHHmm منتقل شد.",
                type = "appointment",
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
            val uid = requireUserId()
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

            createReminderInternal(
                parentUid = uid,
                childId = appointment.childId,
                title = "لغو نوبت ${appointment.childName}",
                message = "نوبت تاریخ ${appointment.jalaliDate} ساعت ${appointment.timeHHmm} لغو شد.",
                type = "appointment",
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

    // ---- Reminders ----
    suspend fun markReminderRead(reminderId: String): Result<Unit> {
        val path = "reminders/$reminderId"
        return try {
            requireUserId()
            db.collection("reminders").document(reminderId)
                .update(mapOf("readFlag" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun createReminderInternal(
        parentUid: String,
        childId: String?,
        title: String,
        message: String,
        type: String,
        dueJalali: String,
    ) {
        try {
            val ref = db.collection("reminders").document()
            val payload = mutableMapOf<String, Any?>(
                "parentUid" to parentUid,
                "childId" to childId,
                "title" to title.take(100),
                "message" to message.take(400),
                "reminderType" to type,
                "dueJalali" to dueJalali.take(10),
                "readFlag" to false,
                "demoSeed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
        } catch (_: Exception) {
            // Non-blocking notification
        }
    }
}
