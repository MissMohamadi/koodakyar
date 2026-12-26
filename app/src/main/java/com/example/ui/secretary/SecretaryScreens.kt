package com.example.ui.secretary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.core.time.JalaliCalendar
import com.example.core.time.toEnglishDigits
import com.example.core.time.toPersianDigits
import com.example.data.ClinicConstants
import com.example.data.model.Appointment
import com.example.data.model.AppointmentStatus
import com.example.data.model.ChildProfile
import com.example.data.model.ClinicSettings
import com.example.data.model.UiState
import com.example.data.repository.SecurityCheckItem
import com.example.ui.common.PastelChildAvatar
import com.example.ui.common.PastelHeartDivider
import com.example.ui.common.PastelIllustration
import com.example.ui.common.PastelOutlinedPillButton
import com.example.ui.common.PastelStatusPill
import com.example.ui.common.PersianSearchField
import com.example.ui.common.normalizePersianForSearch
import com.example.ui.common.pastelCardTint
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelMintBorder
import com.example.ui.theme.PastelPeachAccent
import com.example.ui.theme.PastelPeachBorder
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import java.util.Locale

private val TIME_REGEX = Regex("^([01][0-9]|2[0-3]):([0-5][0-9])$")

private fun normalizeTimeHHmm(raw: String): String? {
    val eng = raw.toEnglishDigits().trim().replace(".", ":")
    val parts = eng.split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    val formatted = String.format(Locale.US, "%02d:%02d", h, m)
    return if (TIME_REGEX.matches(formatted)) formatted else null
}

private fun minutesOfDay(hhmm: String): Int {
    val parts = hhmm.split(":")
    return (parts[0].toIntOrNull() ?: 0) * 60 + (parts[1].toIntOrNull() ?: 0)
}

