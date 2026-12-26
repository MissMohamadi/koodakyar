package com.example.ui.parent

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.ClinicSettings
import com.example.data.model.UiState
import com.example.ui.common.LightBackendSheet
import com.example.ui.common.MockupHotspot
import com.example.ui.common.MockupLabelOverlay
import com.example.ui.common.MockupPage
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.PlumOnBackground

private enum class ParentTab {
    HOME, GROWTH, APPOINTMENTS, VACCINES
}

private enum class ParentSheet {
    NONE,
    LIVE_HOME,
    LIVE_GROWTH,
    LIVE_APPOINTMENTS,
    LIVE_VACCINES,
    CHILDREN,
    VISITS,
    EMERGENCY,
    MORE,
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

    var currentTab by remember { mutableStateOf(ParentTab.HOME) }
    var activeSheet by remember { mutableStateOf(ParentSheet.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    if (activeSheet != ParentSheet.NONE) {
        BackHandler { activeSheet = ParentSheet.NONE }
    } else if (currentTab != ParentTab.HOME) {
        BackHandler { currentTab = ParentTab.HOME }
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

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (currentTab) {
                ParentTab.HOME -> {
                    MockupPage(
                        drawableRes = R.drawable.screen_parent_home,
                        contentDescription = "داشبورد خانه والد کودک‌یار",
                        imageAspectRatio = 853f / 1844f,
                    ) { w, h ->
                        // Unread reminders pill
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.244f, w = 0.24f, h = 0.044f,
                            contentDescription = "مشاهده یادآورهای زنده",
                            testTag = "parent_home_unread_chip",
                            onClick = { activeSheet = ParentSheet.LIVE_HOME },
                        )
                        // Reminder action buttons ("خواندم")
                        listOf(0.324f, 0.430f, 0.536f).forEachIndexed { idx, yPos ->
                            MockupHotspot(
                                frameW = w, frameH = h,
                                x = 0.06f, y = yPos, w = 0.26f, h = 0.052f,
                                contentDescription = "علامت‌گذاری یادآور به عنوان خوانده‌شده",
                                testTag = "parent_home_reminder_$idx",
                                onClick = {
                                    val unread = remindersList.getOrNull(idx)
                                    if (unread != null) {
                                        vm.markReminderRead(unread.id)
                                    } else {
                                        activeSheet = ParentSheet.LIVE_HOME
                                    }
                                },
                            )
                        }
                        // Quick access 3 tiles
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.646f, w = 0.305f, h = 0.115f,
                            contentDescription = "فرزندان من",
                            testTag = "parent_quick_children",
                            onClick = { activeSheet = ParentSheet.CHILDREN },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.348f, y = 0.646f, w = 0.305f, h = 0.115f,
                            contentDescription = "سوابق ویزیت",
                            testTag = "parent_quick_visits",
                            onClick = { activeSheet = ParentSheet.VISITS },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.665f, y = 0.646f, w = 0.305f, h = 0.115f,
                            contentDescription = "نمودار رشد",
                            testTag = "parent_quick_growth",
                            onClick = { currentTab = ParentTab.GROWTH },
                        )
                        // Emergency warning signs banner
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.774f, w = 0.94f, h = 0.080f,
                            contentDescription = "علائم هشدار اورژانسی",
                            testTag = "parent_quick_emergency",
                            onClick = { activeSheet = ParentSheet.EMERGENCY },
                        )
                        // Floating bottom nav bar (More / Vaccines / Appointments / Growth / Home)
                        ParentMockupBottomBarHotspots(
                            frameW = w, frameH = h,
                            y = 0.876f, hBar = 0.082f,
                            onSelectTab = { currentTab = it },
                            onOpenMore = { activeSheet = ParentSheet.MORE },
                        )
                    }
                }

                ParentTab.GROWTH -> {
                    MockupPage(
                        drawableRes = R.drawable.screen_parent_growth,
                        contentDescription = "پایش و نمودار رشد کودک",
                        imageAspectRatio = 624f / 1175f,
                    ) { w, h ->
                        // Back arrow
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.052f, w = 0.15f, h = 0.072f,
                            contentDescription = "بازگشت به خانه",
                            testTag = "parent_growth_back",
                            onClick = { currentTab = ParentTab.HOME },
                        )
                        // Child selector pill & metric tabs -> open live Firestore growth modal
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.22f, y = 0.122f, w = 0.54f, h = 0.058f,
                            contentDescription = "مدیریت و انتخاب فرزند برای نمودار رشد",
                            testTag = "parent_growth_child_pill",
                            onClick = { activeSheet = ParentSheet.LIVE_GROWTH },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.280f, w = 0.92f, h = 0.055f,
                            contentDescription = "مشاهده نمودار زنده وزن، قد و دور سر",
                            testTag = "parent_growth_metrics_bar",
                            onClick = { activeSheet = ParentSheet.LIVE_GROWTH },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.345f, w = 0.92f, h = 0.520f,
                            contentDescription = "ثبت اندازه جدید و سوابق رشد",
                            testTag = "parent_growth_chart_area",
                            onClick = { activeSheet = ParentSheet.LIVE_GROWTH },
                        )
                        // Bottom nav bar
                        ParentMockupBottomBarHotspots(
                            frameW = w, frameH = h,
                            y = 0.892f, hBar = 0.082f,
                            onSelectTab = { currentTab = it },
                            onOpenMore = { activeSheet = ParentSheet.MORE },
                        )
                    }
                }

                ParentTab.APPOINTMENTS -> {
                    MockupPage(
                        drawableRes = R.drawable.screen_parent_appointments,
                        contentDescription = "نوبت‌های مطب",
                        imageAspectRatio = 624f / 1175f,
                    ) { w, h ->
                        // Replace erased "پینالوان (پنج‌گانه)" with "پارسا صفایی"
                        MockupLabelOverlay(
                            frameW = w,
                            frameH = h,
                            x = 0.355f,
                            y = 0.663f,
                            w = 0.415f,
                            h = 0.046f,
                            text = "پارسا صفایی",
                            backgroundColor = Color(0xFFF4E6FD),
                            textColor = Color(0xFF4B286D),
                            fontSize = 15.sp,
                        )
                        // Back arrow
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.052f, w = 0.15f, h = 0.072f,
                            contentDescription = "بازگشت به خانه",
                            testTag = "parent_appointments_back",
                            onClick = { currentTab = ParentTab.HOME },
                        )
                        // Calendar badge to open booking
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.78f, y = 0.052f, w = 0.19f, h = 0.080f,
                            contentDescription = "رزرو نوبت جدید",
                            testTag = "parent_appointments_new_badge",
                            onClick = { activeSheet = ParentSheet.LIVE_APPOINTMENTS },
                        )
                        // Card action areas ("تغییر زمان" / "جزئیات") open live Firestore appointments sheet
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.220f, w = 0.94f, h = 0.600f,
                            contentDescription = "مدیریت و تغییر زمان نوبت‌ها",
                            testTag = "parent_appointments_cards_area",
                            onClick = { activeSheet = ParentSheet.LIVE_APPOINTMENTS },
                        )
                        // Bottom nav bar
                        ParentMockupBottomBarHotspots(
                            frameW = w, frameH = h,
                            y = 0.890f, hBar = 0.085f,
                            onSelectTab = { currentTab = it },
                            onOpenMore = { activeSheet = ParentSheet.MORE },
                        )
                    }
                }

                ParentTab.VACCINES -> {
                    MockupPage(
                        drawableRes = R.drawable.screen_parent_vaccines,
                        contentDescription = "واکسیناسیون کودک",
                        imageAspectRatio = 624f / 1175f,
                    ) { w, h ->
                        // Replace erased "آنتی کریمی" with "آرزو کریمی"
                        MockupLabelOverlay(
                            frameW = w,
                            frameH = h,
                            x = 0.442f,
                            y = 0.444f,
                            w = 0.350f,
                            h = 0.046f,
                            text = "آرزو کریمی",
                            backgroundColor = Color(0xFFE1F5E9),
                            textColor = Color(0xFF1F4E44),
                            fontSize = 15.sp,
                        )
                        // Back arrow
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.062f, w = 0.15f, h = 0.072f,
                            contentDescription = "بازگشت به خانه",
                            testTag = "parent_vaccines_back",
                            onClick = { currentTab = ParentTab.HOME },
                        )
                        // Syringe header & vaccine cards -> open live Firestore vaccine checklist
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.80f, y = 0.055f, w = 0.17f, h = 0.085f,
                            contentDescription = "مشاهده برنامه واکسیناسیون زنده",
                            testTag = "parent_vaccines_badge",
                            onClick = { activeSheet = ParentSheet.LIVE_VACCINES },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.425f, w = 0.92f, h = 0.320f,
                            contentDescription = "بررسی و ثبت واکسن‌های کودک",
                            testTag = "parent_vaccines_cards_area",
                            onClick = { activeSheet = ParentSheet.LIVE_VACCINES },
                        )
                        // Bottom nav bar
                        ParentMockupBottomBarHotspots(
                            frameW = w, frameH = h,
                            y = 0.885f, hBar = 0.085f,
                            onSelectTab = { currentTab = it },
                            onOpenMore = { activeSheet = ParentSheet.MORE },
                        )
                    }
                }
            }
        }
    }

    if (activeSheet != ParentSheet.NONE) {
        LightBackendSheet(onDismiss = { activeSheet = ParentSheet.NONE }) {
            when (activeSheet) {
                ParentSheet.LIVE_HOME -> ParentHomeScreen(
                    parentName = parentName,
                    childrenState = childrenState,
                    selectedChild = selectedChild,
                    appointments = appointmentsList,
                    vaccinesForChild = childVaccines,
                    reminders = remindersList,
                    onSelectChild = vm::selectChild,
                    onMarkReminderRead = vm::markReminderRead,
                    onNavigateGrowth = {
                        activeSheet = ParentSheet.NONE
                        currentTab = ParentTab.GROWTH
                    },
                    onNavigateVaccines = {
                        activeSheet = ParentSheet.NONE
                        currentTab = ParentTab.VACCINES
                    },
                    onNavigateAppointments = {
                        activeSheet = ParentSheet.NONE
                        currentTab = ParentTab.APPOINTMENTS
                    },
                    onNavigateChildren = { activeSheet = ParentSheet.CHILDREN },
                    onNavigateVisits = { activeSheet = ParentSheet.VISITS },
                    onNavigateEmergency = { activeSheet = ParentSheet.EMERGENCY },
                    onSwitchRole = {
                        activeSheet = ParentSheet.NONE
                        onSwitchRole()
                    },
                )

                ParentSheet.LIVE_GROWTH -> ParentGrowthScreen(
                    selectedChild = selectedChild,
                    growthState = growthState,
                    isSaving = isSaving,
                    onAddRecord = vm::addGrowthRecord,
                    onDeleteRecord = vm::deleteGrowthRecord,
                    onBack = { activeSheet = ParentSheet.NONE },
                )

                ParentSheet.LIVE_APPOINTMENTS -> ParentAppointmentsScreen(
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
                    onBack = { activeSheet = ParentSheet.NONE },
                )

                ParentSheet.LIVE_VACCINES -> ParentVaccinesScreen(
                    selectedChild = selectedChild,
                    vaccineItems = childVaccines,
                    onToggleVaccine = { cid, item, done -> vm.toggleVaccine(cid, item, done) },
                    onBack = { activeSheet = ParentSheet.NONE },
                )

                ParentSheet.CHILDREN -> ParentChildrenScreen(
                    childrenState = childrenState,
                    isSaving = isSaving,
                    onBack = { activeSheet = ParentSheet.NONE },
                    onSaveChild = vm::saveChild,
                    onDeleteChild = vm::deleteChild,
                )

                ParentSheet.VISITS -> ParentVisitsScreen(
                    visitsState = visitsState,
                    selectedChild = selectedChild,
                    onBack = { activeSheet = ParentSheet.NONE },
                )

                ParentSheet.EMERGENCY -> EmergencyWarningSignsScreen(
                    onBack = { activeSheet = ParentSheet.NONE },
                )

                ParentSheet.MORE -> ParentMoreScreen(
                    onOpenChildren = { activeSheet = ParentSheet.CHILDREN },
                    onOpenVisits = { activeSheet = ParentSheet.VISITS },
                    onOpenEmergency = { activeSheet = ParentSheet.EMERGENCY },
                    onSwitchRole = {
                        activeSheet = ParentSheet.NONE
                        onSwitchRole()
                    },
                    onSignOut = {
                        activeSheet = ParentSheet.NONE
                        onSignOut()
                    },
                )

                ParentSheet.NONE -> Unit
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.ParentMockupBottomBarHotspots(
    frameW: androidx.compose.ui.unit.Dp,
    frameH: androidx.compose.ui.unit.Dp,
    y: Float,
    hBar: Float,
    onSelectTab: (ParentTab) -> Unit,
    onOpenMore: () -> Unit,
) {
    // Visual order from left to right in RTL mockups: بیشتر | واکسن | نوبت | رشد | خانه
    MockupHotspot(
        frameW = frameW, frameH = frameH,
        x = 0.03f, y = y, w = 0.18f, h = hBar,
        contentDescription = "بیشتر",
        testTag = "parent_nav_more",
        onClick = onOpenMore,
    )
    MockupHotspot(
        frameW = frameW, frameH = frameH,
        x = 0.22f, y = y, w = 0.18f, h = hBar,
        contentDescription = "واکسن",
        testTag = "parent_nav_vaccines",
        onClick = { onSelectTab(ParentTab.VACCINES) },
    )
    MockupHotspot(
        frameW = frameW, frameH = frameH,
        x = 0.41f, y = y, w = 0.18f, h = hBar,
        contentDescription = "نوبت‌ها",
        testTag = "parent_nav_appointments",
        onClick = { onSelectTab(ParentTab.APPOINTMENTS) },
    )
    MockupHotspot(
        frameW = frameW, frameH = frameH,
        x = 0.60f, y = y, w = 0.18f, h = hBar,
        contentDescription = "رشد",
        testTag = "parent_nav_growth",
        onClick = { onSelectTab(ParentTab.GROWTH) },
    )
    MockupHotspot(
        frameW = frameW, frameH = frameH,
        x = 0.78f, y = y, w = 0.19f, h = hBar,
        contentDescription = "خانه",
        testTag = "parent_nav_home",
        onClick = { onSelectTab(ParentTab.HOME) },
    )
}
