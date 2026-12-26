package com.example.ui.parent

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.time.JalaliCalendar
import com.example.core.time.toPersianDigits
import com.example.data.model.Appointment
import com.example.data.model.AppointmentStatus
import com.example.data.model.ChildProfile
import com.example.data.model.InAppReminder
import com.example.data.model.UiState
import com.example.ui.common.PastelHeartDivider
import com.example.ui.common.PastelIllustration
import com.example.ui.common.PastelStatusPill
import com.example.ui.common.pastelCardTint
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelMintBorder
import com.example.ui.theme.PastelPeachBorder
import com.example.ui.theme.PastelRoseBorder
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer

@Composable
fun ParentHomeScreen(
    parentName: String,
    childrenState: UiState<List<ChildProfile>>,
    selectedChild: ChildProfile?,
    appointments: List<Appointment>,
    vaccinesForChild: List<ChildVaccineItem>,
    reminders: List<InAppReminder>,
    onSelectChild: (String) -> Unit,
    onMarkReminderRead: (String) -> Unit,
    onNavigateGrowth: () -> Unit,
    onNavigateVaccines: () -> Unit,
    onNavigateAppointments: () -> Unit,
    onNavigateChildren: () -> Unit,
    onNavigateVisits: () -> Unit,
    onNavigateEmergency: () -> Unit,
    onSwitchRole: () -> Unit,
) {
    val dark = false
    val today = remember { JalaliCalendar.todayTehran() }
    val todayLabel = remember(today) {
        val w = JalaliCalendar.WEEKDAY_NAMES_FULL.getOrElse(today.dayOfWeekSaturdayFirst()) { "" }
        "$w، ${today.toJalali().formattedReadable()}"
    }

    val nextAppointment = remember(appointments, selectedChild) {
        val now = System.currentTimeMillis()
        appointments
            .filter {
                (selectedChild == null || it.childId == selectedChild.id) &&
                    it.slotEpochMillis > now &&
                    it.parsedStatus in listOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)
            }
            .minByOrNull { it.slotEpochMillis }
    }

    val nextVaccine = remember(vaccinesForChild) {
        vaccinesForChild.firstOrNull { it.status == VaccineStatus.OVERDUE }
            ?: vaccinesForChild.firstOrNull { it.status == VaccineStatus.UPCOMING }
    }

    val unreadReminders = remember(reminders) { reminders.filter { !it.readFlag } }
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")
    val (roseBg, roseInk) = pastelCardTint("rose")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Storybook Pediatric Hero Header matching the pastel dashboard mockup
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سلام، $parentName",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "$todayLabel · تهران ${JalaliCalendar.currentTehranTimeFormatted()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onSwitchRole)
                                .testTag("parent_switch_role_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Filled.SwapHoriz,
                                    contentDescription = "تغییر نقش",
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "تغییر نقش",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = mintBg,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                        modifier = Modifier.size(104.dp),
                    ) {
                        PastelIllustration(
                            resId = R.drawable.img_hero_pediatric_care_1798321550466,
                            contentDescription = "تصویر پزشک و کودک",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                // Child Switcher Pills
                if (childrenState is UiState.Success && childrenState.data.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        childrenState.data.forEach { child ->
                            val isSelected = selectedChild?.id == child.id
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(50),
                                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSelectChild(child.id) }
                                    .testTag("select_child_${child.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Text(
                                        text = "${child.name} (${JalaliCalendar.formatAgePersian(child.birthGregorian)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                        Surface(
                            color = mintBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, PastelMintBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onNavigateChildren),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = mintInk, modifier = Modifier.size(16.dp))
                                Text("مدیریت", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = mintInk)
                            }
                        }
                    }
                }
            }
        }

        // Loading / Empty / Error for children
        when (childrenState) {
            UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
            }
            is UiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StatusErrorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(childrenState.messageFa, color = StatusError, modifier = Modifier.padding(16.dp))
                }
            }
            is UiState.Success -> {
                if (childrenState.data.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier.size(60.dp).clip(CircleShape).background(lavBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.ChildCare, contentDescription = null, tint = lavInk, modifier = Modifier.size(32.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("هنوز فرزندی ثبت نشده است", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onNavigateChildren,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(48.dp),
                            ) { Text("افزودن اولین فرزند") }
                        }
                    }
                }
            }
        }

        // Unread In-App Reminders section
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    tint = peachInk,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "یادآورهای داخل برنامه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            PastelStatusPill(
                label = "${unreadReminders.size.toPersianDigits()} خوانده‌نشده",
                bgColor = if (unreadReminders.isNotEmpty()) peachBg else MaterialTheme.colorScheme.surfaceVariant,
                fgColor = if (unreadReminders.isNotEmpty()) peachInk else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (unreadReminders.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "یادآور خوانده‌نشده‌ای ندارید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            unreadReminders.take(3).forEachIndexed { idx, rem ->
                val iconBg = if (idx % 2 == 0) mintBg else peachBg
                val iconTint = if (idx % 2 == 0) mintInk else peachInk
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(iconBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (idx % 2 == 0) Icons.Filled.EventAvailable else Icons.Filled.Vaccines,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rem.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                rem.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(
                            onClick = { onMarkReminderRead(rem.id) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = mintBg,
                                contentColor = mintInk,
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("خواندم", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Quick Actions Grid (3 Pastel Squares matching mockup: نمودار رشد | سوابق ویزیت | فرزندان من)
        Text(
            text = "دسترسی سریع",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 2.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.MonitorWeight,
                label = "نمودار رشد",
                tint = peachInk,
                bg = peachBg,
                border = PastelPeachBorder,
                onClick = onNavigateGrowth,
            )
            QuickActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.HistoryEdu,
                label = "سوابق ویزیت",
                tint = mintInk,
                bg = mintBg,
                border = PastelMintBorder,
                onClick = onNavigateVisits,
            )
            QuickActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.ChildCare,
                label = "فرزندان من",
                tint = lavInk,
                bg = lavBg,
                border = PastelLavenderBorder,
                onClick = onNavigateChildren,
            )
        }

        // Live Next Appointment & Next Vaccine summary cards
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onNavigateAppointments)
                .testTag("home_next_appointment_card"),
            shape = RoundedCornerShape(24.dp),
            color = mintBg,
            border = BorderStroke(1.dp, PastelMintBorder),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.EventAvailable,
                            contentDescription = null,
                            tint = mintInk,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "نوبت بعدی",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = mintInk,
                    )
                    if (nextAppointment != null) {
                        Text(
                            text = "${nextAppointment.jalaliDate.toPersianDigits()} · ساعت ${nextAppointment.timeHHmm.toPersianDigits()}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${nextAppointment.childName} — ${nextAppointment.reason}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = "نوبت پیش‌رویی ثبت نشده است",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "برای رزرو نوبت جدید لمس کنید",
                            style = MaterialTheme.typography.bodySmall,
                            color = mintInk.copy(alpha = 0.82f),
                        )
                    }
                }
                if (nextAppointment != null) {
                    PastelStatusPill(
                        label = nextAppointment.parsedStatus.labelFa,
                        bgColor = StatusSuccessContainer,
                        fgColor = StatusSuccess,
                    )
                }
            }
        }

        val isOverdue = nextVaccine?.status == VaccineStatus.OVERDUE
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onNavigateVaccines)
                .testTag("home_next_vaccine_card"),
            shape = RoundedCornerShape(24.dp),
            color = if (isOverdue) roseBg else peachBg,
            border = BorderStroke(1.dp, if (isOverdue) PastelRoseBorder else PastelPeachBorder),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Vaccines,
                            contentDescription = null,
                            tint = if (isOverdue) roseInk else peachInk,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "واکسن بعدی",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isOverdue) roseInk else peachInk,
                    )
                    if (nextVaccine != null) {
                        Text(
                            text = "${nextVaccine.template.name} — ${nextVaccine.template.doseLabel}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "وضعیت: ${nextVaccine.status.labelFa} · نیاز به تأیید پزشک",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            text = "همه واکسن‌های لیست ثبت شده‌اند",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Emergency Warning Signs Banner (Soft Rose pastel)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onNavigateEmergency)
                .testTag("home_emergency_banner"),
            shape = RoundedCornerShape(24.dp),
            color = roseBg,
            border = BorderStroke(1.2.dp, PastelRoseBorder),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(StatusError),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.WarningAmber,
                        contentDescription = "هشدار اورژانسی",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "علائم هشدار اورژانسی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = roseInk,
                    )
                    Text(
                        text = "پس از تزریق واکسن یا در خطر فوری با ۱۱۵ تماس بگیرید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        PastelHeartDivider()
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun QuickActionTile(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    border: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = if (border == Color.Transparent) null else BorderStroke(1.dp, border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                modifier = Modifier.size(46.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
        }
    }
}
