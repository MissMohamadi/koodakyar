package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.firebase.OperationType
import com.example.core.firebase.handleFirestoreError
import com.example.core.time.JalaliCalendar
import com.example.data.ClinicConstants
import com.example.data.model.AppRole
import com.example.data.model.Appointment
import com.example.data.model.ChildProfile
import com.example.data.model.ClinicSettings
import com.example.data.model.UserRoleProfile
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
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class SecurityCheckItem(
    val titleFa: String,
    val detailFa: String,
    val passed: Boolean,
)

data class FoundationOverview(
    val childrenCount: Int = 0,
    val appointmentsCount: Int = 0,
    val visitsCount: Int = 0,
    val privateNotesCount: Int = 0,
    val unreadRemindersCount: Int = 0,
    val vaccineTemplatesCount: Int = 0,
    val clinicSettings: ClinicSettings? = null,
    val sampleChildren: List<ChildProfile> = emptyList(),
    val sampleAppointments: List<Appointment> = emptyList(),
)

class ClinicFoundationRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید ابتدا با حساب گوگل وارد شود.")

    fun observeUserRole(uid: String): Flow<UserRoleProfile?> = flow {
        require(uid.isNotBlank()) { "شناسه کاربر نامعتبر است." }
        val path = "userRoles/$uid"
        val docRef = db.collection("userRoles").document(uid)
        // Prefer server role on startup to prevent stale cached role from mounting wrong shell
        try {
            val serverSnap = docRef.get(Source.SERVER).await()
            emit(
                if (serverSnap.exists()) {
                    serverSnap.toObject(UserRoleProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Offline or transient error: fall through to real-time snapshots()
        }
        emitAll(
            docRef
                .snapshots()
                .filter { snap -> !snap.metadata.hasPendingWrites() && !snap.metadata.isFromCache }
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserRoleProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setActiveDemoRole(role: AppRole, email: String?): Result<Unit> {
        var path = "userRoles/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("userRoles").document(uid)
            path = ref.path
            val displayName = when (role) {
                AppRole.PARENT -> ClinicConstants.PARENT_KARIMI_NAME
                AppRole.DOCTOR -> ClinicConstants.DOCTOR_NAME
                AppRole.SECRETARY -> ClinicConstants.SECRETARY_NAME
            }
            val demoKey = if (role == AppRole.PARENT) ClinicConstants.PARENT_KARIMI_KEY else ""
            val existing = ref.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "role" to role.key,
                    "displayName" to displayName,
                    "demoParentKey" to demoKey,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (!email.isNullOrBlank()) updates["email"] = email.take(120)
                ref.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "uid" to uid,
                    "role" to role.key,
                    "displayName" to displayName,
                    "email" to email?.take(120),
                    "demoParentKey" to demoKey,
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

    suspend fun seedForRole(role: AppRole): Result<Unit> {
        var currentStep = "seed/${role.key}"
        return try {
            val uid = requireUserId()
            when (role) {
                AppRole.PARENT -> {
                    currentStep = "seed/parentData"
                    seedParentData(uid)
                }
                AppRole.DOCTOR -> {
                    currentStep = "seed/clinicSettings"
                    seedClinicSettings(uid)
                    currentStep = "seed/vaccineTemplates"
                    seedVaccineTemplates()
                    currentStep = "seed/parentData"
                    seedParentData(uid)
                    currentStep = "seed/doctorFamilies"
                    seedDoctorClinicFamilies(uid)
                }
                AppRole.SECRETARY -> {
                    currentStep = "seed/clinicSettings"
                    seedClinicSettings(uid)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentStep)
            Result.failure(e)
        }
    }

    private suspend fun seedClinicSettings(uid: String) {
        val ref = db.collection("clinicConfig").document("settings")
        if (ref.get().await().exists()) return
        val payload = mapOf(
            "clinicName" to ClinicConstants.CLINIC_NAME,
            "doctorName" to ClinicConstants.DOCTOR_NAME,
            "workingDays" to listOf(0, 1, 2, 3, 4), // Sat..Wed
            "startTimeHHmm" to "09:00",
            "endTimeHHmm" to "17:00",
            "slotLengthMinutes" to 20,
            "holidaysJalali" to listOf("1405/11/22", "1405/12/29"),
            "updatedByUid" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        ref.set(payload).await()
    }

    private suspend fun seedVaccineTemplates() {
        val existingSnap = db.collection("vaccineTemplates").limit(1).get().await()
        if (!existingSnap.isEmpty) return
        val batch = db.batch()
        ClinicConstants.SAMPLE_VACCINE_TEMPLATES.forEach { v ->
            val ref = db.collection("vaccineTemplates").document(v.id)
            batch.set(
                ref,
                mapOf(
                    "name" to v.name,
                    "targetAgeMonths" to v.targetAgeMonths,
                    "doseLabel" to v.doseLabel,
                    "description" to v.description,
                    "sortOrder" to v.sortOrder,
                    "sampleData" to true,
                    "verifiedByDoctor" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        batch.commit().await()
    }

    private suspend fun seedParentData(uid: String) {
        val artinId = "seed_child_artin_${uid.take(8)}"
        val baranId = "seed_child_baran_${uid.take(8)}"
        val artinRef = db.collection("children").document(artinId)
        if (artinRef.get().await().exists()) return

        val today = JalaliCalendar.todayTehran()
        val artinBirth = today.plusDays(-122) // ~4 months
        val baranBirth = today.plusDays(-730) // ~2 years

        // 1. Seed 2 children belonging to active Parent UID
        val childBatch = db.batch()
        childBatch.set(
            artinRef,
            mapOf(
                "parentUid" to uid,
                "parentName" to ClinicConstants.PARENT_KARIMI_NAME,
                "name" to "آرتین کریمی",
                "sex" to "boy",
                "birthGregorian" to artinBirth.formattedIso(),
                "birthJalali" to artinBirth.toJalali().formattedIso(),
                "bloodType" to "A+",
                "allergies" to "حساسیت خفیف به پروتئین گاوی",
                "chronicConditions" to "ندارد",
                "demoSeed" to true,
                "demoParentKey" to ClinicConstants.PARENT_KARIMI_KEY,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        childBatch.set(
            db.collection("children").document(baranId),
            mapOf(
                "parentUid" to uid,
                "parentName" to ClinicConstants.PARENT_KARIMI_NAME,
                "name" to "باران کریمی",
                "sex" to "girl",
                "birthGregorian" to baranBirth.formattedIso(),
                "birthJalali" to baranBirth.toJalali().formattedIso(),
                "bloodType" to "O+",
                "allergies" to "ندارد",
                "chronicConditions" to "ندارد",
                "demoSeed" to true,
                "demoParentKey" to ClinicConstants.PARENT_KARIMI_KEY,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        childBatch.commit().await()

        // 2. Growth records (after children exist so parent get() rule passes)
        val growthBatch = db.batch()
        val artinGrowth = listOf(
            Triple(-122, 0.0, Triple(3.3, 50.0, 34.5)),
            Triple(-92, 1.0, Triple(4.4, 54.5, 37.2)),
            Triple(-62, 2.0, Triple(5.5, 58.2, 39.0)),
            Triple(-2, 4.0, Triple(6.9, 63.5, 41.4)),
        )
        artinGrowth.forEachIndexed { idx, (offset, ageM, vals) ->
            val d = today.plusDays(offset)
            growthBatch.set(
                db.collection("growthRecords").document("gr_artin_${uid.take(6)}_$idx"),
                mapOf(
                    "childId" to artinId,
                    "parentUid" to uid,
                    "recordedGregorian" to d.formattedIso(),
                    "recordedJalali" to d.toJalali().formattedIso(),
                    "ageMonths" to ageM,
                    "weightKg" to vals.first,
                    "heightCm" to vals.second,
                    "headCm" to vals.third,
                    "note" to "پایش رشد دوره‌ای",
                    "demoSeed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        val baranGrowth = listOf(
            Triple(-730, 0.0, Triple(3.1, 49.0, 33.8)),
            Triple(-550, 6.0, Triple(7.2, 65.5, 42.1)),
            Triple(-365, 12.0, Triple(9.1, 74.0, 45.0)),
            Triple(-10, 24.0, Triple(12.0, 86.2, 47.6)),
        )
        baranGrowth.forEachIndexed { idx, (offset, ageM, vals) ->
            val d = today.plusDays(offset)
            growthBatch.set(
                db.collection("growthRecords").document("gr_baran_${uid.take(6)}_$idx"),
                mapOf(
                    "childId" to baranId,
                    "parentUid" to uid,
                    "recordedGregorian" to d.formattedIso(),
                    "recordedJalali" to d.toJalali().formattedIso(),
                    "ageMonths" to ageM,
                    "weightKg" to vals.first,
                    "heightCm" to vals.second,
                    "headCm" to vals.third,
                    "note" to "پایش رشد دوره‌ای",
                    "demoSeed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        growthBatch.commit().await()

        // 3. Past completed vaccine events for Artin
        val vacBatch = db.batch()
        listOf("vac_birth_bcg", "vac_birth_hepb", "vac_birth_opv", "vac_2m_penta", "vac_2m_opv").forEachIndexed { idx, vid ->
            val d = if (idx < 3) artinBirth else artinBirth.plusDays(60)
            vacBatch.set(
                db.collection("vaccineEvents").document("ve_artin_${uid.take(6)}_$idx"),
                mapOf(
                    "childId" to artinId,
                    "parentUid" to uid,
                    "vaccineId" to vid,
                    "completed" to true,
                    "completedGregorian" to d.formattedIso(),
                    "completedJalali" to d.toJalali().formattedIso(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        vacBatch.commit().await()

        // 4. Appointments: 1 past completed + 1 future booked atomically with slotLock
        val pastDate = today.plusDays(-7)
        val pastApptId = "appt_artin_past_${uid.take(6)}"
        db.collection("appointments").document(pastApptId).set(
            mapOf(
                "childId" to artinId,
                "childName" to "آرتین کریمی",
                "parentUid" to uid,
                "parentName" to ClinicConstants.PARENT_KARIMI_NAME,
                "gregorianDate" to pastDate.formattedIso(),
                "jalaliDate" to pastDate.toJalali().formattedIso(),
                "timeHHmm" to "10:00",
                "slotKey" to JalaliCalendar.slotKey(pastDate.formattedIso(), "10:00"),
                "slotEpochMillis" to pastDate.toTehranEpochMillis(10, 0),
                "reason" to "معاینه و پایش رشد دوره‌ای",
                "status" to "completed",
                "demoSeed" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        ).await()

        tryBookSeedAppointment(
            apptId = "appt_artin_next_${uid.take(6)}",
            childId = artinId,
            childName = "آرتین کریمی",
            parentUid = uid,
            parentName = ClinicConstants.PARENT_KARIMI_NAME,
            date = today.plusDays(2),
            timeHHmm = "10:20",
            reason = "واکسیناسیون",
            status = "confirmed",
        )

        // 5. Parent-visible Visit summary
        val visitId = "visit_artin_past_${uid.take(6)}"
        db.collection("visits").document(visitId).set(
            mapOf(
                "childId" to artinId,
                "childName" to "آرتین کریمی",
                "parentUid" to uid,
                "appointmentId" to pastApptId,
                "visitGregorian" to pastDate.formattedIso(),
                "visitJalali" to pastDate.toJalali().formattedIso(),
                "symptoms" to "بی‌قراری شبانه و گرفتگی خفیف بینی",
                "parentInstructions" to "شست‌وشوی ملایم بینی با سرم شست‌وشو قبل از شیر خوردن و حفظ دمای متعادل اتاق.",
                "medicinesText" to "قطره سدیم کلراید ۰.۹ درصد — حسب دستور پزشک در معاینه",
                "doctorName" to ClinicConstants.DOCTOR_NAME,
                "demoSeed" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        ).await()

        // 6. In-app reminders
        val remBatch = db.batch()
        val rem1Date = today.plusDays(2).toJalali().formattedIso()
        remBatch.set(
            db.collection("reminders").document("rem_appt_${uid.take(6)}"),
            mapOf(
                "parentUid" to uid,
                "childId" to artinId,
                "title" to "یادآور نوبت معاینه آرتین",
                "message" to "نوبت واکسیناسیون آرتین کریمی ساعت ۱۰:۲۰ در مطب کودک‌یار ثبت شده است.",
                "reminderType" to "appointment",
                "dueJalali" to rem1Date,
                "readFlag" to false,
                "demoSeed" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        remBatch.set(
            db.collection("reminders").document("rem_vac_${uid.take(6)}"),
            mapOf(
                "parentUid" to uid,
                "childId" to artinId,
                "title" to "واکسن ۴ ماهگی آرتین",
                "message" to "زمان تقریبی واکسن پنتاوالان نوبت دوم (نیاز به تأیید پزشک).",
                "reminderType" to "vaccine",
                "dueJalali" to today.toJalali().formattedIso(),
                "readFlag" to false,
                "demoSeed" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        remBatch.commit().await()
    }

    private suspend fun seedDoctorClinicFamilies(doctorUid: String) {
        val nimaRef = db.collection("children").document("seed_child_nima")
        if (!nimaRef.get().await().exists()) {
            val today = JalaliCalendar.todayTehran()
            val batch = db.batch()
            // Family 2: Ahmadi (2 children)
            batch.set(
                nimaRef,
                mapOf(
                    "parentUid" to ClinicConstants.SEED_PARENT_AHMADI_UID,
                    "parentName" to ClinicConstants.SEED_PARENT_AHMADI_NAME,
                    "name" to "نیما احمدی",
                    "sex" to "boy",
                    "birthGregorian" to today.plusDays(-365).formattedIso(),
                    "birthJalali" to today.plusDays(-365).toJalali().formattedIso(),
                    "bloodType" to "B+",
                    "allergies" to "ندارد",
                    "chronicConditions" to "ندارد",
                    "demoSeed" to true,
                    "demoParentKey" to "parent_ahmadi",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                db.collection("children").document("seed_child_nazanin"),
                mapOf(
                    "parentUid" to ClinicConstants.SEED_PARENT_AHMADI_UID,
                    "parentName" to ClinicConstants.SEED_PARENT_AHMADI_NAME,
                    "name" to "نازنین احمدی",
                    "sex" to "girl",
                    "birthGregorian" to today.plusDays(-1460).formattedIso(),
                    "birthJalali" to today.plusDays(-1460).toJalali().formattedIso(),
                    "bloodType" to "B+",
                    "allergies" to "حساسیت به بادام‌زمینی",
                    "chronicConditions" to "آسم خفیف فصلی",
                    "demoSeed" to true,
                    "demoParentKey" to "parent_ahmadi",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            // Family 3: Hosseini (1 child)
            batch.set(
                db.collection("children").document("seed_child_rayan"),
                mapOf(
                    "parentUid" to ClinicConstants.SEED_PARENT_HOSSEINI_UID,
                    "parentName" to ClinicConstants.SEED_PARENT_HOSSEINI_NAME,
                    "name" to "رایان حسینی",
                    "sex" to "boy",
                    "birthGregorian" to today.plusDays(-215).formattedIso(),
                    "birthJalali" to today.plusDays(-215).toJalali().formattedIso(),
                    "bloodType" to "O-",
                    "allergies" to "ندارد",
                    "chronicConditions" to "ندارد",
                    "demoSeed" to true,
                    "demoParentKey" to "parent_hosseini",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()

            // Seed 2 weeks of appointments (past completed + future confirmed/pending)
            val pastOffsets = listOf(-6, -4, -2)
            pastOffsets.forEachIndexed { idx, offset ->
                val d = today.plusDays(offset)
                val (cid, cname, puid, pname) = when (idx) {
                    0 -> listOf("seed_child_nima", "نیما احمدی", ClinicConstants.SEED_PARENT_AHMADI_UID, ClinicConstants.SEED_PARENT_AHMADI_NAME)
                    1 -> listOf("seed_child_nazanin", "نازنین احمدی", ClinicConstants.SEED_PARENT_AHMADI_UID, ClinicConstants.SEED_PARENT_AHMADI_NAME)
                    else -> listOf("seed_child_rayan", "رایان حسینی", ClinicConstants.SEED_PARENT_HOSSEINI_UID, ClinicConstants.SEED_PARENT_HOSSEINI_NAME)
                }
                val time = listOf("09:40", "11:00", "15:20")[idx]
                db.collection("appointments").document("seed_appt_past_$idx").set(
                    mapOf(
                        "childId" to cid,
                        "childName" to cname,
                        "parentUid" to puid,
                        "parentName" to pname,
                        "gregorianDate" to d.formattedIso(),
                        "jalaliDate" to d.toJalali().formattedIso(),
                        "timeHHmm" to time,
                        "slotKey" to JalaliCalendar.slotKey(d.formattedIso(), time),
                        "slotEpochMillis" to d.toTehranEpochMillis(time.substring(0, 2).toInt(), time.substring(3, 5).toInt()),
                        "reason" to ClinicConstants.APPOINTMENT_REASONS[idx],
                        "status" to "completed",
                        "demoSeed" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }

            // Future 2-week spread
            val futureSlots = listOf(
                Triple(1, "09:20", "confirmed"),
                Triple(1, "10:00", "pending"),
                Triple(3, "11:20", "confirmed"),
                Triple(4, "16:00", "pending"),
                Triple(6, "09:40", "confirmed"),
                Triple(8, "10:40", "pending"),
            )
            futureSlots.forEachIndexed { idx, (dayOffset, time, status) ->
                val (cid, cname, puid, pname) = when (idx % 3) {
                    0 -> listOf("seed_child_nima", "نیما احمدی", ClinicConstants.SEED_PARENT_AHMADI_UID, ClinicConstants.SEED_PARENT_AHMADI_NAME)
                    1 -> listOf("seed_child_nazanin", "نازنین احمدی", ClinicConstants.SEED_PARENT_AHMADI_UID, ClinicConstants.SEED_PARENT_AHMADI_NAME)
                    else -> listOf("seed_child_rayan", "رایان حسینی", ClinicConstants.SEED_PARENT_HOSSEINI_UID, ClinicConstants.SEED_PARENT_HOSSEINI_NAME)
                }
                tryBookSeedAppointment(
                    apptId = "seed_appt_future_$idx",
                    childId = cid,
                    childName = cname,
                    parentUid = puid,
                    parentName = pname,
                    date = today.plusDays(dayOffset),
                    timeHHmm = time,
                    reason = ClinicConstants.APPOINTMENT_REASONS[idx % ClinicConstants.APPOINTMENT_REASONS.size],
                    status = status,
                )
            }

            // Sample visit + DOCTOR-ONLY private clinical diagnosis & note
            val sampleVisitId = "seed_visit_nazanin_1"
            val visitDate = today.plusDays(-4)
            db.collection("visits").document(sampleVisitId).set(
                mapOf(
                    "childId" to "seed_child_nazanin",
                    "childName" to "نازنین احمدی",
                    "parentUid" to ClinicConstants.SEED_PARENT_AHMADI_UID,
                    "appointmentId" to "seed_appt_past_1",
                    "visitGregorian" to visitDate.formattedIso(),
                    "visitJalali" to visitDate.toJalali().formattedIso(),
                    "symptoms" to "سرفه خشک شبانه و آبریزش بینی",
                    "parentInstructions" to "پرهیز از دود و گردوغبار، استفاده از بخور سرد و مراجعه مجدد در صورت تنگی نفس.",
                    "medicinesText" to "شربت سیتریزین — دوز و زمان مصرف طبق نسخه پزشک",
                    "doctorName" to ClinicConstants.DOCTOR_NAME,
                    "demoSeed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()

            db.collection("visitPrivate").document(sampleVisitId).set(
                mapOf(
                    "visitId" to sampleVisitId,
                    "childId" to "seed_child_nazanin",
                    "doctorUid" to doctorUid,
                    "diagnosis" to "تشدید خفیف آلرژی فصلی همراه با رینیت (فقط پزشک)",
                    "privateNote" to "یادداشت محرمانه پزشک: سابقه آسم فصلی در خانواده بررسی شد؛ در ویزیت بعدی پیک‌فلو چک شود.",
                    "demoSeed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }

        // Ensure Artin's past visit also has a doctor-only private note for testing cross-role privacy
        val artinVisitId = "visit_artin_past_${doctorUid.take(6)}"
        val artinPrivRef = db.collection("visitPrivate").document(artinVisitId)
        if (!artinPrivRef.get().await().exists()) {
            artinPrivRef.set(
                mapOf(
                    "visitId" to artinVisitId,
                    "childId" to "seed_child_artin_${doctorUid.take(8)}",
                    "doctorUid" to doctorUid,
                    "diagnosis" to "احتقان ساده تنفسی نوزادی — محرمانه",
                    "privateNote" to "یادداشت خصوصی پزشک: این متن نباید هرگز توسط والد یا منشی قابل مشاهده باشد.",
                    "demoSeed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    private suspend fun tryBookSeedAppointment(
        apptId: String,
        childId: String,
        childName: String,
        parentUid: String,
        parentName: String,
        date: JalaliCalendar.GregorianDate,
        timeHHmm: String,
        reason: String,
        status: String,
    ) {
        val slotKey = JalaliCalendar.slotKey(date.formattedIso(), timeHHmm)
        val hh = timeHHmm.substring(0, 2).toInt()
        val mm = timeHHmm.substring(3, 5).toInt()
        val epochMs = date.toTehranEpochMillis(hh, mm)
        if (epochMs <= System.currentTimeMillis()) return

        val lockRef = db.collection("slotLocks").document(slotKey)
        if (lockRef.get().await().exists()) return
        val apptRef = db.collection("appointments").document(apptId)
        if (apptRef.get().await().exists()) return

        try {
            val batch = db.batch()
            batch.set(
                apptRef,
                mapOf(
                    "childId" to childId,
                    "childName" to childName,
                    "parentUid" to parentUid,
                    "parentName" to parentName,
                    "gregorianDate" to date.formattedIso(),
                    "jalaliDate" to date.toJalali().formattedIso(),
                    "timeHHmm" to timeHHmm,
                    "slotKey" to slotKey,
                    "slotEpochMillis" to epochMs,
                    "reason" to reason,
                    "status" to status,
                    "demoSeed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                lockRef,
                mapOf(
                    "appointmentId" to apptId,
                    "parentUid" to parentUid,
                    "gregorianDate" to date.formattedIso(),
                    "timeHHmm" to timeHHmm,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Skip duplicate lock gracefully during idempotent demo seeding
        }
    }

    suspend fun loadOverview(role: AppRole): Result<FoundationOverview> {
        return try {
            val uid = requireUserId()
            val settingsSnap = try {
                db.collection("clinicConfig").document("settings").get().await()
            } catch (_: Exception) {
                null
            }
            val settings = settingsSnap?.takeIf { it.exists() }
                ?.toObject(ClinicSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

            val vacCount = try {
                db.collection("vaccineTemplates").get().await().size()
            } catch (_: Exception) {
                0
            }

            when (role) {
                AppRole.PARENT -> {
                    val childrenSnap = db.collection("children").whereEqualTo("parentUid", uid).get().await()
                    val apptSnap = db.collection("appointments").whereEqualTo("parentUid", uid).get().await()
                    val visitsSnap = db.collection("visits").whereEqualTo("parentUid", uid).get().await()
                    val remSnap = db.collection("reminders")
                        .whereEqualTo("parentUid", uid)
                        .whereEqualTo("readFlag", false)
                        .get().await()
                    Result.success(
                        FoundationOverview(
                            childrenCount = childrenSnap.size(),
                            appointmentsCount = apptSnap.size(),
                            visitsCount = visitsSnap.size(),
                            privateNotesCount = 0,
                            unreadRemindersCount = remSnap.size(),
                            vaccineTemplatesCount = vacCount,
                            clinicSettings = settings,
                            sampleChildren = childrenSnap.toObjects(ChildProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                            sampleAppointments = apptSnap.toObjects(Appointment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                .sortedBy { it.slotEpochMillis },
                        )
                    )
                }
                AppRole.DOCTOR -> {
                    val childrenSnap = db.collection("children").get().await()
                    val apptSnap = db.collection("appointments").get().await()
                    val visitsSnap = db.collection("visits").get().await()
                    val privSnap = db.collection("visitPrivate").get().await()
                    Result.success(
                        FoundationOverview(
                            childrenCount = childrenSnap.size(),
                            appointmentsCount = apptSnap.size(),
                            visitsCount = visitsSnap.size(),
                            privateNotesCount = privSnap.size(),
                            vaccineTemplatesCount = vacCount,
                            clinicSettings = settings,
                            sampleChildren = childrenSnap.toObjects(ChildProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                            sampleAppointments = apptSnap.toObjects(Appointment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                .sortedBy { it.slotEpochMillis },
                        )
                    )
                }
                AppRole.SECRETARY -> {
                    val childrenSnap = db.collection("children").get().await()
                    val apptSnap = db.collection("appointments").get().await()
                    Result.success(
                        FoundationOverview(
                            childrenCount = childrenSnap.size(),
                            appointmentsCount = apptSnap.size(),
                            visitsCount = 0,
                            privateNotesCount = 0,
                            vaccineTemplatesCount = vacCount,
                            clinicSettings = settings,
                            sampleChildren = childrenSnap.toObjects(ChildProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                            sampleAppointments = apptSnap.toObjects(Appointment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                .sortedBy { it.slotEpochMillis },
                        )
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "overview/${role.key}")
            Result.failure(e)
        }
    }

    /**
     * Live probe against Firestore Security Rules so the user can verify
     * database-enforced access control (not just hidden UI elements).
     */
    suspend fun runLiveSecurityAudit(role: AppRole): List<SecurityCheckItem> {
        val checks = mutableListOf<SecurityCheckItem>()

        // 1. Check /visitPrivate access
        val privateResult = try {
            db.collection("visitPrivate").limit(1).get().await()
            "ALLOWED"
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) "DENIED" else "ERR"
        } catch (_: Exception) {
            "ERR"
        }
        val expectedPrivate = if (role == AppRole.DOCTOR) "ALLOWED" else "DENIED"
        checks.add(
            SecurityCheckItem(
                titleFa = "دسترسی به یادداشت خصوصی پزشک و تشخیص",
                detailFa = if (role == AppRole.DOCTOR) {
                    if (privateResult == "ALLOWED") "مجاز برای پزشک (تأیید‌شده توسط پایگاه‌داده)" else "خطا: دسترسی پزشک مسدود شد"
                } else {
                    if (privateResult == "DENIED") "مسدود توسط قوانین Firestore (PERMISSION_DENIED)" else "وضعیت غیرمنتظره: $privateResult"
                },
                passed = privateResult == expectedPrivate,
            )
        )

        // 2. Check unfiltered /children read for Parent
        val allChildrenResult = try {
            db.collection("children").limit(1).get().await()
            "ALLOWED"
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) "DENIED" else "ERR"
        } catch (_: Exception) {
            "ERR"
        }
        val expectedAllChildren = if (role == AppRole.PARENT) "DENIED" else "ALLOWED"
        checks.add(
            SecurityCheckItem(
                titleFa = "خواندن بدون فیلتر پرونده تمام کودکان",
                detailFa = if (role == AppRole.PARENT) {
                    if (allChildrenResult == "DENIED") "مسدود توسط قوانین Firestore — والد فقط فرزندان خودش را می‌بیند" else "خطای امنیتی!"
                } else {
                    if (allChildrenResult == "ALLOWED") "مجاز برای کادر مطب" else "خطا: دسترسی مسدود شد"
                },
                passed = allChildrenResult == expectedAllChildren,
            )
        )

        // 3. Secretary check on /visits & /growthRecords
        if (role == AppRole.SECRETARY) {
            val visitsResult = try {
                db.collection("visits").limit(1).get().await()
                "ALLOWED"
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) "DENIED" else "ERR"
            } catch (_: Exception) {
                "ERR"
            }
            checks.add(
                SecurityCheckItem(
                    titleFa = "دسترسی منشی به سوابق ویزیت و شرح حال",
                    detailFa = if (visitsResult == "DENIED") "مسدود توسط قوانین Firestore (PERMISSION_DENIED)" else "خطای امنیتی!",
                    passed = visitsResult == "DENIED",
                )
            )
        }

        return checks
    }
}
