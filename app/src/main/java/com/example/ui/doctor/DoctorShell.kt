package com.example.ui.doctor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Appointment
import com.example.data.model.ChildProfile
import com.example.data.model.UiState
import com.example.ui.common.PastelBackdrop
import com.example.ui.common.PastelFloatingBottomBar
import com.example.ui.common.PastelNavItem
import com.example.ui.common.PastelRoundBackButton
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryContainer

private enum class DoctorDestination {
    HOME, TODAY, PATIENTS, MORE
}

private enum class DoctorSubScreen {
    NONE, PATIENT_SUMMARY, RECORD_VISIT, VACCINES
}

@Composable
fun DoctorShell(
    doctorName: String,
    vm: DoctorViewModel,
    onSwitchRole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val childrenState by vm.childrenState.collectAsStateWithLifecycle()
    val appointmentsState by vm.appointmentsState.collectAsStateWithLifecycle()
    val growthState by vm.growthState.collectAsStateWithLifecycle()
    val templatesState by vm.vaccineTemplatesState.collectAsStateWithLifecycle()
    val eventsState by vm.vaccineEventsState.collectAsStateWithLifecycle()
    val visitsState by vm.visitsState.collectAsStateWithLifecycle()
    val privateNotesState by vm.privateNotesState.collectAsStateWithLifecycle()
    val feedback by vm.feedbackMessage.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(DoctorDestination.HOME) }
    var subScreen by remember { mutableStateOf(DoctorSubScreen.NONE) }
    var summaryChild by remember { mutableStateOf<ChildProfile?>(null) }
    var recordVisitPair by remember { mutableStateOf<Pair<ChildProfile, Appointment?>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    if (subScreen != DoctorSubScreen.NONE) {
        BackHandler {
            when (subScreen) {
                DoctorSubScreen.RECORD_VISIT -> {
                    recordVisitPair = null
                    subScreen = DoctorSubScreen.NONE
                }
                DoctorSubScreen.PATIENT_SUMMARY -> {
                    summaryChild = null
                    subScreen = DoctorSubScreen.NONE
                }
                DoctorSubScreen.VACCINES -> {
                    subScreen = DoctorSubScreen.NONE
                }
                DoctorSubScreen.NONE -> Unit
            }
        }
    } else if (currentTab != DoctorDestination.HOME) {
        BackHandler { currentTab = DoctorDestination.HOME }
    }

    val childrenList = (childrenState as? UiState.Success)?.data ?: emptyList()
    val growthList = (growthState as? UiState.Success)?.data ?: emptyList()
    val templatesList = (templatesState as? UiState.Success)?.data ?: emptyList()
    val eventsList = (eventsState as? UiState.Success)?.data ?: emptyList()
    val visitsList = (visitsState as? UiState.Success)?.data ?: emptyList()
    val privateList = (privateNotesState as? UiState.Success)?.data ?: emptyList()

    val navItems = remember {
        listOf(
            PastelNavItem(DoctorDestination.HOME, "خانه", Icons.Filled.Home, "doctor_nav_home"),
            PastelNavItem(DoctorDestination.TODAY, "نوبت‌ها", Icons.Filled.CalendarMonth, "doctor_nav_today"),
            PastelNavItem(DoctorDestination.PATIENTS, "بیماران", Icons.Filled.Groups, "doctor_nav_patients"),
            PastelNavItem(DoctorDestination.MORE, "بیشتر", Icons.Filled.Menu, "doctor_nav_more"),
        )
    }

    val onSelectTab: (DoctorDestination) -> Unit = { dest ->
        subScreen = DoctorSubScreen.NONE
        summaryChild = null
        recordVisitPair = null
        currentTab = dest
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
                        when (subScreen) {
                            DoctorSubScreen.PATIENT_SUMMARY -> {
                                val sc = summaryChild
                                if (sc != null) {
                                    DoctorPatientSummaryScreen(
                                        child = sc,
                                        growthRecords = growthList,
                                        vaccineTemplates = templatesList,
                                        vaccineEvents = eventsList,
                                        visits = visitsList,
                                        privateNotes = privateList,
                                        onBack = {
                                            summaryChild = null
                                            subScreen = DoctorSubScreen.NONE
                                        },
                                        onRecordVisit = {
                                            recordVisitPair = sc to null
                                            subScreen = DoctorSubScreen.RECORD_VISIT
                                        },
                                    )
                                }
                            }
                            DoctorSubScreen.RECORD_VISIT -> {
                                val rv = recordVisitPair
                                if (rv != null) {
                                    DoctorRecordVisitScreen(
                                        child = rv.first,
                                        appointment = rv.second,
                                        isSaving = isSaving,
                                        onBack = {
                                            recordVisitPair = null
                                            subScreen = DoctorSubScreen.NONE
                                        },
                                        onSave = { date, sym, inst, meds, diag, priv ->
                                            vm.recordVisit(rv.first, rv.second, date, sym, inst, meds, diag, priv) {
                                                recordVisitPair = null
                                                subScreen = DoctorSubScreen.NONE
                                            }
                                        },
                                    )
                                }
                            }
                            DoctorSubScreen.VACCINES -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        PastelRoundBackButton(onClick = { subScreen = DoctorSubScreen.NONE })
                                        Box(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "بازگشت",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                    DoctorVaccinesEditorScreen(
                                        templatesState = templatesState,
                                        isSaving = isSaving,
                                        onSaveTemplate = vm::saveVaccineTemplate,
                                        onDeleteTemplate = vm::deleteVaccineTemplate,
                                        onVerifyAll = vm::verifyAllVaccines,
                                    )
                                }
                            }
                            DoctorSubScreen.NONE -> when (currentTab) {
                                DoctorDestination.HOME -> DoctorHomeScreen(
                                    doctorName = doctorName,
                                    children = childrenList,
                                    appointmentsState = appointmentsState,
                                    growthRecords = growthList,
                                    onOpenToday = { currentTab = DoctorDestination.TODAY },
                                    onOpenPatients = { currentTab = DoctorDestination.PATIENTS },
                                    onOpenVaccines = { subScreen = DoctorSubScreen.VACCINES },
                                    onOpenPatient = { child ->
                                        summaryChild = child
                                        subScreen = DoctorSubScreen.PATIENT_SUMMARY
                                    },
                                )
                                DoctorDestination.TODAY -> DoctorTodayScreen(
                                    doctorName = doctorName,
                                    children = childrenList,
                                    appointmentsState = appointmentsState,
                                    onUpdateStatus = vm::updateAppointmentStatus,
                                    onOpenPatient = { child ->
                                        summaryChild = child
                                        subScreen = DoctorSubScreen.PATIENT_SUMMARY
                                    },
                                    onRecordVisit = { child, appt ->
                                        recordVisitPair = child to appt
                                        subScreen = DoctorSubScreen.RECORD_VISIT
                                    },
                                    onSwitchRole = onSwitchRole,
                                    onSignOut = onSignOut,
                                )
                                DoctorDestination.PATIENTS -> DoctorPatientsScreen(
                                    childrenState = childrenState,
                                    onOpenPatient = { child ->
                                        summaryChild = child
                                        subScreen = DoctorSubScreen.PATIENT_SUMMARY
                                    },
                                )
                                DoctorDestination.MORE -> DoctorMoreScreen(
                                    doctorName = doctorName,
                                    onOpenVaccines = { subScreen = DoctorSubScreen.VACCINES },
                                    onOpenPatients = { currentTab = DoctorDestination.PATIENTS },
                                    onSwitchRole = onSwitchRole,
                                    onSignOut = onSignOut,
                                )
                            }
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
                                selected = subScreen == DoctorSubScreen.NONE && currentTab == item.destination,
                                onClick = { onSelectTab(item.destination) },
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
                        if (subScreen == DoctorSubScreen.NONE) {
                            PastelFloatingBottomBar(
                                items = navItems,
                                selectedDestination = currentTab,
                                onSelect = onSelectTab,
                                activeContainerColor = BerryPrimaryContainer,
                                activeContentColor = BerryPrimary,
                            )
                        }
                    },
                ) { padding ->
                    screenContent(Modifier.padding(padding))
                }
            }
        }
    }
}
