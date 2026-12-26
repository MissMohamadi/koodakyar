package com.example.ui.doctor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.firebase.toPersianFirestoreMessage
import com.example.core.time.JalaliCalendar
import com.example.data.model.Appointment
import com.example.data.model.AppointmentStatus
import com.example.data.model.ChildProfile
import com.example.data.model.GrowthRecord
import com.example.data.model.UiState
import com.example.data.model.VaccineEvent
import com.example.data.model.VaccineTemplate
import com.example.data.model.VisitPrivateNote
import com.example.data.model.VisitSummary
import com.example.data.repository.DoctorRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DoctorViewModel(
    private val uid: String,
    private val repository: DoctorRepository,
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

    val childrenState: StateFlow<UiState<List<ChildProfile>>> = repository.observeAllChildren(uid).asUiStateFlow()
    val appointmentsState: StateFlow<UiState<List<Appointment>>> = repository.observeAllAppointments(uid).asUiStateFlow()
    val growthState: StateFlow<UiState<List<GrowthRecord>>> = repository.observeAllGrowth(uid).asUiStateFlow()
    val vaccineTemplatesState: StateFlow<UiState<List<VaccineTemplate>>> = repository.observeAllVaccineTemplates(uid).asUiStateFlow()
    val vaccineEventsState: StateFlow<UiState<List<VaccineEvent>>> = repository.observeAllVaccineEvents(uid).asUiStateFlow()
    val visitsState: StateFlow<UiState<List<VisitSummary>>> = repository.observeAllVisits(uid).asUiStateFlow()
    val privateNotesState: StateFlow<UiState<List<VisitPrivateNote>>> = repository.observeAllPrivateNotes(uid).asUiStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun updateAppointmentStatus(appointment: Appointment, newStatus: AppointmentStatus) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.updateAppointmentStatus(appointment, newStatus).fold(
                onSuccess = { _feedbackMessage.value = "وضعیت نوبت به «${newStatus.labelFa}» تغییر یافت." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
            _isSaving.value = false
        }
    }

    fun recordVisit(
        child: ChildProfile,
        appointment: Appointment?,
        visitJalali: JalaliCalendar.JalaliDate,
        symptoms: String,
        parentInstructions: String,
        medicinesText: String,
        diagnosis: String,
        privateNote: String,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.recordVisit(
                child = child,
                appointment = appointment,
                visitJalali = visitJalali,
                symptoms = symptoms,
                parentInstructions = parentInstructions,
                medicinesText = medicinesText,
                diagnosis = diagnosis,
                privateNote = privateNote,
            )
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "ویزیت ثبت شد. تشخیص و یادداشت خصوصی فقط برای پزشک قابل مشاهده است."
                    onDone()
                },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun saveVaccineTemplate(
        existingId: String?,
        name: String,
        targetAgeMonths: Int,
        doseLabel: String,
        description: String,
        sortOrder: Int,
        verifiedByDoctor: Boolean,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.saveVaccineTemplate(
                existingId, name, targetAgeMonths, doseLabel, description, sortOrder, verifiedByDoctor,
            ).fold(
                onSuccess = {
                    _feedbackMessage.value = if (existingId == null) "واکسن جدید به برنامه اضافه شد." else "تغییرات برنامه واکسن ذخیره شد."
                    onDone()
                },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
            _isSaving.value = false
        }
    }

    fun deleteVaccineTemplate(vaccineId: String) {
        viewModelScope.launch {
            repository.deleteVaccineTemplate(vaccineId).fold(
                onSuccess = { _feedbackMessage.value = "واکسن از برنامه حذف شد." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
        }
    }

    fun verifyAllVaccines(templates: List<VaccineTemplate>) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.verifyAllVaccines(templates).fold(
                onSuccess = { _feedbackMessage.value = "کل برنامه واکسیناسیون توسط پزشک تأیید شد." },
                onFailure = { _feedbackMessage.value = it.toPersianFirestoreMessage() },
            )
            _isSaving.value = false
        }
    }
}
