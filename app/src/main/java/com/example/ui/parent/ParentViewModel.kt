package com.example.ui.parent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.firebase.toPersianFirestoreMessage
import com.example.core.time.JalaliCalendar
import com.example.data.model.Appointment
import com.example.data.model.ChildProfile
import com.example.data.model.ClinicSettings
import com.example.data.model.GrowthRecord
import com.example.data.model.InAppReminder
import com.example.data.model.UiState
import com.example.data.model.VaccineEvent
import com.example.data.model.VaccineTemplate
import com.example.data.model.VisitSummary
import com.example.data.repository.ParentRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VaccineStatus(val labelFa: String) {
    DONE("انجام‌شده"),
    UPCOMING("پیش‌رو"),
    OVERDUE("عقب‌افتاده"),
}

data class ChildVaccineItem(
    val template: VaccineTemplate,
    val event: VaccineEvent?,
    val status: VaccineStatus,
    val dueMonths: Int,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ParentViewModel(
    private val uid: String,
    private val parentDisplayName: String,
    private val repository: ParentRepository,
) : ViewModel() {

    private fun <T> Flow<T>.asUiStateFlow(): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error((fsErr ?: error).toPersianFirestoreMessage()))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(0L),
                initialValue = UiState.Loading,
            )

    val childrenState: StateFlow<UiState<List<ChildProfile>>> = repository.observeChildren(uid).asUiStateFlow()
    val growthState: StateFlow<UiState<List<GrowthRecord>>> = repository.observeGrowthRecords(uid).asUiStateFlow()
    val vaccineTemplatesState: StateFlow<UiState<List<VaccineTemplate>>> = repository.observeVaccineTemplates(uid).asUiStateFlow()
    val vaccineEventsState: StateFlow<UiState<List<VaccineEvent>>> = repository.observeVaccineEvents(uid).asUiStateFlow()
    val clinicSettingsState: StateFlow<UiState<ClinicSettings>> = repository.observeClinicSettings(uid).asUiStateFlow()
    val appointmentsState: StateFlow<UiState<List<Appointment>>> = repository.observeAppointments(uid).asUiStateFlow()
    val visitsState: StateFlow<UiState<List<VisitSummary>>> = repository.observeVisits(uid).asUiStateFlow()
    val remindersState: StateFlow<UiState<List<InAppReminder>>> = repository.observeReminders(uid).asUiStateFlow()

    private val _selectedChildId = MutableStateFlow<String?>(null)
    val selectedChildId: StateFlow<String?> = _selectedChildId.asStateFlow()

    private val _selectedBookingDateIso = MutableStateFlow(JalaliCalendar.todayTehran().plusDays(1).formattedIso())
    val selectedBookingDateIso: StateFlow<String> = _selectedBookingDateIso.asStateFlow()

    val lockedTimesForSelectedDate: StateFlow<Set<String>> = _selectedBookingDateIso
        .flatMapLatest { iso -> repository.observeLockedTimesForDate(uid, iso) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(0L), emptySet())

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun selectChild(childId: String) {
        _selectedChildId.value = childId
    }

    fun selectBookingDate(iso: String) {
        _selectedBookingDateIso.value = iso
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun computeChildVaccines(
        child: ChildProfile,
        templates: List<VaccineTemplate>,
        events: List<VaccineEvent>,
    ): List<ChildVaccineItem> {
        val childAgeMonths = JalaliCalendar.ageInMonths(child.birthGregorian)
        val eventsByVac = events.filter { it.childId == child.id }.associateBy { it.vaccineId }
        return templates.sortedBy { it.sortOrder }.map { tpl ->
            val ev = eventsByVac[tpl.id]
            val status = when {
                ev?.completed == true -> VaccineStatus.DONE
                childAgeMonths > tpl.targetAgeMonths + 1.0 -> VaccineStatus.OVERDUE
                else -> VaccineStatus.UPCOMING
            }
            ChildVaccineItem(tpl, ev, status, tpl.targetAgeMonths)
        }
    }

    fun saveChild(
        existingId: String?,
        name: String,
        sex: String,
        birthJalali: JalaliCalendar.JalaliDate,
        bloodType: String,
        allergies: String,
        chronicConditions: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.saveChild(
                existingId = existingId,
                parentName = parentDisplayName,
                name = name,
                sex = sex,
                birthJalali = birthJalali,
                bloodType = bloodType,
                allergies = allergies,
                chronicConditions = chronicConditions,
            )
            _isSaving.value = false
            res.fold(
                onSuccess = { id ->
                    _selectedChildId.value = id
                    _feedbackMessage.value = if (existingId == null) "پرونده کودک با موفقیت ثبت شد." else "تغییرات پرونده ذخیره شد."
                    onDone()
                },
                onFailure = { err ->
                    _feedbackMessage.value = err.toPersianFirestoreMessage()
                },
            )
        }
    }

    fun deleteChild(childId: String) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.deleteChild(childId)
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    if (_selectedChildId.value == childId) _selectedChildId.value = null
                    _feedbackMessage.value = "پرونده کودک حذف شد."
                },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun addGrowthRecord(
        child: ChildProfile,
        dateJalali: JalaliCalendar.JalaliDate,
        weightKg: Double?,
        heightCm: Double?,
        headCm: Double?,
        note: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.addGrowthRecord(child, dateJalali, weightKg, heightCm, headCm, note)
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "اندازه‌گیری رشد با موفقیت ثبت شد."
                    onDone()
                },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun deleteGrowthRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteGrowthRecord(recordId).fold(
                onSuccess = { _feedbackMessage.value = "رکورد رشد حذف شد." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun toggleVaccine(
        childId: String,
        item: ChildVaccineItem,
        completed: Boolean,
        dateJalali: JalaliCalendar.JalaliDate = JalaliCalendar.todayTehran().toJalali(),
    ) {
        viewModelScope.launch {
            repository.toggleVaccineCompleted(childId, item.template.id, item.event, completed, dateJalali).fold(
                onSuccess = {
                    _feedbackMessage.value = if (completed) "واکسن به عنوان انجام‌شده ثبت شد." else "وضعیت واکسن بازنشانی شد."
                },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun bookAppointment(
        child: ChildProfile,
        date: JalaliCalendar.GregorianDate,
        timeHHmm: String,
        reason: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.bookAppointment(child, date, timeHHmm, reason)
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "نوبت با موفقیت ثبت شد."
                    onDone()
                },
                onFailure = { err ->
                    _feedbackMessage.value = err.message?.takeIf { err is IllegalArgumentException }
                        ?: err.toPersianFirestoreMessage()
                },
            )
        }
    }

    fun rescheduleAppointment(
        appointment: Appointment,
        date: JalaliCalendar.GregorianDate,
        timeHHmm: String,
        reason: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.rescheduleAppointment(appointment, date, timeHHmm, reason)
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "زمان نوبت با موفقیت تغییر کرد."
                    onDone()
                },
                onFailure = { err ->
                    _feedbackMessage.value = err.message?.takeIf { err is IllegalArgumentException }
                        ?: err.toPersianFirestoreMessage()
                },
            )
        }
    }

    fun cancelAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.cancelAppointment(appointment)
            _isSaving.value = false
            res.fold(
                onSuccess = { _feedbackMessage.value = "نوبت لغو شد و ساعت آن آزاد گردید." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun markReminderRead(reminderId: String) {
        viewModelScope.launch {
            repository.markReminderRead(reminderId)
        }
    }
}
