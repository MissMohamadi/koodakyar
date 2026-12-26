package com.example.ui.doctor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.time.JalaliCalendar
import com.example.core.time.toEnglishDigits
import com.example.core.time.toPersianDigits
import com.example.data.ClinicConstants
import com.example.data.model.Appointment
import com.example.data.model.AppointmentStatus
import com.example.data.model.ChildProfile
import com.example.data.model.ChildSex
import com.example.data.model.GrowthRecord
import com.example.data.model.UiState
import com.example.data.model.VaccineEvent
import com.example.data.model.VaccineTemplate
import com.example.data.model.VisitPrivateNote
import com.example.data.model.VisitSummary
import com.example.ui.common.PastelBrandLogo
import com.example.ui.common.PastelChildAvatar
import com.example.ui.common.PastelHeartDivider
import com.example.ui.common.PastelIllustration
import com.example.ui.common.PastelOutlinedPillButton
import com.example.ui.common.PastelRoundBackButton
import com.example.ui.common.PastelSparkleDashes
import com.example.ui.common.PastelStatusPill
import com.example.ui.common.PersianSearchField
import com.example.ui.common.normalizePersianForSearch
import com.example.ui.common.pastelCardTint
import com.example.ui.theme.BerryOnPrimaryContainer
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryContainer
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelMintBorder
import com.example.ui.theme.PastelPeachBorder
import com.example.ui.theme.PastelRoseBorder
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer

