package com.example.ui.parent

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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Vaccines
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
import com.example.ui.theme.PastelPeachAccent

private enum class ParentDestination {
    HOME, GROWTH, APPOINTMENTS, VACCINES, MORE
}

private enum class ParentSubScreen {
    NONE, CHILDREN, VISITS, EMERGENCY
}

@Composable
fun ParentShell(
    parentName: String,
    vm: ParentViewModel,
    onSwitchRole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val childrenState by vm.childrenState.collectAsStateWithLifecycle()
    val growthState by vm.growthState.collectAsStateWithLifecycle()
    val templatesState by vm.vaccineTemplatesState.collectAsStateWithLifecycle()
    val eventsState by vm.vaccineEventsState.collectAsStateWithLifecycle()
    val settingsState by vm.clinicSettingsState.collectAsStateWithLifecycle()
    val appointmentsState by vm.appointmentsState.collectAsStateWithLifecycle()
    val visitsState by vm.visitsState.collectAsStateWithLifecycle()
    val remindersState by vm.remindersState.collectAsStateWithLifecycle()
    val selectedChildId by vm.selectedChildId.collectAsStateWithLifecycle()
    val selectedBookingDateIso by vm.selectedBookingDateIso.collectAsStateWithLifecycle()
    val lockedTimes by vm.lockedTimesForSelectedDate.collectAsStateWithLifecycle()
    val feedback by vm.feedbackMessage.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(ParentDestination.HOME) }
    var subScreen by remember { mutableStateOf(ParentSubScreen.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    if (subScreen != ParentSubScreen.NONE) {
        BackHandler { subScreen = ParentSubScreen.NONE }
    } else if (currentTab != ParentDestination.HOME) {
        BackHandler { currentTab = ParentDestination.HOME }
    }

    val childrenList = (childrenState as? UiState.Success)?.data ?: emptyList()
    val selectedChild = remember(childrenList, selectedChildId) {
        childrenList.find { it.id == selectedChildId } ?: childrenList.firstOrNull()
    }
    val appointmentsList = (appointmentsState as? UiState.Success)?.data ?: emptyList()
    val remindersList = (remindersState as? UiState.Success)?.data ?: emptyList()
    val settings = (settingsState as? UiState.Success)?.data ?: ClinicSettings()
    val templates = (templatesState as? UiState.Success)?.data ?: emptyList()
    val events = (eventsState as? UiState.Success)?.data ?: emptyList()

    val childVaccines = remember(selectedChild, templates, events) {
        if (selectedChild != null && templates.isNotEmpty()) {
            vm.computeChildVaccines(selectedChild, templates, events)
        } else emptyList()
    }

    val navItems = remember {
        listOf(
            PastelNavItem(ParentDestination.HOME, "خانه", Icons.Filled.Home, "parent_nav_home"),
            PastelNavItem(ParentDestination.GROWTH, "رشد", Icons.Filled.ShowChart, "parent_nav_growth"),
            PastelNavItem(ParentDestination.APPOINTMENTS, "نوبت‌ها", Icons.Filled.CalendarMonth, "parent_nav_appointments"),
            PastelNavItem(ParentDestination.VACCINES, "واکسن", Icons.Filled.Vaccines, "parent_nav_vaccines"),
            PastelNavItem(ParentDestination.MORE, "بیشتر", Icons.Filled.Menu, "parent_nav_more"),
        )
    }

    val onSelectDestination: (ParentDestination) -> Unit = { dest ->
        subScreen = ParentSubScreen.NONE
        currentTab = dest
    }

    val activeContainerColor = if (currentTab == ParentDestination.HOME && subScreen == ParentSubScreen.NONE) {
        PastelPeachAccent
    } else {
        BerryPrimaryContainer
    }
    val activeContentColor = if (currentTab == ParentDestination.HOME && subScreen == ParentSubScreen.NONE) {
        Color.White
    } else {
        BerryPrimary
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
                            ParentSubScreen.CHILDREN -> ParentChildrenScreen(
                                childrenState = childrenState,
                                isSaving = isSaving,
                                onBack = { subScreen = ParentSubScreen.NONE },
                                onSaveChild = vm::saveChild,
                                onDeleteChild = vm::deleteChild,
                            )
                            ParentSubScreen.VISITS -> ParentVisitsScreen(
                                visitsState = visitsState,
                                selectedChild = selectedChild,
                                onBack = { subScreen = ParentSubScreen.NONE },
                            )
                            ParentSubScreen.EMERGENCY -> EmergencyWarningSignsScreen(
                                onBack = { subScreen = ParentSubScreen.NONE },
                            )
                            ParentSubScreen.NONE -> when (currentTab) {
                                ParentDestination.HOME -> ParentHomeScreen(
                                    parentName = parentName,
                                    childrenState = childrenState,
                                    selectedChild = selectedChild,
                                    appointments = appointmentsList,
                                    vaccinesForChild = childVaccines,
                                    reminders = remindersList,
                                    onSelectChild = vm::selectChild,
                                    onMarkReminderRead = vm::markReminderRead,
                                    onNavigateGrowth = { currentTab = ParentDestination.GROWTH },
                                    onNavigateVaccines = { currentTab = ParentDestination.VACCINES },
                                    onNavigateAppointments = { currentTab = ParentDestination.APPOINTMENTS },
                                    onNavigateChildren = { subScreen = ParentSubScreen.CHILDREN },
                                    onNavigateVisits = { subScreen = ParentSubScreen.VISITS },
                                    onNavigateEmergency = { subScreen = ParentSubScreen.EMERGENCY },
                                    onSwitchRole = onSwitchRole,
                                )
                                ParentDestination.GROWTH -> ParentGrowthScreen(
                                    selectedChild = selectedChild,
                                    growthState = growthState,
                                    isSaving = isSaving,
                                    onAddRecord = vm::addGrowthRecord,
                                    onDeleteRecord = vm::deleteGrowthRecord,
                                    onBack = { currentTab = ParentDestination.HOME },
                                )
                                ParentDestination.APPOINTMENTS -> ParentAppointmentsScreen(
                                    children = childrenList,
                                    selectedChild = selectedChild,
                                    settings = settings,
                                    appointmentsState = appointmentsState,
                                    selectedBookingDateIso = selectedBookingDateIso,
                                    lockedTimes = lockedTimes,
                                    isSaving = isSaving,
                                    onSelectBookingDate = vm::selectBookingDate,
                                    onBookAppointment = vm::bookAppointment,
                                    onRescheduleAppointment = vm::rescheduleAppointment,
                                    onCancelAppointment = vm::cancelAppointment,
                                    onBack = { currentTab = ParentDestination.HOME },
                                )
                                ParentDestination.VACCINES -> ParentVaccinesScreen(
                                    selectedChild = selectedChild,
                                    vaccineItems = childVaccines,
                                    onToggleVaccine = { cid, item, done -> vm.toggleVaccine(cid, item, done) },
                                    onBack = { currentTab = ParentDestination.HOME },
                                )
                                ParentDestination.MORE -> ParentMoreScreen(
                                    onOpenChildren = { subScreen = ParentSubScreen.CHILDREN },
                                    onOpenVisits = { subScreen = ParentSubScreen.VISITS },
                                    onOpenEmergency = { subScreen = ParentSubScreen.EMERGENCY },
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
                                selected = subScreen == ParentSubScreen.NONE && currentTab == item.destination,
                                onClick = { onSelectDestination(item.destination) },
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
                        if (subScreen == ParentSubScreen.NONE) {
                            PastelFloatingBottomBar(
                                items = navItems,
                                selectedDestination = currentTab,
                                onSelect = onSelectDestination,
                                activeContainerColor = activeContainerColor,
                                activeContentColor = activeContentColor,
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
