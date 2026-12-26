package com.example.ui.foundation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.firebase.toPersianFirestoreMessage
import com.example.data.model.AppRole
import com.example.data.model.UiState
import com.example.data.model.UserRoleProfile
import com.example.data.repository.ClinicFoundationRepository
import com.example.data.repository.FoundationOverview
import com.example.data.repository.SecurityCheckItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FoundationViewModel(
    private val currentUid: String,
    private val currentEmail: String?,
    private val repository: ClinicFoundationRepository,
) : ViewModel() {

    val roleState: StateFlow<UiState<UserRoleProfile?>> = repository.observeUserRole(currentUid)
        .map<UserRoleProfile?, UiState<UserRoleProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).toPersianFirestoreMessage()))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading,
        )

    private val _overviewState = MutableStateFlow<UiState<FoundationOverview>>(UiState.Loading)
    val overviewState: StateFlow<UiState<FoundationOverview>> = _overviewState.asStateFlow()

    private val _isSwitchingRole = MutableStateFlow(false)
    val isSwitchingRole: StateFlow<Boolean> = _isSwitchingRole.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _securityChecks = MutableStateFlow<List<SecurityCheckItem>>(emptyList())
    val securityChecks: StateFlow<List<SecurityCheckItem>> = _securityChecks.asStateFlow()

    private val _isAuditing = MutableStateFlow(false)
    val isAuditing: StateFlow<Boolean> = _isAuditing.asStateFlow()

    private val _showRolePickerOverlay = MutableStateFlow(false)
    val showRolePickerOverlay: StateFlow<Boolean> = _showRolePickerOverlay.asStateFlow()

    fun openRolePicker() {
        _showRolePickerOverlay.value = true
    }

    fun closeRolePicker() {
        _showRolePickerOverlay.value = false
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    private val _roleSessionId = MutableStateFlow(0)
    val roleSessionId: StateFlow<Int> = _roleSessionId.asStateFlow()

    private val seededRoles = mutableSetOf<AppRole>()

    fun selectRole(role: AppRole) {
        viewModelScope.launch {
            _isSwitchingRole.value = true
            _securityChecks.value = emptyList()
            _actionMessage.value = null
            val roleRes = repository.setActiveDemoRole(role, currentEmail)
            if (roleRes.isFailure) {
                _actionMessage.value = roleRes.exceptionOrNull()?.toPersianFirestoreMessage()
                    ?: "خطا در تغییر نقش کاربری."
                _isSwitchingRole.value = false
                return@launch
            }
            val seedRes = repository.seedForRole(role)
            if (seedRes.isSuccess) {
                seededRoles.add(role)
            } else {
                _actionMessage.value = "نقش فعال شد، اما بخشی از اطلاعات اولیه ثبت نشد."
            }
            _roleSessionId.value += 1
            _showRolePickerOverlay.value = false
            _isSwitchingRole.value = false
        }
    }

    fun ensureSeeded(role: AppRole) {
        if (_isSwitchingRole.value || role in seededRoles) return
        viewModelScope.launch {
            val seedRes = repository.seedForRole(role)
            if (seedRes.isSuccess) {
                seededRoles.add(role)
            }
        }
    }

    fun loadOverview(role: AppRole) {
        if (_isSwitchingRole.value) return
        viewModelScope.launch {
            loadOverviewInternal(role, allowSeed = role !in seededRoles)
        }
    }

    private suspend fun loadOverviewInternal(role: AppRole, allowSeed: Boolean) {
        _overviewState.value = UiState.Loading
        if (allowSeed) {
            val seedRes = repository.seedForRole(role)
            if (seedRes.isSuccess) {
                seededRoles.add(role)
            }
        }
        val res = repository.loadOverview(role)
        _overviewState.value = res.fold(
            onSuccess = { UiState.Success(it) },
            onFailure = { UiState.Error(it.toPersianFirestoreMessage()) },
        )
    }

    fun runSecurityAudit(role: AppRole) {
        viewModelScope.launch {
            _isAuditing.value = true
            _securityChecks.value = repository.runLiveSecurityAudit(role)
            _isAuditing.value = false
        }
    }
}