@Composable
fun DoctorHomeScreen(
    doctorName: String,
    children: List<ChildProfile>,
    appointmentsState: UiState<List<Appointment>>,
    growthRecords: List<GrowthRecord>,
    onOpenToday: () -> Unit,
    onOpenPatients: () -> Unit,
    onOpenVaccines: () -> Unit,
    onOpenPatient: (ChildProfile) -> Unit,
) {
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")
    val (roseBg, roseInk) = pastelCardTint("rose")

    val todayIso = remember { JalaliCalendar.todayTehran().formattedIso() }
    val allAppointments = (appointmentsState as? UiState.Success)?.data ?: emptyList()
    val highlightAppointment = remember(allAppointments, todayIso) {
        allAppointments.firstOrNull {
            it.gregorianDate >= todayIso &&
                it.parsedStatus !in listOf(AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW, AppointmentStatus.COMPLETED)
        } ?: allAppointments.lastOrNull()
    }
    val latestGrowth = remember(growthRecords) {
        growthRecords.maxByOrNull { it.recordedGregorian }
    }
    val growthChild = remember(latestGrowth, children) {
        latestGrowth?.let { lg -> children.find { it.id == lg.childId } }
    }
    val hasPending = remember(allAppointments) {
        allAppointments.any { it.parsedStatus == AppointmentStatus.PENDING }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Top header: compact brand logo on right, notification bell with dot on left
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PastelBrandLogo(showSubtitle = false, compact = true)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    IconButton(onClick = onOpenToday, modifier = Modifier.testTag("doctor_home_bell")) {
                        Icon(
                            Icons.Filled.NotificationsNone,
                            contentDescription = "اعلان نوبت‌های امروز",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    if (hasPending || highlightAppointment != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(BerryPrimary),
                        )
                    }
                }
            }
        }

        // Soft pink doctor greeting banner matching mockup
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = BerryPrimaryContainer.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, PastelRoseBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = BerryPrimary, modifier = Modifier.size(22.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "سلام، $doctorName",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BerryOnPrimaryContainer,
                    )
                    Text(
                        text = "امیدواریم روزی پر از سلامت و لبخند داشته باشید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Top 3 primary pastel tiles: نوبت‌ها | واکسیناسیون | رشد کودک
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DoctorHomeTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.CalendarMonth,
                label = "نوبت‌ها",
                bg = mintBg,
                border = PastelMintBorder,
                ink = mintInk,
                testTag = "doctor_tile_appointments",
                onClick = onOpenToday,
            )
            DoctorHomeTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Vaccines,
                label = "واکسیناسیون",
                bg = peachBg,
                border = PastelPeachBorder,
                ink = peachInk,
                testTag = "doctor_tile_vaccines",
                onClick = onOpenVaccines,
            )
            DoctorHomeTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.ShowChart,
                label = "رشد کودک",
                bg = lavBg,
                border = PastelLavenderBorder,
                ink = lavInk,
                testTag = "doctor_tile_growth",
                onClick = onOpenPatients,
            )
        }

        // Flanked section title: دسترسی سریع
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            PastelSparkleDashes(isLeftSide = false)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "دسترسی سریع",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.width(8.dp))
            PastelSparkleDashes(isLeftSide = true)
        }

        // Secondary 3 tiles: گزارش‌ها | معاینه‌ها | بیماران
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DoctorHomeTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Assessment,
                label = "گزارش‌ها",
                bg = lavBg,
                border = PastelLavenderBorder,
                ink = lavInk,
                testTag = "doctor_quick_reports",
                onClick = onOpenPatients,
            )
            DoctorHomeTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.FactCheck,
                label = "معاینه‌ها",
                bg = mintBg,
                border = PastelMintBorder,
                ink = mintInk,
                testTag = "doctor_quick_visits",
                onClick = onOpenToday,
            )
            DoctorHomeTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Groups,
                label = "بیماران",
                bg = roseBg,
                border = PastelRoseBorder,
                ink = roseInk,
                testTag = "doctor_quick_patients",
                onClick = onOpenPatients,
            )
        }

        // Flanked section title: نوبت‌های امروز
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            PastelSparkleDashes(isLeftSide = false)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "نوبت‌های امروز",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.width(8.dp))
            PastelSparkleDashes(isLeftSide = true)
        }

        // Highlighted Today Appointment white card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable {
                    val matched = highlightAppointment?.let { ap -> children.find { it.id == ap.childId } }
                    if (matched != null) onOpenPatient(matched) else onOpenToday()
                },
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (highlightAppointment != null) {
                    val child = children.find { it.id == highlightAppointment.childId }
                    val isGirl = child?.sex?.equals("girl", true) == true || child?.sex?.equals("F", true) == true
                    PastelChildAvatar(
                        name = highlightAppointment.childName,
                        sex = if (isGirl) "F" else "M",
                        size = 54.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = highlightAppointment.childName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "ساعت ${highlightAppointment.timeHHmm.toPersianDigits()} · ${highlightAppointment.reason}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape).background(lavBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = lavInk)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("نوبت فعالی ثبت نشده است", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("برای مشاهده همه نوبت‌ها لمس کنید", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = lavBg,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "باز کردن", tint = lavInk)
                    }
                }
            }
        }

        // Latest growth summary mint card matching mockup
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = mintBg,
            border = BorderStroke(1.dp, PastelMintBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable {
                    if (growthChild != null) onOpenPatient(growthChild) else onOpenPatients()
                },
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ShowChart, contentDescription = null, tint = mintInk, modifier = Modifier.size(26.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (growthChild != null) "آخرین وضعیت رشد (${growthChild.name})" else "آخرین وضعیت رشد",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = mintInk,
                    )
                    Text(
                        text = if (latestGrowth != null) {
                            buildList {
                                latestGrowth.weightKg?.let { add("وزن: ${it.toPersianDigits(1)} کیلوگرم") }
                                latestGrowth.heightCm?.let { add("قد: ${it.toPersianDigits(1)} سانتی‌متر") }
                            }.joinToString(" | ").ifBlank { latestGrowth.recordedJalali.toPersianDigits() }
                        } else {
                            "برای بررسی وضعیت رشد پرونده بیماران را باز کنید."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(26.dp))
            }
        }

        PastelHeartDivider()
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun DoctorHomeTile(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    bg: Color,
    border: Color,
    ink: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ink,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun DoctorMoreScreen(
    doctorName: String,
    onOpenVaccines: () -> Unit,
    onOpenPatients: () -> Unit,
    onSwitchRole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")
    val (roseBg, roseInk) = pastelCardTint("rose")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "حساب کاربری پزشک",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = doctorName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DoctorMoreMenuCard(Icons.Filled.Vaccines, "برنامه واکسیناسیون مطب", "ویرایش و تأیید علمی واکسن‌ها", peachInk, peachBg, PastelPeachBorder, onOpenVaccines)
        DoctorMoreMenuCard(Icons.Filled.Groups, "پرونده بیماران", "جستجو و مشاهده خلاصه یک‌صفحه‌ای", lavInk, lavBg, PastelLavenderBorder, onOpenPatients)
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
        DoctorMoreMenuCard(Icons.Filled.SwapHoriz, "تغییر نقش کاربری", "ورود به پنل والد یا منشی", mintInk, mintBg, PastelMintBorder, onSwitchRole)
        DoctorMoreMenuCard(Icons.AutoMirrored.Filled.Logout, "خروج از حساب", "خروج امن از حساب گوگل", roseInk, roseBg, PastelRoseBorder, onSignOut)
        PastelHeartDivider()
    }
}

