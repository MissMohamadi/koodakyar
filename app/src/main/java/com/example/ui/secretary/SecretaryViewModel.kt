package com.example.ui.secretary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.firebase.toPersianFirestoreMessage
import com.example.core.time.JalaliCalendar
import com.example.data.model.Appointment
import com.example.data.model.ChildProfile
import com.example.data.model.ClinicSettings
import com.example.data.model.UiState
import com.example.data.repository.SecretaryRepository
import com.example.data.repository.SecurityCheckItem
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

@OptIn(ExperimentalCoroutinesApi::class)
class SecretaryViewModel(
    private val uid: String,
    private val repo: SecretaryRepository,
) : ViewModel() {

    private fun <T> Flow<T>.asUiState(): StateFlow<UiState<T>> =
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

    val settingsState: StateFlow<UiState<ClinicSettings>> = repo.observeClinicSettings(uid).asUiState()
    val childrenState: StateFlow<UiState<List<ChildProfile>>> = repo.observeChildren(uid).asUiState()
    val appointmentsState: StateFlow<UiState<List<Appointment>>> = repo.observeAppointments(uid).asUiState()

    private val _selectedDate = MutableStateFlow(JalaliCalendar.todayTehran())
    val selectedDate: StateFlow<JalaliCalendar.GregorianDate> = _selectedDate.asStateFlow()

    val lockedTimesForSelectedDate: StateFlow<Set<String>> = _selectedDate
        .flatMapLatest { date ->
            repo.observeLockedTimesForDate(uid, date.formattedIso())
                .catch { emit(emptySet()) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0L),
            initialValue = emptySet(),
        )

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _privacyChecks = MutableStateFlow<List<SecurityCheckItem>>(emptyList())
    val privacyChecks: StateFlow<List<SecurityCheckItem>> = _privacyChecks.asStateFlow()

    private val _isCheckingPrivacy = MutableStateFlow(false)
    val isCheckingPrivacy: StateFlow<Boolean> = _isCheckingPrivacy.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureClinicSettings()
        }
    }

    fun selectBookingDate(date: JalaliCalendar.GregorianDate) {
        _selectedDate.value = date
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun bookAppointment(
        child: ChildProfile,
        date: JalaliCalendar.GregorianDate,
        timeHHmm: String,
        reason: String,
        confirmedImmediately: Boolean,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repo.bookAppointmentForChild(child, date, timeHHmm, reason, confirmedImmediately)
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "نوبت ${child.name} با موفقیت ثبت شد."
                    onSuccess()
                },
                onFailure = {
                    _feedbackMessage.value = it.toPersianFirestoreMessage()
                },
            )
        }
    }

    fun confirmAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repo.confirmAppointment(appointment)
            _isSaving.value = false
            res.fold(
                onSuccess = { _feedbackMessage.value = "نوبت ${appointment.childName} تأیید شد." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun moveAppointment(
        appointment: Appointment,
        newDate: JalaliCalendar.GregorianDate,
        newTimeHHmm: String,
        newReason: String,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repo.moveAppointment(appointment, newDate, newTimeHHmm, newReason)
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "نوبت ${appointment.childName} با موفقیت جابه‌جا شد."
                    onSuccess()
                },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun cancelAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repo.cancelAppointment(appointment)
            _isSaving.value = false
            res.fold(
                onSuccess = { _feedbackMessage.value = "نوبت ${appointment.childName} لغو و ساعت آزاد شد." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun saveSettings(
        clinicName: String,
        doctorName: String,
        workingDays: List<Int>,
        startTimeHHmm: String,
        endTimeHHmm: String,
        slotLengthMinutes: Int,
        holidaysJalali: List<String>,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repo.saveClinicSettings(
                clinicName = clinicName,
                doctorName = doctorName,
                workingDays = workingDays,
                startTimeHHmm = startTimeHHmm,
                endTimeHHmm = endTimeHHmm,
                slotLengthMinutes = slotLengthMinutes,
                holidaysJalali = holidaysJalali,
            )
            _isSaving.value = false
            res.fold(
                onSuccess = { _feedbackMessage.value = "تنظیمات برنامه مطب ذخیره شد." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun runPrivacySelfCheck() {
        viewModelScope.launch {
            _isCheckingPrivacy.value = true
            _privacyChecks.value = repo.runPrivacySelfCheck()
            _isCheckingPrivacy.value = false
        }
    }
}