@Composable
fun SecretaryAppointmentsScreen(
    secretaryName: String,
    clinicSettings: ClinicSettings,
    childrenState: UiState<List<ChildProfile>>,
    appointmentsState: UiState<List<Appointment>>,
    selectedDate: JalaliCalendar.GregorianDate,
    lockedTimes: Set<String>,
    isSaving: Boolean,
    onSelectBookingDate: (JalaliCalendar.GregorianDate) -> Unit,
    onBookAppointment: (ChildProfile, JalaliCalendar.GregorianDate, String, String, Boolean, () -> Unit) -> Unit,
    onConfirmAppointment: (Appointment) -> Unit,
    onMoveAppointment: (Appointment, JalaliCalendar.GregorianDate, String, String, () -> Unit) -> Unit,
    onCancelAppointment: (Appointment) -> Unit,
    onSwitchRole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    var filterStatus by remember { mutableStateOf("active") } // active | today | pending | confirmed | cancelled | all
    var searchQuery by remember { mutableStateOf("") }
    var showNewBookingDialog by remember { mutableStateOf(false) }
    var moveTarget by remember { mutableStateOf<Appointment?>(null) }
    var cancelTarget by remember { mutableStateOf<Appointment?>(null) }

    val today = remember { JalaliCalendar.todayTehran() }
    val todayIso = remember(today) { today.formattedIso() }
    val todayLabel = remember(today) {
        val w = JalaliCalendar.WEEKDAY_NAMES_FULL.getOrElse(today.dayOfWeekSaturdayFirst()) { "" }
        "$w، ${today.toJalali().formattedReadable()}"
    }

    val childrenList = (childrenState as? UiState.Success)?.data ?: emptyList()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Secretary Pastel Header with circular receptionist avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = lavBg,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(64.dp),
                ) {
                    PastelIllustration(
                        resId = R.drawable.img_role_secretary_1798321550070,
                        contentDescription = "تصویر منشی مطب",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        secretaryName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        "$todayLabel · تهران ${JalaliCalendar.currentTehranTimeFormatted()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(onClick = onSwitchRole, modifier = Modifier.testTag("secretary_switch_role_button")) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "تغییر نقش", tint = lavInk)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(onClick = onSignOut, modifier = Modifier.testTag("secretary_sign_out_button")) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "خروج", tint = lavInk)
                    }
                }
            }

            // Soft peach privacy lock pill banner
            Surface(
                color = peachBg,
                shape = RoundedCornerShape(50),
                border = if (dark) null else BorderStroke(1.dp, PastelPeachBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = peachInk, modifier = Modifier.size(18.dp))
                    Text(
                        "مدیریت نوبت‌ها و برنامه مطب (بدون دسترسی به یادداشت‌های پزشکی)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = peachInk,
                    )
                }
            }

            when (appointmentsState) {
                UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(10.dp))
                            Text("در حال دریافت لیست نوبت‌ها...")
                        }
                    }
                }

                is UiState.Error -> {
                    Surface(
                        color = StatusErrorContainer,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = StatusError)
                            Text(appointmentsState.messageFa, color = StatusError, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                is UiState.Success -> {
                    val all = appointmentsState.data
                    val pendingCount = all.count { it.parsedStatus == AppointmentStatus.PENDING }
                    val confirmedCount = all.count { it.parsedStatus == AppointmentStatus.CONFIRMED }
                    val todayCount = all.count {
                        it.gregorianDate == todayIso && it.parsedStatus != AppointmentStatus.CANCELLED
                    }

                    // 3 Pastel KPI Cards matching mockup (Lavender / Peach / Mint)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KpiMiniCard("امروز", todayCount.toPersianDigits(), Icons.Filled.CalendarMonth, lavBg, lavInk, if (dark) Color.Transparent else PastelLavenderBorder, Modifier.weight(1f))
                        KpiMiniCard("در انتظار", pendingCount.toPersianDigits(), Icons.Filled.Schedule, peachBg, peachInk, if (dark) Color.Transparent else PastelPeachBorder, Modifier.weight(1f))
                        KpiMiniCard("تأیید‌شده", confirmedCount.toPersianDigits(), Icons.Filled.CheckCircle, mintBg, mintInk, if (dark) Color.Transparent else PastelMintBorder, Modifier.weight(1f))
                    }

                    val quickSearchSuggestions = remember(all) {
                        buildList {
                            addAll(all.map { it.childName }.filter { it.isNotBlank() }.distinct().take(4))
                            addAll(all.map { it.reason }.filter { it.isNotBlank() }.distinct().take(2))
                        }.distinct().take(6)
                    }

                    PersianSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "جستجو بر اساس نام کودک، والد یا علت...",
                        quickSuggestions = quickSearchSuggestions,
                        testTag = "secretary_search_input",
                    )

                    // Rounded Filter Pills (orange active pill matching mockup)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            "active" to "فعال",
                            "today" to "امروز",
                            "pending" to "در انتظار",
                            "confirmed" to "تأیید‌شده",
                            "cancelled" to "لغو‌شده",
                            "all" to "همه",
                        ).forEach { (key, label) ->
                            val selected = filterStatus == key
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) PastelPeachAccent else MaterialTheme.colorScheme.surface,
                                border = if (selected) null else BorderStroke(1.dp, if (dark) MaterialTheme.colorScheme.outline else PastelLavenderBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { filterStatus = key }
                                    .testTag("secretary_filter_$key"),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else lavInk,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }

                    val filtered = remember(all, filterStatus, searchQuery, todayIso) {
                        val q = normalizePersianForSearch(searchQuery)
                        all.filter { appt ->
                            val matchesFilter = when (filterStatus) {
                                "today" -> appt.gregorianDate == todayIso
                                "pending" -> appt.parsedStatus == AppointmentStatus.PENDING
                                "confirmed" -> appt.parsedStatus == AppointmentStatus.CONFIRMED
                                "cancelled" -> appt.parsedStatus == AppointmentStatus.CANCELLED
                                "active" -> appt.parsedStatus in listOf(
                                    AppointmentStatus.PENDING,
                                    AppointmentStatus.CONFIRMED,
                                    AppointmentStatus.IN_VISIT,
                                )
                                else -> true
                            }
                            val matchesSearch = q.isEmpty() ||
                                normalizePersianForSearch(appt.childName).contains(q) ||
                                normalizePersianForSearch(appt.parentName).contains(q) ||
                                normalizePersianForSearch(appt.reason).contains(q) ||
                                appt.jalaliDate.contains(q.toEnglishDigits())
                            matchesFilter && matchesSearch
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Filled.EventBusy,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(44.dp),
                                )
                                Text("نوبتی با این فیلتر پیدا نشد.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("با دکمه «ثبت نوبت» می‌توانید نوبت جدید ثبت کنید.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(filtered, key = { it.id }) { appt ->
                                val matchedSex = childrenList.find { it.id == appt.childId }?.sex ?: "M"
                                SecretaryAppointmentCard(
                                    appointment = appt,
                                    childSex = matchedSex,
                                    isSaving = isSaving,
                                    onConfirm = { onConfirmAppointment(appt) },
                                    onMove = {
                                        val parsed = JalaliCalendar.parseGregorianIso(appt.gregorianDate)
                                        if (parsed != null && parsed.toTehranEpochMillis(23, 59) > System.currentTimeMillis()) {
                                            onSelectBookingDate(parsed)
                                        } else {
                                            onSelectBookingDate(today)
                                        }
                                        moveTarget = appt
                                    },
                                    onCancel = { cancelTarget = appt },
                                )
                            }
                            item {
                                PastelHeartDivider()
                                Spacer(Modifier.height(80.dp))
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                onSelectBookingDate(today)
                showNewBookingDialog = true
            },
            shape = RoundedCornerShape(50),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("secretary_new_booking_fab"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "ثبت نوبت جدید")
                Text("ثبت نوبت", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showNewBookingDialog) {
        SecretaryBookingDialog(
            title = "ثبت نوبت جدید توسط منشی",
            children = childrenList,
            fixedChild = null,
            initialReason = ClinicConstants.APPOINTMENT_REASONS.first(),
            clinicSettings = clinicSettings,
            selectedDate = selectedDate,
            lockedTimes = lockedTimes,
            isSaving = isSaving,
            onSelectDate = onSelectBookingDate,
            onDismiss = { showNewBookingDialog = false },
            onSubmit = { child, date, time, reason, confirmNow ->
                onBookAppointment(child, date, time, reason, confirmNow) {
                    showNewBookingDialog = false
                }
            },
        )
    }

    moveTarget?.let { target ->
        val matchedChild = childrenList.firstOrNull { it.id == target.childId }
            ?: ChildProfile(
                id = target.childId,
                name = target.childName,
                parentUid = target.parentUid,
                parentName = target.parentName,
            )
        SecretaryBookingDialog(
            title = "جابه‌جایی نوبت ${target.childName}",
            children = listOf(matchedChild),
            fixedChild = matchedChild,
            initialReason = target.reason,
            clinicSettings = clinicSettings,
            selectedDate = selectedDate,
            lockedTimes = lockedTimes,
            isSaving = isSaving,
            onSelectDate = onSelectBookingDate,
            onDismiss = { moveTarget = null },
            onSubmit = { _, date, time, reason, _ ->
                onMoveAppointment(target, date, time, reason) {
                    moveTarget = null
                }
            },
        )
    }

    cancelTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("لغو نوبت ${target.childName}", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "آیا از لغو نوبت تاریخ ${target.jalaliDate.toPersianDigits()} ساعت ${target.timeHHmm.toPersianDigits()} اطمینان دارید؟ پس از لغو، این ساعت برای دیگر بیماران آزاد می‌شود.",
                )
            },
            confirmButton = {
                Button(
                    shape = RoundedCornerShape(50),
                    onClick = {
                        onCancelAppointment(target)
                        cancelTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    modifier = Modifier.testTag("secretary_confirm_cancel_button"),
                ) { Text("بله، لغو شود") }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) { Text("انصراف") }
            },
        )
    }
}