@Composable
private fun DoctorMoreMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    bg: Color,
    border: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun DoctorTodayScreen(
    doctorName: String,
    children: List<ChildProfile>,
    appointmentsState: UiState<List<Appointment>>,
    onUpdateStatus: (Appointment, AppointmentStatus) -> Unit,
    onOpenPatient: (ChildProfile) -> Unit,
    onRecordVisit: (ChildProfile, Appointment?) -> Unit,
    onSwitchRole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    var filterMode by remember { mutableStateOf("upcoming") } // today | upcoming | all
    val today = remember { JalaliCalendar.todayTehran() }
    val todayIso = remember(today) { today.formattedIso() }
    val todayLabel = remember(today) {
        val w = JalaliCalendar.WEEKDAY_NAMES_FULL.getOrElse(today.dayOfWeekSaturdayFirst()) { "" }
        "$w، ${today.toJalali().formattedReadable()}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Storybook Doctor Hero Banner
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = peachBg,
            border = BorderStroke(1.2.dp, PastelPeachBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                    modifier = Modifier.size(84.dp),
                ) {
                    PastelIllustration(
                        resId = R.drawable.img_hero_pediatric_care_1798321550466,
                        contentDescription = "تصویر پزشک اطفال",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doctorName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = peachInk,
                    )
                    Text(
                        text = "$todayLabel · تهران ${JalaliCalendar.currentTehranTimeFormatted()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = peachInk.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "پنل پزشک — دسترسی کامل به پرونده بیماران و یادداشت محرمانه",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(onClick = onSwitchRole, modifier = Modifier.testTag("doctor_switch_role_button")) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "تغییر نقش", tint = peachInk)
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("doctor_sign_out_button")) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "خروج", tint = peachInk)
                        }
                    }
                }
            }
        }

        // Rounded Pastel Filter Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "today" to "امروز",
                "upcoming" to "پیش‌رو",
                "all" to "همه نوبت‌ها",
            ).forEach { (key, label) ->
                val selected = filterMode == key
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) mintBg else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) mintInk.copy(alpha = 0.5f) else if (dark) MaterialTheme.colorScheme.outline else PastelLavenderBorder,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable { filterMode = key },
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (key == "all") Icons.Filled.Schedule else Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = if (selected) mintInk else lavInk,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) mintInk else lavInk,
                        )
                    }
                }
            }
        }

        when (appointmentsState) {
            UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            is UiState.Error -> Surface(shape = RoundedCornerShape(22.dp), color = StatusErrorContainer, modifier = Modifier.fillMaxWidth()) {
                Text(appointmentsState.messageFa, color = StatusError, modifier = Modifier.padding(16.dp))
            }
            is UiState.Success -> {
                val filtered = remember(appointmentsState.data, filterMode, todayIso) {
                    when (filterMode) {
                        "today" -> appointmentsState.data.filter { it.gregorianDate == todayIso }
                        "upcoming" -> appointmentsState.data.filter {
                            it.gregorianDate >= todayIso &&
                                it.parsedStatus !in listOf(AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW)
                        }
                        else -> appointmentsState.data.asReversed()
                    }
                }
                if (filtered.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Filled.MedicalServices, null, tint = peachInk, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (filterMode == "today") "برای امروز نوبتی ثبت نشده است." else "نوبتی در این بازه یافت نشد.",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            if (filterMode == "today") {
                                Spacer(Modifier.height(8.dp))
                                PastelOutlinedPillButton(
                                    text = "مشاهده نوبت‌های پیش‌رو",
                                    onClick = { filterMode = "upcoming" },
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filtered, key = { it.id }) { appt ->
                            val child = children.find { it.id == appt.childId }
                            val isGirl = child?.sex?.equals("girl", true) == true || child?.sex?.equals("F", true) == true
                            val isTerminal = appt.parsedStatus in listOf(
                                AppointmentStatus.COMPLETED,
                                AppointmentStatus.CANCELLED,
                                AppointmentStatus.NO_SHOW,
                            )
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        PastelChildAvatar(
                                            name = appt.childName,
                                            sex = if (isGirl) "F" else "M",
                                            size = 54.dp,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    appt.childName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                DoctorStatusBadge(appt.parsedStatus)
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                "${appt.jalaliDate.toPersianDigits()} · ساعت ${appt.timeHHmm.toPersianDigits()} · ${appt.parentName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                "علت مراجعه: ${appt.reason}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = lavInk,
                                            )
                                        }
                                    }

                                    // Real clinic action pills only (NO fake video-call button!)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (child != null) {
                                            Button(
                                                onClick = { onRecordVisit(child, appt) },
                                                shape = RoundedCornerShape(50),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = mintBg,
                                                    contentColor = mintInk,
                                                ),
                                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                                modifier = Modifier.height(48.dp).testTag("doctor_record_visit_${appt.id}"),
                                            ) {
                                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("ثبت ویزیت", fontWeight = FontWeight.Bold)
                                            }
                                            PastelOutlinedPillButton(
                                                text = "خلاصه بیمار",
                                                icon = Icons.Filled.Description,
                                                onClick = { onOpenPatient(child) },
                                            )
                                        }
                                        if (!isTerminal) {
                                            if (appt.parsedStatus != AppointmentStatus.IN_VISIT) {
                                                PastelOutlinedPillButton(
                                                    text = "شروع ویزیت",
                                                    borderColor = if (dark) MaterialTheme.colorScheme.primary else PastelRoseBorder,
                                                    contentColor = MaterialTheme.colorScheme.primary,
                                                    onClick = { onUpdateStatus(appt, AppointmentStatus.IN_VISIT) },
                                                )
                                            }
                                            TextButton(
                                                onClick = { onUpdateStatus(appt, AppointmentStatus.NO_SHOW) },
                                                modifier = Modifier.height(48.dp),
                                            ) { Text("عدم حضور", color = StatusError, fontWeight = FontWeight.SemiBold) }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            PastelHeartDivider()
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorStatusBadge(status: AppointmentStatus) {
    val (bg, fg, icon) = when (status) {
        AppointmentStatus.CONFIRMED, AppointmentStatus.COMPLETED -> Triple(StatusSuccessContainer, StatusSuccess, Icons.Filled.CheckCircle)
        AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW -> Triple(StatusErrorContainer, StatusError, Icons.Filled.Cancel)
        AppointmentStatus.IN_VISIT -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Icons.Filled.MedicalServices)
        AppointmentStatus.PENDING -> Triple(StatusWarningContainer, StatusWarning, Icons.Filled.Schedule)
    }
    PastelStatusPill(label = status.labelFa, bgColor = bg, fgColor = fg, icon = icon)
}

@Composable
fun DoctorPatientsScreen(
    childrenState: UiState<List<ChildProfile>>,
    onOpenPatient: (ChildProfile) -> Unit,
) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "جستجو و پرونده بیماران",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        val quickPatientSuggestions = remember(childrenState) {
            (childrenState as? UiState.Success)?.data
                ?.map { it.name }
                ?.filter { it.isNotBlank() }
                ?.distinct()
                ?.take(5)
                ?: emptyList()
        }
        PersianSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = "نام کودک یا نام خانواده...",
            quickSuggestions = quickPatientSuggestions,
            testTag = "doctor_patient_search_input",
        )

        when (childrenState) {
            UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is UiState.Error -> Text(childrenState.messageFa, color = StatusError)
            is UiState.Success -> {
                val filtered = remember(childrenState.data, query) {
                    val q = normalizePersianForSearch(query)
                    if (q.isEmpty()) childrenState.data
                    else childrenState.data.filter {
                        normalizePersianForSearch(it.name).contains(q) ||
                            normalizePersianForSearch(it.parentName).contains(q)
                    }
                }
                if (filtered.isEmpty()) {
                    Text("بیماری با این نام پیدا نشد.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filtered, key = { it.id }) { child ->
                            val isGirl = child.sex.equals("girl", true) || child.sex.equals("F", true)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable { onOpenPatient(child) }
                                    .testTag("doctor_patient_card_${child.id}"),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PastelChildAvatar(
                                        name = child.name,
                                        sex = if (isGirl) "F" else "M",
                                        size = 50.dp,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(child.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${JalaliCalendar.formatAgePersian(child.birthGregorian)} · ${child.parentName} · گروه خونی ${ClinicConstants.bloodTypeLabel(child.bloodType)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (child.allergies.isNotBlank() && child.allergies != "ندارد") {
                                            Text("حساسیت: ${child.allergies}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = StatusError)
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(14.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorPatientSummaryScreen(
    child: ChildProfile,
    growthRecords: List<GrowthRecord>,
    vaccineTemplates: List<VaccineTemplate>,
    vaccineEvents: List<VaccineEvent>,
    visits: List<VisitSummary>,
    privateNotes: List<VisitPrivateNote>,
    onBack: () -> Unit,
    onRecordVisit: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (lavBg, lavInk) = pastelCardTint("lavender")
    val isGirl = child.sex.equals("girl", true) || child.sex.equals("F", true)

    val childGrowth = remember(growthRecords, child.id) { growthRecords.filter { it.childId == child.id }.sortedByDescending { it.recordedGregorian } }
    val latestGrowth = childGrowth.firstOrNull()
    val childVisits = remember(visits, child.id) { visits.filter { it.childId == child.id }.sortedByDescending { it.visitGregorian } }
    val privateByVisit = remember(privateNotes) { privateNotes.associateBy { it.visitId } }
    val doneCount = remember(vaccineEvents, child.id) { vaccineEvents.count { it.childId == child.id && it.completed } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PastelRoundBackButton(onClick = onBack)
            Text("خلاصه یک‌صفحه‌ای بیمار", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PastelChildAvatar(name = child.name, sex = if (isGirl) "F" else "M", size = 56.dp)
                    Column {
                        Text(child.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "${ChildSex.fromKey(child.sex).labelFa} · ${JalaliCalendar.formatAgePersian(child.birthGregorian)} · تولد ${child.birthJalali.toPersianDigits()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text("ولی: ${child.parentName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PastelStatusPill(
                        label = ClinicConstants.bloodTypeLabel(child.bloodType),
                        bgColor = MaterialTheme.colorScheme.primaryContainer,
                        fgColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        icon = Icons.Filled.Bloodtype,
                    )
                    PastelStatusPill(
                        label = "واکسن انجام‌شده: ${doneCount.toPersianDigits()} از ${vaccineTemplates.size.toPersianDigits()}",
                        bgColor = mintBg,
                        fgColor = mintInk,
                    )
                }
                if (child.allergies.isNotBlank() && child.allergies != "ندارد") {
                    Surface(color = StatusErrorContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WarningAmber, null, tint = StatusError, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("حساسیت: ${child.allergies}", color = StatusError, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (child.chronicConditions.isNotBlank() && child.chronicConditions != "ندارد") {
                    Text("بیماری مزمن: ${child.chronicConditions}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = mintBg,
            border = if (dark) null else BorderStroke(1.dp, PastelMintBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("آخرین اندازه رشد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = mintInk)
                Spacer(Modifier.height(4.dp))
                if (latestGrowth == null) {
                    Text("رکورد رشدی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(
                        "${latestGrowth.recordedJalali.toPersianDigits()} · " + buildList {
                            latestGrowth.weightKg?.let { add("وزن ${it.toPersianDigits(1)} ک‌گ") }
                            latestGrowth.heightCm?.let { add("قد ${it.toPersianDigits(1)} س‌م") }
                            latestGrowth.headCm?.let { add("دور سر ${it.toPersianDigits(1)} س‌م") }
                        }.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Button(
            onClick = onRecordVisit,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("summary_record_visit_button"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("ثبت ویزیت جدید برای ${child.name}", fontWeight = FontWeight.Bold)
        }

        Text("سوابق ویزیت (همراه با بخش محرمانه پزشک)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (childVisits.isEmpty()) {
            Text("هنوز ویزیتی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            childVisits.forEach { visit ->
                val priv = privateByVisit[visit.id]
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("تاریخ ویزیت: ${visit.visitJalali.toPersianDigits()}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(visit.doctorName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("علائم: ${visit.symptoms.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                        Text("دستور به والد: ${visit.parentInstructions.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                        Text("داروها: ${visit.medicinesText.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Surface(
                            color = lavBg,
                            shape = RoundedCornerShape(18.dp),
                            border = if (dark) null else BorderStroke(1.dp, PastelLavenderBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, null, tint = lavInk, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("محرمانه — فقط پزشک", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = lavInk)
                                }
                                Text("تشخیص: ${priv?.diagnosis?.ifBlank { "—" } ?: "ثبت نشده"}", style = MaterialTheme.typography.bodySmall)
                                Text("یادداشت خصوصی: ${priv?.privateNote?.ifBlank { "—" } ?: "ثبت نشده"}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
        PastelHeartDivider()
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun DoctorRecordVisitScreen(
    child: ChildProfile,
    appointment: Appointment?,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: (JalaliCalendar.JalaliDate, String, String, String, String, String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    var visitDateText by remember { mutableStateOf(JalaliCalendar.todayTehran().toJalali().formattedIso()) }
    var symptoms by remember { mutableStateOf("") }
    var parentInstructions by remember { mutableStateOf("") }
    var medicinesText by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var privateNote by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PastelRoundBackButton(onClick = onBack)
            Column {
                Text("ثبت ویزیت جدید", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${child.name} · ${child.parentName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        OutlinedTextField(
            visitDateText,
            { visitDateText = it; errorMsg = null },
            label = { Text("تاریخ ویزیت شمسی *") },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        // Parent-visible section (Mint-accented white card)
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = if (dark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else BorderStroke(1.2.dp, PastelMintBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PastelStatusPill(label = "بخش قابل مشاهده برای والد", bgColor = mintBg, fgColor = mintInk)
                OutlinedTextField(symptoms, { symptoms = it; errorMsg = null }, label = { Text("علائم بیمار *") }, minLines = 2, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("visit_symptoms_input"))
                OutlinedTextField(parentInstructions, { parentInstructions = it; errorMsg = null }, label = { Text("دستورات مراقبتی برای والد *") }, minLines = 2, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("visit_instructions_input"))
                OutlinedTextField(medicinesText, { medicinesText = it }, label = { Text("داروها و دوز مصرف (تایپی توسط پزشک — بدون محاسبه خودکار)") }, minLines = 2, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("visit_medicines_input"))
            }
        }

        // Doctor-only confidential section (Lavender locked card)
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = lavBg,
            border = if (dark) BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary) else BorderStroke(1.2.dp, PastelLavenderBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, null, tint = lavInk, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("بخش محرمانه (فقط پزشک — در مجموعه جداگانه ذخیره می‌شود)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = lavInk)
                }
                OutlinedTextField(diagnosis, { diagnosis = it; errorMsg = null }, label = { Text("تشخیص پزشکی (محرمانه) *") }, minLines = 2, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("visit_diagnosis_input"))
                OutlinedTextField(privateNote, { privateNote = it }, label = { Text("یادداشت خصوصی پزشک (هرگز برای والد یا منشی نمایش داده نمی‌شود)") }, minLines = 3, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("visit_private_note_input"))
            }
        }

        if (errorMsg != null) {
            Text(errorMsg!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            enabled = !isSaving,
            shape = RoundedCornerShape(50),
            onClick = {
                val parsed = JalaliCalendar.parseJalali(visitDateText)
                when {
                    parsed == null -> errorMsg = "فرمت تاریخ شمسی صحیح نیست."
                    symptoms.trim().isEmpty() -> errorMsg = "لطفاً علائم بیمار را وارد کنید."
                    parentInstructions.trim().isEmpty() -> errorMsg = "لطفاً دستورات مراقبتی برای والد را وارد کنید."
                    diagnosis.trim().isEmpty() -> errorMsg = "لطفاً تشخیص پزشکی را در بخش محرمانه وارد کنید."
                    else -> onSave(parsed, symptoms, parentInstructions, medicinesText, diagnosis, privateNote)
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_visit_button"),
        ) {
            if (isSaving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(if (appointment != null) "ثبت ویزیت و تکمیل نوبت" else "ثبت ویزیت", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun DoctorVaccinesEditorScreen(
    templatesState: UiState<List<VaccineTemplate>>,
    isSaving: Boolean,
    onSaveTemplate: (String?, String, Int, String, String, Int, Boolean, () -> Unit) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onVerifyAll: (List<VaccineTemplate>) -> Unit,
) {
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")

    var editing by remember { mutableStateOf<VaccineTemplate?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "ویرایش برنامه واکسیناسیون",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            when (templatesState) {
                UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is UiState.Error -> Text(templatesState.messageFa, color = StatusError)
                is UiState.Success -> {
                    val hasUnverified = templatesState.data.any { it.sampleData || !it.verifiedByDoctor }
                    Surface(
                        color = if (hasUnverified) peachBg else mintBg,
                        shape = RoundedCornerShape(22.dp),
                        border = if (dark) null else BorderStroke(1.dp, if (hasUnverified) PastelPeachBorder else PastelMintBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (hasUnverified) Icons.Filled.WarningAmber else Icons.Filled.Verified,
                                    null,
                                    tint = if (hasUnverified) peachInk else mintInk,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (hasUnverified) "این برنامه هنوز به‌طور کامل توسط پزشک تأیید نشده است." else "برنامه واکسیناسیون توسط پزشک تأیید شده است.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasUnverified) peachInk else mintInk,
                                )
                            }
                            if (hasUnverified && templatesState.data.isNotEmpty()) {
                                Button(
                                    enabled = !isSaving,
                                    shape = RoundedCornerShape(50),
                                    onClick = { onVerifyAll(templatesState.data) },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تأیید کل برنامه توسط پزشک", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(templatesState.data, key = { it.id }) { tpl ->
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (tpl.verifiedByDoctor) mintBg else peachBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Vaccines, null, tint = if (tpl.verifiedByDoctor) mintInk else peachInk)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${tpl.name} (${tpl.doseLabel})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "سن هدف: ${tpl.targetAgeMonths.toPersianDigits()} ماهگی · ${if (tpl.verifiedByDoctor) "تأیید‌شده" else "در انتظار تأیید پزشک"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (tpl.verifiedByDoctor) StatusSuccess else peachInk,
                                        )
                                    }
                                    IconButton(onClick = { editing = tpl; showDialog = true }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "ویرایش واکسن", tint = MaterialTheme.colorScheme.tertiary)
                                    }
                                    IconButton(onClick = { onDeleteTemplate(tpl.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف واکسن", tint = StatusError)
                                    }
                                }
                            }
                        }
                        item {
                            PastelHeartDivider()
                            Spacer(Modifier.height(80.dp))
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { editing = null; showDialog = true },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomStart).padding(20.dp).testTag("add_vaccine_template_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "افزودن واکسن")
        }
    }

    if (showDialog) {
        VaccineTemplateDialog(
            initial = editing,
            isSaving = isSaving,
            onDismiss = { showDialog = false },
            onSave = { name, age, dose, desc, order, verified ->
                onSaveTemplate(editing?.id, name, age, dose, desc, order, verified) { showDialog = false }
            },
        )
    }
}

@Composable
private fun VaccineTemplateDialog(
    initial: VaccineTemplate?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Int, String, String, Int, Boolean) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var ageText by remember { mutableStateOf(initial?.targetAgeMonths?.toString() ?: "0") }
    var doseLabel by remember { mutableStateOf(initial?.doseLabel ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var orderText by remember { mutableStateOf(initial?.sortOrder?.toString() ?: "10") }
    var verified by remember { mutableStateOf(initial?.verifiedByDoctor ?: false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initial == null) "افزودن واکسن جدید" else "ویرایش واکسن", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it; errorMsg = null }, label = { Text("نام واکسن *") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(doseLabel, { doseLabel = it; errorMsg = null }, label = { Text("نوبت / برچسب سن *") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ageText, { ageText = it; errorMsg = null }, label = { Text("سن هدف (ماه) *") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(orderText, { orderText = it; errorMsg = null }, label = { Text("ترتیب نمایش") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("توضیحات") }, maxLines = 2, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = verified, onCheckedChange = { verified = it })
                    Text("تأیید‌شده توسط پزشک")
                }
                if (errorMsg != null) Text(errorMsg!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                shape = RoundedCornerShape(50),
                onClick = {
                    val age = ageText.toEnglishDigits().trim().toIntOrNull()
                    val order = orderText.toEnglishDigits().trim().toIntOrNull() ?: 10
                    when {
                        name.trim().isEmpty() -> errorMsg = "نام واکسن الزامی است."
                        doseLabel.trim().isEmpty() -> errorMsg = "برچسب نوبت الزامی است."
                        age == null || age !in 0..216 -> errorMsg = "سن هدف باید بین ۰ تا ۲۱۶ ماه باشد."
                        else -> onSave(name, age, doseLabel, description, order, verified)
                    }
                },
            ) { Text("ذخیره") }
        },
        dismissButton = { OutlinedButton(shape = RoundedCornerShape(50), onClick = onDismiss) { Text("انصراف") } },
    )
}
