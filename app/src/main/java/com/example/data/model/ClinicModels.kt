package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppRole(val key: String, val labelFa: String, val subtitleFa: String) {
    PARENT("parent", "والد", "خانواده کریمی (آرتین و باران)"),
    DOCTOR("doctor", "پزشک", "دکتر مریم رضایی — متخصص اطفال"),
    SECRETARY("secretary", "منشی", "خانم سارا مرادی — هماهنگی مطب");

    companion object {
        fun fromKey(raw: String?): AppRole? =
            entries.firstOrNull { it.key == raw }
    }
}

enum class ChildSex(val key: String, val labelFa: String) {
    BOY("boy", "پسر"),
    GIRL("girl", "دختر");

    companion object {
        fun fromKey(raw: String?): ChildSex =
            entries.firstOrNull { it.key == raw } ?: BOY
    }
}

enum class AppointmentStatus(val key: String, val labelFa: String) {
    PENDING("pending", "در انتظار تأیید"),
    CONFIRMED("confirmed", "تأیید‌شده"),
    IN_VISIT("in_visit", "در حال ویزیت"),
    COMPLETED("completed", "انجام‌شده"),
    CANCELLED("cancelled", "لغو‌شده"),
    NO_SHOW("no_show", "عدم حضور");

    companion object {
        fun fromKey(raw: String?): AppointmentStatus =
            entries.firstOrNull { it.key == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserRoleProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val role: String = AppRole.PARENT.key,
    val displayName: String = "",
    val email: String? = null,
    val demoParentKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRole: AppRole? get() = AppRole.fromKey(role)
}

@Keep
@IgnoreExtraProperties
data class ChildProfile(
    @DocumentId val id: String = "",
    val parentUid: String = "",
    val parentName: String = "",
    val name: String = "",
    val sex: String = ChildSex.BOY.key,
    val birthGregorian: String = "",
    val birthJalali: String = "",
    val bloodType: String = "unknown",
    val allergies: String = "",
    val chronicConditions: String = "",
    val demoSeed: Boolean = false,
    val demoParentKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GrowthRecord(
    @DocumentId val id: String = "",
    val childId: String = "",
    val parentUid: String = "",
    val recordedGregorian: String = "",
    val recordedJalali: String = "",
    val ageMonths: Double = 0.0,
    val weightKg: Double? = null,
    val heightCm: Double? = null,
    val headCm: Double? = null,
    val note: String? = null,
    val demoSeed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VaccineTemplate(
    @DocumentId val id: String = "",
    val name: String = "",
    val targetAgeMonths: Int = 0,
    val doseLabel: String = "",
    val description: String = "",
    val sortOrder: Int = 0,
    val sampleData: Boolean = true,
    val verifiedByDoctor: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VaccineEvent(
    @DocumentId val id: String = "",
    val childId: String = "",
    val parentUid: String = "",
    val vaccineId: String = "",
    val completed: Boolean = false,
    val completedJalali: String? = null,
    val completedGregorian: String? = null,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ClinicSettings(
    @DocumentId val id: String = "",
    val clinicName: String = "مطب کودک‌یار",
    val doctorName: String = "دکتر مریم رضایی",
    val workingDays: List<Int> = listOf(0, 1, 2, 3, 4), // Sat..Wed
    val startTimeHHmm: String = "09:00",
    val endTimeHHmm: String = "17:00",
    val slotLengthMinutes: Int = 20,
    val holidaysJalali: List<String> = emptyList(),
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Appointment(
    @DocumentId val id: String = "",
    val childId: String = "",
    val childName: String = "",
    val parentUid: String = "",
    val parentName: String = "",
    val gregorianDate: String = "",
    val jalaliDate: String = "",
    val timeHHmm: String = "",
    val slotKey: String = "",
    val slotEpochMillis: Long = 0L,
    val reason: String = "",
    val status: String = AppointmentStatus.PENDING.key,
    val demoSeed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: AppointmentStatus get() = AppointmentStatus.fromKey(status)
}

@Keep
@IgnoreExtraProperties
data class VisitSummary(
    @DocumentId val id: String = "",
    val childId: String = "",
    val childName: String = "",
    val parentUid: String = "",
    val appointmentId: String? = null,
    val visitGregorian: String = "",
    val visitJalali: String = "",
    val symptoms: String = "",
    val parentInstructions: String = "",
    val medicinesText: String = "",
    val doctorName: String = "",
    val demoSeed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VisitPrivateNote(
    @DocumentId val id: String = "",
    val visitId: String = "",
    val childId: String = "",
    val doctorUid: String = "",
    val diagnosis: String = "",
    val privateNote: String = "",
    val demoSeed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class InAppReminder(
    @DocumentId val id: String = "",
    val parentUid: String = "",
    val childId: String? = null,
    val title: String = "",
    val message: String = "",
    val reminderType: String = "general",
    val dueJalali: String = "",
    val readFlag: Boolean = false,
    val demoSeed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val messageFa: String) : UiState<Nothing>
}