@Composable
private fun KpiMiniCard(
    label: String,
    value: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    border: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = bg,
        border = if (border == Color.Transparent) null else BorderStroke(1.dp, border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = accent.copy(alpha = 0.86f))
        }
    }
}

@Composable
private fun SecretaryAppointmentCard(
    appointment: Appointment,
    childSex: String,
    isSaving: Boolean,
    onConfirm: () -> Unit,
    onMove: () -> Unit,
    onCancel: () -> Unit,
) {
    val status = appointment.parsedStatus
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (badgeBg, badgeFg, badgeIcon) = when (status) {
        AppointmentStatus.CONFIRMED -> Triple(StatusSuccessContainer, StatusSuccess, Icons.Filled.CheckCircle)
        AppointmentStatus.PENDING -> Triple(StatusWarningContainer, StatusWarning, Icons.Filled.Schedule)
        AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW -> Triple(StatusErrorContainer, StatusError, Icons.Filled.Cancel)
        AppointmentStatus.COMPLETED -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Icons.Filled.CheckCircle)
        AppointmentStatus.IN_VISIT -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Icons.Filled.Schedule)
    }
    val dateLabel = remember(appointment.gregorianDate, appointment.jalaliDate) {
        val g = JalaliCalendar.parseGregorianIso(appointment.gregorianDate)
        if (g != null) {
            val w = JalaliCalendar.WEEKDAY_NAMES_FULL.getOrElse(g.dayOfWeekSaturdayFirst()) { "" }
            "$w ${g.toJalali().formatted()}"
        } else appointment.jalaliDate.toPersianDigits()
    }
    val isGirl = childSex.equals("girl", true) || childSex.equals("F", true)
    val canModify = status == AppointmentStatus.PENDING || status == AppointmentStatus.CONFIRMED

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("secretary_appointment_card_${appointment.id}"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PastelChildAvatar(
                    name = appointment.childName,
                    sex = if (isGirl) "F" else "M",
                    size = 52.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(appointment.childName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        PastelStatusPill(label = status.labelFa, bgColor = badgeBg, fgColor = badgeFg, icon = badgeIcon)
                    }
                    Text(
                        "${dateLabel} · ساعت ${appointment.timeHHmm.toPersianDigits()}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "علت مراجعه: ${appointment.reason} (${appointment.parentName})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (canModify) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                // Real secretary actions only (NO fake video-call button!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (status == AppointmentStatus.PENDING) {
                        Button(
                            onClick = onConfirm,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = mintBg, contentColor = mintInk),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("secretary_confirm_btn_${appointment.id}"),
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تأیید", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    PastelOutlinedPillButton(
                        text = "جابه‌جایی",
                        icon = Icons.Filled.EditCalendar,
                        enabled = !isSaving,
                        onClick = onMove,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("secretary_move_btn_${appointment.id}"),
                    )
                    PastelOutlinedPillButton(
                        text = "لغو",
                        icon = Icons.Filled.Cancel,
                        borderColor = StatusError.copy(alpha = 0.45f),
                        contentColor = StatusError,
                        enabled = !isSaving,
                        onClick = onCancel,
                        modifier = Modifier.testTag("secretary_cancel_btn_${appointment.id}"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SecretaryBookingDialog(
    title: String,
    children: List<ChildProfile>,
    fixedChild: ChildProfile?,
    initialReason: String,
    clinicSettings: ClinicSettings,
    selectedDate: JalaliCalendar.GregorianDate,
    lockedTimes: Set<String>,
    isSaving: Boolean,
    onSelectDate: (JalaliCalendar.GregorianDate) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (ChildProfile, JalaliCalendar.GregorianDate, String, String, Boolean) -> Unit,
) {
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    val isReschedule = fixedChild != null
    var selectedChild by remember(fixedChild, children) { mutableStateOf(fixedChild ?: children.firstOrNull()) }
    var selectedTime by remember(selectedDate) { mutableStateOf<String?>(null) }
    var reason by remember(initialReason) { mutableStateOf(initialReason) }
    var confirmImmediately by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val today = remember { JalaliCalendar.todayTehran() }
    val next14Days = remember(today) { (0..13).map { today.plusDays(it) } }
    val isHoliday = clinicSettings.holidaysJalali.contains(selectedDate.toJalali().formattedIso())
    val isWorkingDay = clinicSettings.workingDays.contains(selectedDate.dayOfWeekSaturdayFirst())
    val rawSlots = remember(clinicSettings) {
        JalaliCalendar.generateSlots(
            clinicSettings.startTimeHHmm,
            clinicSettings.endTimeHHmm,
            clinicSettings.slotLengthMinutes,
        )
    }
    val nowMs = System.currentTimeMillis()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = lavBg,
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "بستن", tint = lavInk)
                        }
                    }
                }

                if (!isReschedule) {
                    Text("انتخاب کودک", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (children.isEmpty()) {
                        Text("هنوز کودکی در سیستم ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = StatusError)
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            children.forEach { child ->
                                val chosen = selectedChild?.id == child.id
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (chosen) MaterialTheme.colorScheme.primary else lavBg,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedChild = child
                                            validationError = null
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        Text(
                                            "${child.name} (${child.parentName})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (chosen) MaterialTheme.colorScheme.onPrimary else lavInk,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text("انتخاب تاریخ (۱۴ روز آینده — ساعت تهران)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    next14Days.forEach { date ->
                        val jalali = date.toJalali()
                        val weekday = JalaliCalendar.WEEKDAY_NAMES_FULL.getOrElse(date.dayOfWeekSaturdayFirst()) { "" }
                        val holiday = clinicSettings.holidaysJalali.contains(jalali.formattedIso())
                        val open = clinicSettings.workingDays.contains(date.dayOfWeekSaturdayFirst()) && !holiday
                        val active = date == selectedDate
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                active -> mintBg
                                !open -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                else -> lavBg
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(18.dp))
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) mintInk else if (dark) MaterialTheme.colorScheme.outline else PastelLavenderBorder,
                                    shape = RoundedCornerShape(18.dp),
                                )
                                .clickable {
                                    onSelectDate(date)
                                    validationError = null
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(weekday, style = MaterialTheme.typography.labelSmall, color = if (active) mintInk else lavInk)
                                Text(
                                    "${jalali.day.toPersianDigits()} ${JalaliCalendar.PERSIAN_MONTHS.getOrElse(jalali.month - 1) { "" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) mintInk else MaterialTheme.colorScheme.onSurface,
                                )
                                if (!open) {
                                    Text(if (holiday) "تعطیل" else "بسته", style = MaterialTheme.typography.labelSmall, color = StatusError)
                                }
                            }
                        }
                    }
                }

                Text("انتخاب ساعت آزاد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (isHoliday || !isWorkingDay) {
                    Surface(color = StatusWarningContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (isHoliday) "این تاریخ به عنوان تعطیل مطب ثبت شده است." else "مطب در این روز هفته فعال نیست.",
                            color = StatusWarning,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                } else if (rawSlots.isEmpty()) {
                    Text("ساعت کاری معتبری برای مطب تنظیم نشده است.", color = StatusError, style = MaterialTheme.typography.bodySmall)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rawSlots.forEach { slot ->
                            val parts = slot.split(":")
                            val epoch = selectedDate.toTehranEpochMillis(parts[0].toInt(), parts[1].toInt())
                            val isPast = epoch <= nowMs
                            val isLocked = lockedTimes.contains(slot)
                            val available = !isPast && !isLocked
                            val isSelected = selectedTime == slot

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    !available -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    1.2.dp,
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        !available -> MaterialTheme.colorScheme.outlineVariant
                                        else -> if (dark) MaterialTheme.colorScheme.outline else PastelLavenderBorder
                                    },
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = available) {
                                        selectedTime = slot
                                        validationError = null
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Text(
                                        slot.toPersianDigits(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            !available -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                    if (isLocked || isPast) {
                                        Text(
                                            if (isLocked) "رزرو" else "گذشته",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isLocked) StatusError else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text("علت مراجعه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ClinicConstants.APPOINTMENT_REASONS.forEach { preset ->
                        FilterChip(
                            selected = reason == preset,
                            onClick = {
                                reason = preset
                                validationError = null
                            },
                            label = { Text(preset) },
                        )
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it.take(120)
                        validationError = null
                    },
                    label = { Text("شرح علت مراجعه") },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (!isReschedule) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { confirmImmediately = !confirmImmediately },
                    ) {
                        Checkbox(checked = confirmImmediately, onCheckedChange = { confirmImmediately = it })
                        Text("نوبت بلافاصله تأیید شود", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                validationError?.let {
                    Text(it, color = StatusError, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PastelOutlinedPillButton(
                        text = "انصراف",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            val child = selectedChild
                            val time = selectedTime
                            when {
                                child == null -> validationError = "لطفاً کودک را انتخاب کنید."
                                isHoliday || !isWorkingDay -> validationError = "این تاریخ تعطیل یا خارج از روز کاری مطب است."
                                time == null -> validationError = "لطفاً یکی از ساعت‌های آزاد را انتخاب کنید."
                                reason.trim().length < 2 -> validationError = "لطفاً علت مراجعه را وارد کنید."
                                else -> onSubmit(child, selectedDate, time, reason.trim(), confirmImmediately)
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = mintBg, contentColor = mintInk),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("secretary_booking_submit_button"),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = mintInk, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isReschedule) "ثبت جابه‌جایی" else "تأیید نوبت", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecretarySettingsScreen(
    settingsState: UiState<ClinicSettings>,
    isSaving: Boolean,
    privacyChecks: List<SecurityCheckItem>,
    isCheckingPrivacy: Boolean,
    onSaveSettings: (String, String, List<Int>, String, String, Int, List<String>) -> Unit,
    onRunPrivacyCheck: () -> Unit,
) {
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    val loaded = (settingsState as? UiState.Success)?.data
    var clinicName by remember { mutableStateOf(ClinicConstants.CLINIC_NAME) }
    var doctorName by remember { mutableStateOf(ClinicConstants.DOCTOR_NAME) }
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("17:00") }
    var slotLength by remember { mutableStateOf("20") }
    val workingDays = remember { mutableStateListOf(0, 1, 2, 3, 4) }
    val holidays = remember { mutableStateListOf<String>() }
    var newHolidayInput by remember { mutableStateOf("") }
    var holidayError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var initializedFromDb by remember { mutableStateOf(false) }

    LaunchedEffect(loaded) {
        if (loaded != null && !initializedFromDb) {
            clinicName = loaded.clinicName
            doctorName = loaded.doctorName
            startTime = loaded.startTimeHHmm
            endTime = loaded.endTimeHHmm
            slotLength = loaded.slotLengthMinutes.toString()
            workingDays.clear()
            workingDays.addAll(loaded.workingDays)
            holidays.clear()
            holidays.addAll(loaded.holidaysJalali)
            initializedFromDb = true
        }
    }

    val previewSlots = remember(startTime, endTime, slotLength) {
        val s = normalizeTimeHHmm(startTime)
        val e = normalizeTimeHHmm(endTime)
        val l = slotLength.toEnglishDigits().toIntOrNull()
        if (s != null && e != null && l != null && l in 10..120 && minutesOfDay(e) > minutesOfDay(s)) {
            JalaliCalendar.generateSlots(s, e, l).size
        } else 0
    }

    if (settingsState is UiState.Loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("تنظیمات برنامه مطب", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "روزهای کاری، ساعت پذیرش، مدت هر نوبت و روزهای تعطیل مطب را از این بخش مدیریت کنید (هفته از شنبه آغاز می‌شود).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (settingsState is UiState.Error) {
            Surface(color = StatusErrorContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text(settingsState.messageFa, color = StatusError, modifier = Modifier.padding(12.dp))
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = clinicName,
                    onValueChange = { clinicName = it.take(100); formError = null },
                    label = { Text("نام مطب") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it.take(80); formError = null },
                    label = { Text("نام پزشک") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("روزهای کاری هفته (شروع از شنبه)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    JalaliCalendar.WEEKDAY_NAMES_FULL.forEachIndexed { idx, dayName ->
                        val selected = workingDays.contains(idx)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) mintBg else lavBg,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) mintInk.copy(alpha = 0.5f) else if (dark) MaterialTheme.colorScheme.outline else PastelLavenderBorder,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    if (selected) workingDays.remove(idx) else workingDays.add(idx)
                                    formError = null
                                }
                                .testTag("secretary_weekday_chip_$idx"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(dayName, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) mintInk else lavInk)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it.take(5); formError = null },
                        label = { Text("شروع کار (HH:mm)") },
                        placeholder = { Text("09:00") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it.take(5); formError = null },
                        label = { Text("پایان کار (HH:mm)") },
                        placeholder = { Text("17:00") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier.weight(1f),
                    )
                }

                Text("مدت هر نوبت (دقیقه)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(15, 20, 30, 45, 60).forEach { len ->
                        val selected = slotLength.toEnglishDigits() == len.toString()
                        FilterChip(
                            selected = selected,
                            onClick = { slotLength = len.toString(); formError = null },
                            label = { Text("${len.toPersianDigits()} دقیقه") },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = slotLength,
                    onValueChange = { slotLength = it.filter { c -> c.isDigit() || c in '۰'..'۹' }.take(3); formError = null },
                    label = { Text("مقدار دلخواه (۱۰ تا ۱۲۰ دقیقه)") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                Surface(color = mintBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "تعداد نوبت‌های روزانه بر اساس تنظیمات فعلی: ${previewSlots.toPersianDigits()} نوبت",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = mintInk,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text("روزهای تعطیل مطب (تاریخ شمسی)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    OutlinedTextField(
                        value = newHolidayInput,
                        onValueChange = { newHolidayInput = it.take(10); holidayError = null },
                        label = { Text("مثلاً 1405/12/29") },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        isError = holidayError != null,
                        supportingText = holidayError?.let { msg -> { Text(msg) } },
                        modifier = Modifier.weight(1f).testTag("secretary_holiday_input"),
                    )
                    Button(
                        shape = RoundedCornerShape(50),
                        onClick = {
                            val parsed = JalaliCalendar.parseJalali(newHolidayInput)
                            if (parsed == null) {
                                holidayError = "تاریخ شمسی معتبر نیست (فرمت ۱۴۰۵/۰۱/۰۱)."
                            } else {
                                val iso = parsed.formattedIso()
                                if (holidays.contains(iso)) {
                                    holidayError = "این تاریخ قبلاً اضافه شده است."
                                } else if (holidays.size >= 100) {
                                    holidayError = "حداکثر ۱۰۰ روز تعطیل قابل ثبت است."
                                } else {
                                    holidays.add(iso)
                                    holidays.sort()
                                    newHolidayInput = ""
                                }
                            }
                        },
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .heightIn(min = 52.dp)
                            .testTag("secretary_add_holiday_button"),
                    ) { Text("افزودن") }
                }

                if (holidays.isEmpty()) {
                    Text("هنوز روز تعطیل خاصی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        holidays.forEach { hol ->
                            InputChip(
                                selected = false,
                                onClick = { holidays.remove(hol) },
                                label = { Text(hol.toPersianDigits()) },
                                trailingIcon = {
                                    Icon(Icons.Filled.Close, contentDescription = "حذف تعطیلی $hol", modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }

                formError?.let {
                    Text(it, color = StatusError, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    shape = RoundedCornerShape(50),
                    onClick = {
                        val normStart = normalizeTimeHHmm(startTime)
                        val normEnd = normalizeTimeHHmm(endTime)
                        val len = slotLength.toEnglishDigits().toIntOrNull()
                        when {
                            clinicName.trim().isBlank() -> formError = "نام مطب نمی‌تواند خالی باشد."
                            doctorName.trim().isBlank() -> formError = "نام پزشک نمی‌تواند خالی باشد."
                            workingDays.isEmpty() -> formError = "حداقل یک روز کاری باید انتخاب شود."
                            normStart == null || normEnd == null -> formError = "فرمت ساعت باید به شکل HH:mm باشد (مثلاً 09:00)."
                            minutesOfDay(normEnd) <= minutesOfDay(normStart) -> formError = "ساعت پایان کار باید بعد از ساعت شروع باشد."
                            len == null || len !in 10..120 -> formError = "مدت هر نوبت باید بین ۱۰ تا ۱۲۰ دقیقه باشد."
                            else -> {
                                startTime = normStart
                                endTime = normEnd
                                onSaveSettings(
                                    clinicName.trim(),
                                    doctorName.trim(),
                                    workingDays.toList(),
                                    normStart,
                                    normEnd,
                                    len,
                                    holidays.toList(),
                                )
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("secretary_save_settings_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("ذخیره تنظیمات مطب", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live database-enforced privacy check card (Peach/Lavender pastel)
        Surface(
            color = peachBg,
            shape = RoundedCornerShape(26.dp),
            border = if (dark) null else BorderStroke(1.dp, PastelPeachBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = peachInk)
                    Text("بررسی زنده حریم خصوصی پزشکی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = peachInk)
                }
                Text(
                    "قوانین پایگاه‌داده اجازه دسترسی منشی به یادداشت خصوصی پزشک، نسخه‌ها و ثبت‌های رشد را نمی‌دهد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                PastelOutlinedPillButton(
                    text = if (isCheckingPrivacy) "در حال بررسی..." else "اجرای آزمون محدودیت دسترسی",
                    enabled = !isCheckingPrivacy,
                    onClick = onRunPrivacyCheck,
                    modifier = Modifier.fillMaxWidth().testTag("secretary_privacy_check_button"),
                )
                privacyChecks.forEach { item ->
                    Surface(
                        color = if (item.passed) StatusSuccessContainer else StatusErrorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                if (item.passed) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = if (item.passed) StatusSuccess else StatusError,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(Modifier.weight(1f)) {
                                Text(item.titleFa, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Text(item.detailFa, style = MaterialTheme.typography.labelSmall, color = if (item.passed) StatusSuccess else StatusError)
                            }
                        }
                    }
                }
            }
        }

        PastelHeartDivider()
        Text(
            "یادآوری: تمام زمان‌ها بر اساس منطقه زمانی Asia/Tehran و تقویم شمسی محاسبه می‌شوند.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
