package com.example.ui.doctor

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
import com.example.data.model.Appointment
import com.example.data.model.ChildProfile
import com.example.data.model.UiState
import com.example.ui.common.LightBackendSheet
import com.example.ui.common.MockupHotspot
import com.example.ui.common.MockupPage
import com.example.ui.theme.CreamBackground

private enum class DoctorTab {
    HOME, TODAY
}

private enum class DoctorSheet {
    NONE,
    LIVE_HOME,
    LIVE_TODAY,
    PATIENTS,
    VACCINES,
    PATIENT_SUMMARY,
    RECORD_VISIT,
    MORE,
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

    var currentTab by remember { mutableStateOf(DoctorTab.HOME) }
    var activeSheet by remember { mutableStateOf(DoctorSheet.NONE) }
    var summaryChild by remember { mutableStateOf<ChildProfile?>(null) }
    var recordVisitPair by remember { mutableStateOf<Pair<ChildProfile, Appointment?>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    if (activeSheet != DoctorSheet.NONE) {
        BackHandler {
            activeSheet = DoctorSheet.NONE
            summaryChild = null
            recordVisitPair = null
        }
    } else if (currentTab != DoctorTab.HOME) {
        BackHandler { currentTab = DoctorTab.HOME }
    }

    val childrenList = (childrenState as? UiState.Success)?.data ?: emptyList()
    val growthList = (growthState as? UiState.Success)?.data ?: emptyList()
    val templatesList = (templatesState as? UiState.Success)?.data ?: emptyList()
    val eventsList = (eventsState as? UiState.Success)?.data ?: emptyList()
    val visitsList = (visitsState as? UiState.Success)?.data ?: emptyList()
    val privateList = (privateNotesState as? UiState.Success)?.data ?: emptyList()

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
                DoctorTab.HOME -> {
                    MockupPage(
                        drawableRes = R.drawable.screen_doctor_home,
                        contentDescription = "پنل خانه پزشک کودک‌یار",
                        imageAspectRatio = 600f / 1230f,
                    ) { w, h ->
                        // Notification bell -> Today appointments sheet
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.055f, w = 0.14f, h = 0.070f,
                            contentDescription = "نوبت‌ها و اعلان‌های امروز",
                            testTag = "doctor_home_bell",
                            onClick = { activeSheet = DoctorSheet.LIVE_TODAY },
                        )
                        // Top 3 square tiles: Growth | Vaccines | Appointments
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.05f, y = 0.268f, w = 0.29f, h = 0.135f,
                            contentDescription = "رشد کودک",
                            testTag = "doctor_tile_growth",
                            onClick = {
                                val firstChild = childrenList.firstOrNull()
                                if (firstChild != null) {
                                    summaryChild = firstChild
                                    activeSheet = DoctorSheet.PATIENT_SUMMARY
                                } else {
                                    activeSheet = DoctorSheet.PATIENTS
                                }
                            },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.355f, y = 0.268f, w = 0.29f, h = 0.135f,
                            contentDescription = "واکسیناسیون",
                            testTag = "doctor_tile_vaccines",
                            onClick = { activeSheet = DoctorSheet.VACCINES },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.66f, y = 0.268f, w = 0.29f, h = 0.135f,
                            contentDescription = "نوبت‌های مطب",
                            testTag = "doctor_tile_appointments",
                            onClick = { currentTab = DoctorTab.TODAY },
                        )
                        // Quick access 3 tiles: Patients | Record Visit | Reports
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.05f, y = 0.475f, w = 0.29f, h = 0.105f,
                            contentDescription = "بیماران",
                            testTag = "doctor_quick_patients",
                            onClick = { activeSheet = DoctorSheet.PATIENTS },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.355f, y = 0.475f, w = 0.29f, h = 0.105f,
                            contentDescription = "ثبت معاینه",
                            testTag = "doctor_quick_visits",
                            onClick = { activeSheet = DoctorSheet.LIVE_TODAY },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.66f, y = 0.475f, w = 0.29f, h = 0.105f,
                            contentDescription = "گزارش‌های مطب",
                            testTag = "doctor_quick_reports",
                            onClick = { activeSheet = DoctorSheet.LIVE_HOME },
                        )
                        // Today's patient card & growth summary card
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.648f, w = 0.92f, h = 0.115f,
                            contentDescription = "مشاهده پرونده بیمار امروز",
                            testTag = "doctor_today_patient_card",
                            onClick = { activeSheet = DoctorSheet.LIVE_TODAY },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.778f, w = 0.92f, h = 0.095f,
                            contentDescription = "آخرین وضعیت رشد بیمار",
                            testTag = "doctor_growth_status_card",
                            onClick = { activeSheet = DoctorSheet.PATIENTS },
                        )
                        // Bottom nav bar (5 items: بیشتر | واکسن | نوبت‌ها | رشد | خانه)
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.890f, w = 0.18f, h = 0.084f,
                            contentDescription = "بیشتر",
                            testTag = "doctor_nav_more",
                            onClick = { activeSheet = DoctorSheet.MORE },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.22f, y = 0.890f, w = 0.18f, h = 0.084f,
                            contentDescription = "واکسن‌ها",
                            testTag = "doctor_nav_vaccines",
                            onClick = { activeSheet = DoctorSheet.VACCINES },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.41f, y = 0.890f, w = 0.18f, h = 0.084f,
                            contentDescription = "نوبت‌ها",
                            testTag = "doctor_nav_today",
                            onClick = { currentTab = DoctorTab.TODAY },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.60f, y = 0.890f, w = 0.18f, h = 0.084f,
                            contentDescription = "بیماران و رشد",
                            testTag = "doctor_nav_patients",
                            onClick = { activeSheet = DoctorSheet.PATIENTS },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.78f, y = 0.890f, w = 0.19f, h = 0.084f,
                            contentDescription = "خانه",
                            testTag = "doctor_nav_home",
                            onClick = { activeSheet = DoctorSheet.LIVE_HOME },
                        )
                    }
                }

                DoctorTab.TODAY -> {
                    MockupPage(
                        drawableRes = R.drawable.screen_doctor_dashboard,
                        contentDescription = "نوبت‌های امروز پزشک",
                        imageAspectRatio = 852f / 1846f,
                    ) { w, h ->
                        // Top-right stethoscope icon -> Doctor More / Role Switch / Sign Out
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.82f, y = 0.050f, w = 0.14f, h = 0.070f,
                            contentDescription = "تنظیمات و تغییر نقش",
                            testTag = "doctor_dashboard_settings",
                            onClick = { activeSheet = DoctorSheet.MORE },
                        )
                        // Filter pills ("همه نوبت‌ها" | "پیش‌رو" | "امروز") + Cards area -> Live DoctorTodayScreen
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.03f, y = 0.292f, w = 0.94f, h = 0.560f,
                            contentDescription = "مدیریت زنده نوبت‌ها و ثبت ویزیت حضوری",
                            testTag = "doctor_dashboard_live_area",
                            onClick = { activeSheet = DoctorSheet.LIVE_TODAY },
                        )
                        // Bottom nav bar (4 items: بیشتر | بیماران | نوبت‌ها | خانه)
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.04f, y = 0.885f, w = 0.22f, h = 0.082f,
                            contentDescription = "بیشتر",
                            testTag = "doctor_dash_nav_more",
                            onClick = { activeSheet = DoctorSheet.MORE },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.26f, y = 0.885f, w = 0.22f, h = 0.082f,
                            contentDescription = "بیماران",
                            testTag = "doctor_dash_nav_patients",
                            onClick = { activeSheet = DoctorSheet.PATIENTS },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.48f, y = 0.885f, w = 0.24f, h = 0.082f,
                            contentDescription = "نوبت‌های زنده",
                            testTag = "doctor_dash_nav_today",
                            onClick = { activeSheet = DoctorSheet.LIVE_TODAY },
                        )
                        MockupHotspot(
                            frameW = w, frameH = h,
                            x = 0.74f, y = 0.885f, w = 0.22f, h = 0.082f,
                            contentDescription = "خانه پزشک",
                            testTag = "doctor_dash_nav_home",
                            onClick = { currentTab = DoctorTab.HOME },
                        )
                    }
                }
            }
        }
    }

    if (activeSheet != DoctorSheet.NONE) {
        LightBackendSheet(
            onDismiss = {
                activeSheet = DoctorSheet.NONE
                summaryChild = null
                recordVisitPair = null
            },
        ) {
            when (activeSheet) {
                DoctorSheet.LIVE_HOME -> DoctorHomeScreen(
                    doctorName = doctorName,
                    children = childrenList,
                    appointmentsState = appointmentsState,
                    growthRecords = growthList,
                    onOpenToday = {
                        activeSheet = DoctorSheet.NONE
                        currentTab = DoctorTab.TODAY
                    },
                    onOpenPatients = { activeSheet = DoctorSheet.PATIENTS },
                    onOpenVaccines = { activeSheet = DoctorSheet.VACCINES },
                    onOpenPatient = { child ->
                        summaryChild = child
                        activeSheet = DoctorSheet.PATIENT_SUMMARY
                    },
                )

                DoctorSheet.LIVE_TODAY -> DoctorTodayScreen(
                    doctorName = doctorName,
                    children = childrenList,
                    appointmentsState = appointmentsState,
                    onUpdateStatus = vm::updateAppointmentStatus,
                    onOpenPatient = { child ->
                        summaryChild = child
                        activeSheet = DoctorSheet.PATIENT_SUMMARY
                    },
                    onRecordVisit = { child, appt ->
                        recordVisitPair = child to appt
                        activeSheet = DoctorSheet.RECORD_VISIT
                    },
                    onSwitchRole = {
                        activeSheet = DoctorSheet.NONE
                        onSwitchRole()
                    },
                    onSignOut = {
                        activeSheet = DoctorSheet.NONE
                        onSignOut()
                    },
                )

                DoctorSheet.PATIENTS -> DoctorPatientsScreen(
                    childrenState = childrenState,
                    onOpenPatient = { child ->
                        summaryChild = child
                        activeSheet = DoctorSheet.PATIENT_SUMMARY
                    },
                )

                DoctorSheet.VACCINES -> DoctorVaccinesEditorScreen(
                    templatesState = templatesState,
                    isSaving = isSaving,
                    onSaveTemplate = vm::saveVaccineTemplate,
                    onDeleteTemplate = vm::deleteVaccineTemplate,
                    onVerifyAll = vm::verifyAllVaccines,
                )

                DoctorSheet.PATIENT_SUMMARY -> {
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
                                activeSheet = DoctorSheet.PATIENTS
                            },
                            onRecordVisit = {
                                recordVisitPair = sc to null
                                activeSheet = DoctorSheet.RECORD_VISIT
                            },
                        )
                    } else {
                        DoctorPatientsScreen(
                            childrenState = childrenState,
                            onOpenPatient = { child -> summaryChild = child },
                        )
                    }
                }

                DoctorSheet.RECORD_VISIT -> {
                    val rv = recordVisitPair
                    if (rv != null) {
                        DoctorRecordVisitScreen(
                            child = rv.first,
                            appointment = rv.second,
                            isSaving = isSaving,
                            onBack = {
                                recordVisitPair = null
                                activeSheet = DoctorSheet.LIVE_TODAY
                            },
                            onSave = { date, sym, inst, meds, diag, priv ->
                                vm.recordVisit(rv.first, rv.second, date, sym, inst, meds, diag, priv) {
                                    recordVisitPair = null
                                    activeSheet = DoctorSheet.NONE
                                }
                            },
                        )
                    }
                }

                DoctorSheet.MORE -> DoctorMoreScreen(
                    doctorName = doctorName,
                    onOpenVaccines = { activeSheet = DoctorSheet.VACCINES },
                    onOpenPatients = { activeSheet = DoctorSheet.PATIENTS },
                    onSwitchRole = {
                        activeSheet = DoctorSheet.NONE
                        onSwitchRole()
                    },
                    onSignOut = {
                        activeSheet = DoctorSheet.NONE
                        onSignOut()
                    },
                )

                DoctorSheet.NONE -> Unit
            }
        }
    }
}
