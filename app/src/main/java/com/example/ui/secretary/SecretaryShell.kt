package com.example.ui.secretary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ClinicSettings
import com.example.data.model.UiState
import com.example.ui.common.LightBackendSheet
import com.example.ui.common.MockupHotspot
import com.example.ui.common.MockupPage
import com.example.ui.theme.CreamBackground

private enum class SecretarySheet {
    NONE, APPOINTMENTS, SETTINGS
}

@Composable
fun SecretaryShell(
    secretaryName: String,
    vm: SecretaryViewModel,
    onSwitchRole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val settingsState by vm.settingsState.collectAsStateWithLifecycle()
    val childrenState by vm.childrenState.collectAsStateWithLifecycle()
    val appointmentsState by vm.appointmentsState.collectAsStateWithLifecycle()
    val selectedDate by vm.selectedDate.collectAsStateWithLifecycle()
    val lockedTimes by vm.lockedTimesForSelectedDate.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()
    val feedback by vm.feedbackMessage.collectAsStateWithLifecycle()
    val privacyChecks by vm.privacyChecks.collectAsStateWithLifecycle()
    val isCheckingPrivacy by vm.isCheckingPrivacy.collectAsStateWithLifecycle()

    var activeSheet by remember { mutableStateOf(SecretarySheet.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    if (activeSheet != SecretarySheet.NONE) {
        BackHandler { activeSheet = SecretarySheet.NONE }
    }

    val clinicSettings = (settingsState as? UiState.Success)?.data ?: ClinicSettings()

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MockupPage(
                drawableRes = R.drawable.screen_secretary_dashboard,
                contentDescription = "پنل منشی مطب کودک‌یار",
                imageAspectRatio = 852f / 1846f,
            ) { w, h ->
                // Top-left back/switch button -> switch role / sign out options in SecretaryAppointmentsScreen
                MockupHotspot(
                    frameW = w, frameH = h,
                    x = 0.03f, y = 0.048f, w = 0.14f, h = 0.068f,
                    contentDescription = "بازگشت و تغییر نقش",
                    testTag = "secretary_back_role",
                    onClick = onSwitchRole,
                )
                // Summary cards, search bar, filters, and appointment cards -> open live Firestore appointments sheet
                MockupHotspot(
                    frameW = w, frameH = h,
                    x = 0.03f, y = 0.200f, w = 0.94f, h = 0.675f,
                    contentDescription = "مدیریت نوبت‌های مطب",
                    testTag = "secretary_appointments_area",
                    onClick = { activeSheet = SecretarySheet.APPOINTMENTS },
                )
                // Bottom nav bar ("تنظیمات مطب" | "نوبت‌ها")
                MockupHotspot(
                    frameW = w, frameH = h,
                    x = 0.04f, y = 0.892f, w = 0.45f, h = 0.082f,
                    contentDescription = "تنظیمات مطب",
                    testTag = "secretary_nav_settings",
                    onClick = { activeSheet = SecretarySheet.SETTINGS },
                )
                MockupHotspot(
                    frameW = w, frameH = h,
                    x = 0.51f, y = 0.892f, w = 0.45f, h = 0.082f,
                    contentDescription = "نوبت‌ها",
                    testTag = "secretary_nav_appointments",
                    onClick = { activeSheet = SecretarySheet.APPOINTMENTS },
                )
            }
        }
    }

    if (activeSheet != SecretarySheet.NONE) {
        LightBackendSheet(onDismiss = { activeSheet = SecretarySheet.NONE }) {
            when (activeSheet) {
                SecretarySheet.APPOINTMENTS -> SecretaryAppointmentsScreen(
                    secretaryName = secretaryName,
                    clinicSettings = clinicSettings,
                    childrenState = childrenState,
                    appointmentsState = appointmentsState,
                    selectedDate = selectedDate,
                    lockedTimes = lockedTimes,
                    isSaving = isSaving,
                    onSelectBookingDate = vm::selectBookingDate,
                    onBookAppointment = vm::bookAppointment,
                    onConfirmAppointment = vm::confirmAppointment,
                    onMoveAppointment = vm::moveAppointment,
                    onCancelAppointment = vm::cancelAppointment,
                    onSwitchRole = {
                        activeSheet = SecretarySheet.NONE
                        onSwitchRole()
                    },
                    onSignOut = {
                        activeSheet = SecretarySheet.NONE
                        onSignOut()
                    },
                )

                SecretarySheet.SETTINGS -> SecretarySettingsScreen(
                    settingsState = settingsState,
                    isSaving = isSaving,
                    privacyChecks = privacyChecks,
                    isCheckingPrivacy = isCheckingPrivacy,
                    onSaveSettings = vm::saveSettings,
                    onRunPrivacyCheck = vm::runPrivacySelfCheck,
                )

                SecretarySheet.NONE -> Unit
            }
        }
    }
}
