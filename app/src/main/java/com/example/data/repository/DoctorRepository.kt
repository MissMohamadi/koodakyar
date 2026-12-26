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
import com.example.data.model.GrowthRecord
import com.example.data.model.VaccineEvent
import com.example.data.model.VaccineTemplate
import com.example.data.model.VisitPrivateNote
import com.example.data.model.VisitSummary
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

class DoctorRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("پزشک باید ابتدا وارد شود.")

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
                        serverRole != "doctor"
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

    fun observeAllChildren(uid: String): Flow<List<ChildProfile>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("children")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChildProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .handleStreamError(OperationType.LIST, "children", uid)
        )
    }

    fun observeAllAppointments(uid: String): Flow<List<Appointment>> = flow {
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

    fun observeAllGrowth(uid: String): Flow<List<GrowthRecord>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("growthRecords")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GrowthRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.recordedGregorian }
                }
                .handleStreamError(OperationType.LIST, "growthRecords", uid)
        )
    }

    fun observeAllVaccineTemplates(uid: String): Flow<List<VaccineTemplate>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("vaccineTemplates")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VaccineTemplate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .handleStreamError(OperationType.LIST, "vaccineTemplates", uid)
        )
    }

    fun observeAllVaccineEvents(uid: String): Flow<List<VaccineEvent>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("vaccineEvents")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VaccineEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamError(OperationType.LIST, "vaccineEvents", uid)
        )
    }

    fun observeAllVisits(uid: String): Flow<List<VisitSummary>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("visits")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VisitSummary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.visitGregorian }
                }
                .handleStreamError(OperationType.LIST, "visits", uid)
        )
    }

    fun observeAllPrivateNotes(uid: String): Flow<List<VisitPrivateNote>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("visitPrivate")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VisitPrivateNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamError(OperationType.LIST, "visitPrivate", uid)
        )
    }

    suspend fun updateAppointmentStatus(appointment: Appointment, newStatus: AppointmentStatus): Result<Unit> {
        val path = "appointments/${appointment.id}"
        return try {
            requireUserId()
            val apptRef = db.collection("appointments").document(appointment.id)
            if (newStatus == AppointmentStatus.CANCELLED) {
                val lockRef = db.collection("slotLocks").document(appointment.slotKey)
                db.runTransaction { tx ->
                    val lockSnap = tx.get(lockRef)
                    tx.update(
                        apptRef,
                        mapOf(
                            "status" to newStatus.key,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    if (lockSnap.exists()) tx.delete(lockRef)
                }.await()
            } else {
                apptRef.update(
                    mapOf(
                        "status" to newStatus.key,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Records a visit atomically into TWO separate collections:
     * 1) /visits/{visitId} -> Parent-visible summary (symptoms, instructions, typed medicines)
     * 2) /visitPrivate/{visitId} -> DOCTOR-ONLY confidential diagnosis & private note
     */
    suspend fun recordVisit(
        child: ChildProfile,
        appointment: Appointment?,
        visitJalali: JalaliCalendar.JalaliDate,
        symptoms: String,
        parentInstructions: String,
        medicinesText: String,
        diagnosis: String,
        privateNote: String,
    ): Result<String> {
        var path = "visits"
        return try {
            val uid = requireUserId()
            val visitRef = db.collection("visits").document()
            val privRef = db.collection("visitPrivate").document(visitRef.id)
            val visitGreg = JalaliCalendar.jalaliToGregorian(visitJalali.year, visitJalali.month, visitJalali.day)
            path = visitRef.path

            val batch = db.batch()
            val visitPayload = mutableMapOf<String, Any?>(
                "childId" to child.id,
                "childName" to child.name,
                "parentUid" to child.parentUid,
                "appointmentId" to appointment?.id?.takeIf { it.isNotBlank() },
                "visitGregorian" to visitGreg.formattedIso(),
                "visitJalali" to visitJalali.formattedIso(),
                "symptoms" to symptoms.trim().take(1000),
                "parentInstructions" to parentInstructions.trim().take(1500),
                "medicinesText" to medicinesText.trim().take(1000),
                "doctorName" to ClinicConstants.DOCTOR_NAME,
                "demoSeed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            batch.set(visitRef, visitPayload)

            val privatePayload = mapOf(
                "visitId" to visitRef.id,
                "childId" to child.id,
                "doctorUid" to uid,
                "diagnosis" to diagnosis.trim().take(1000),
                "privateNote" to privateNote.trim().take(2000),
                "demoSeed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(privRef, privatePayload)

            if (appointment != null && appointment.parsedStatus !in listOf(
                    AppointmentStatus.COMPLETED,
                    AppointmentStatus.CANCELLED,
                    AppointmentStatus.NO_SHOW,
                )
            ) {
                batch.update(
                    db.collection("appointments").document(appointment.id),
                    mapOf(
                        "status" to AppointmentStatus.COMPLETED.key,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()

            // Create parent in-app reminder summarizing new instructions (never include diagnosis/private note!)
            try {
                db.collection("reminders").document().set(
                    mapOf(
                        "parentUid" to child.parentUid,
                        "childId" to child.id,
                        "title" to "ثبت خلاصه ویزیت ${child.name}",
                        "message" to "دستورات جدید پزشک در تاریخ ${visitJalali.formatted()} در بخش سوابق ویزیت در دسترس است.",
                        "reminderType" to "general",
                        "dueJalali" to visitJalali.formattedIso(),
                        "readFlag" to false,
                        "demoSeed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } catch (_: Exception) {
                // Non-blocking notification
            }

            Result.success(visitRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Doctor-Editable Vaccine Schedule ----
    suspend fun saveVaccineTemplate(
        existingId: String?,
        name: String,
        targetAgeMonths: Int,
        doseLabel: String,
        description: String,
        sortOrder: Int,
        verifiedByDoctor: Boolean,
    ): Result<Unit> {
        var path = "vaccineTemplates"
        return try {
            requireUserId()
            val safeName = name.trim().take(100)
            val safeAge = targetAgeMonths.coerceIn(0, 216)
            val safeDose = doseLabel.trim().take(60)
            val safeDesc = description.trim().take(300)
            val safeOrder = sortOrder.coerceIn(0, 200)
            val sampleData = !verifiedByDoctor

            if (existingId.isNullOrBlank()) {
                val ref = db.collection("vaccineTemplates").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "name" to safeName,
                        "targetAgeMonths" to safeAge,
                        "doseLabel" to safeDose,
                        "description" to safeDesc,
                        "sortOrder" to safeOrder,
                        "sampleData" to sampleData,
                        "verifiedByDoctor" to verifiedByDoctor,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                val ref = db.collection("vaccineTemplates").document(existingId)
                path = ref.path
                ref.update(
                    mapOf(
                        "name" to safeName,
                        "targetAgeMonths" to safeAge,
                        "doseLabel" to safeDose,
                        "description" to safeDesc,
                        "sortOrder" to safeOrder,
                        "sampleData" to sampleData,
                        "verifiedByDoctor" to verifiedByDoctor,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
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

    suspend fun deleteVaccineTemplate(vaccineId: String): Result<Unit> {
        val path = "vaccineTemplates/$vaccineId"
        return try {
            requireUserId()
            db.collection("vaccineTemplates").document(vaccineId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyAllVaccines(templates: List<VaccineTemplate>): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            templates.forEach { tpl ->
                if (tpl.id.isNotBlank()) {
                    batch.update(
                        db.collection("vaccineTemplates").document(tpl.id),
                        mapOf(
                            "sampleData" to false,
                            "verifiedByDoctor" to true,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "vaccineTemplates/verifyAll")
            Result.failure(e)
        }
    }
}
