package com.example.ui.secretary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ClinicSettings
import com.example.data.model.UiState
import com.example.ui.common.PastelBackdrop
import com.example.ui.common.PastelFloatingBottomBar
import com.example.ui.common.PastelNavItem
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryContainer

private enum class SecretaryDestination {
    APPOINTMENTS, SETTINGS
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

    var currentTab by remember { mutableStateOf(SecretaryDestination.APPOINTMENTS) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    if (currentTab != SecretaryDestination.APPOINTMENTS) {
        BackHandler { currentTab = SecretaryDestination.APPOINTMENTS }
    }

    val clinicSettings = (settingsState as? UiState.Success)?.data ?: ClinicSettings()

    val navItems = remember {
        listOf(
            PastelNavItem(SecretaryDestination.APPOINTMENTS, "نوبت‌ها", Icons.Filled.CalendarMonth, "secretary_nav_appointments"),
            PastelNavItem(SecretaryDestination.SETTINGS, "تنظیمات مطب", Icons.Filled.Settings, "secretary_nav_settings"),
        )
    }

    PastelBackdrop(modifier = Modifier.safeDrawingPadding()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val screenContent: @Composable (Modifier) -> Unit = { contentModifier ->
                Box(
                    modifier = contentModifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 640.dp),
                    ) {
                        when (currentTab) {
                            SecretaryDestination.APPOINTMENTS -> SecretaryAppointmentsScreen(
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
                                onSwitchRole = onSwitchRole,
                                onSignOut = onSignOut,
                            )
                            SecretaryDestination.SETTINGS -> SecretarySettingsScreen(
                                settingsState = settingsState,
                                isSaving = isSaving,
                                privacyChecks = privacyChecks,
                                isCheckingPrivacy = isCheckingPrivacy,
                                onSaveSettings = vm::saveSettings,
                                onRunPrivacyCheck = vm::runPrivacySelfCheck,
                            )
                        }
                    }
                }
            }

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    ) {
                        navItems.forEach { item ->
                            NavigationRailItem(
                                selected = currentTab == item.destination,
                                onClick = { currentTab = item.destination },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                            )
                        }
                    }
                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    ) { padding ->
                        screenContent(Modifier.padding(padding))
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        PastelFloatingBottomBar(
                            items = navItems,
                            selectedDestination = currentTab,
                            onSelect = { currentTab = it },
                            activeContainerColor = BerryPrimaryContainer,
                            activeContentColor = BerryPrimary,
                        )
                    },
                ) { padding ->
                    screenContent(Modifier.padding(padding))
                }
            }
        }
    }
}
