package com.example.ui.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.time.JalaliCalendar
import com.example.core.time.toPersianDigits
import com.example.data.ClinicConstants
import com.example.data.model.Appointment
import com.example.data.model.AppointmentStatus
import com.example.data.model.ChildProfile
import com.example.data.model.ClinicSettings
import com.example.data.model.UiState
import com.example.ui.common.PastelBackdrop
import com.example.ui.common.PastelHeartDivider
import com.example.ui.common.PastelOutlinedPillButton
import com.example.ui.common.PastelRoundBackButton
import com.example.ui.common.PastelSparkleDashes
import com.example.ui.common.PastelStatusPill
import com.example.ui.common.pastelCardTint
import com.example.ui.theme.BerryPrimary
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
fun ParentAppointmentsScreen(
    children: List<ChildProfile>,
    selectedChild: ChildProfile?,
    settings: ClinicSettings,
    appointmentsState: UiState<List<Appointment>>,
    selectedBookingDateIso: String,
    lockedTimes: Set<String>,
    isSaving: Boolean,
    onSelectBookingDate: (String) -> Unit,
    onBookAppointment: (ChildProfile, JalaliCalendar.GregorianDate, String, String, () -> Unit) -> Unit,
    onRescheduleAppointment: (Appointment, JalaliCalendar.GregorianDate, String, String, () -> Unit) -> Unit,
    onCancelAppointment: (Appointment) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val dark = false
    var showBookDialog by remember { mutableStateOf(false) }
    var reschedulingTarget by remember { mutableStateOf<Appointment?>(null) }
    var cancelTarget by remember { mutableStateOf<Appointment?>(null) }

    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Centered pastel header matching mockup
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = lavBg,
                    border = BorderStroke(1.dp, PastelLavenderBorder),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = lavInk, modifier = Modifier.size(26.dp))
                    }
                }
                Text(
                    text = "نوبت‌های مطب",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                if (onBack != null) {
                    PastelRoundBackButton(onClick = onBack)
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }
            Text(
                text = "تمام ساعت‌ها به وقت تهران هستند. امکان رزرو تاریخ گذشته یا ساعت پرشده وجود ندارد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            )

            when (appointmentsState) {
                UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                is UiState.Error -> Surface(shape = RoundedCornerShape(22.dp), color = StatusErrorContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(appointmentsState.messageFa, color = StatusError, modifier = Modifier.padding(16.dp))
                }
                is UiState.Success -> {
                    if (appointmentsState.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("هنوز نوبتی ثبت نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(appointmentsState.data.asReversed(), key = { it.id }) { appt ->
                                val active = appt.parsedStatus in listOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED) &&
                                    appt.slotEpochMillis > System.currentTimeMillis()
                                val (cardBg, cardBorder, badgeBg, badgeFg, badgeIcon, tileIcon) = when (appt.parsedStatus) {
                                    AppointmentStatus.CONFIRMED -> Sextet(mintBg, PastelMintBorder, StatusSuccessContainer, StatusSuccess, Icons.Filled.CheckCircle, Icons.Filled.EventAvailable)
                                    AppointmentStatus.IN_VISIT -> Sextet(mintBg, PastelMintBorder, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Icons.Filled.Schedule, Icons.Filled.EventAvailable)
                                    AppointmentStatus.COMPLETED -> Sextet(peachBg, PastelPeachBorder, StatusWarningContainer, StatusWarning, Icons.Filled.CheckCircle, Icons.Filled.EventAvailable)
                                    AppointmentStatus.CANCELLED, AppointmentStatus.NO_SHOW -> Sextet(lavBg, PastelLavenderBorder, StatusErrorContainer, StatusError, Icons.Filled.Cancel, Icons.Filled.EventBusy)
                                    AppointmentStatus.PENDING -> Sextet(peachBg, PastelPeachBorder, StatusWarningContainer, StatusWarning, Icons.Filled.Schedule, Icons.Filled.CalendarMonth)
                                }
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = cardBg,
                                    border = if (dark) null else BorderStroke(1.2.dp, cardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                                modifier = Modifier.size(54.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(tileIcon, contentDescription = null, tint = badgeFg, modifier = Modifier.size(28.dp))
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = appt.childName,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    PastelStatusPill(
                                                        label = appt.parsedStatus.labelFa,
                                                        bgColor = badgeBg,
                                                        fgColor = badgeFg,
                                                        icon = badgeIcon,
                                                    )
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = "علت مراجعه: ${appt.reason}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = "${appt.jalaliDate.toPersianDigits()} · ${appt.timeHHmm.toPersianDigits()} (تهران)",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                )
                                            }
                                        }
                                        if (active) {
                                            Spacer(Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                PastelOutlinedPillButton(
                                                    text = "تغییر زمان",
                                                    icon = Icons.Filled.Schedule,
                                                    borderColor = if (dark) MaterialTheme.colorScheme.primary else PastelRoseBorder,
                                                    contentColor = MaterialTheme.colorScheme.primary,
                                                    onClick = { reschedulingTarget = appt; showBookDialog = true },
                                                    modifier = Modifier.weight(1f),
                                                )
                                                PastelOutlinedPillButton(
                                                    text = "لغو نوبت",
                                                    icon = Icons.Filled.Cancel,
                                                    borderColor = StatusError.copy(alpha = 0.45f),
                                                    contentColor = StatusError,
                                                    onClick = { cancelTarget = appt },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                PastelHeartDivider()
                                Spacer(Modifier.height(78.dp))
                            }
                        }
                    }
                }
            }
        }

        if (children.isNotEmpty()) {
            FloatingActionButton(
                onClick = { reschedulingTarget = null; showBookDialog = true },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
                    .testTag("book_appointment_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "رزرو نوبت جدید")
            }
        }
    }

    if (showBookDialog) {
        BookSlotDialog(
            children = children,
            initialChild = reschedulingTarget?.let { t -> children.find { it.id == t.childId } } ?: selectedChild ?: children.firstOrNull(),
            rescheduling = reschedulingTarget,
            settings = settings,
            selectedDateIso = selectedBookingDateIso,
            lockedTimes = lockedTimes,
            isSaving = isSaving,
            onSelectDate = onSelectBookingDate,
            onDismiss = { showBookDialog = false; reschedulingTarget = null },
            onConfirm = { child, date, timeHHmm, reason ->
                val target = reschedulingTarget
                if (target != null) {
                    onRescheduleAppointment(target, date, timeHHmm, reason) {
                        showBookDialog = false
                        reschedulingTarget = null
                    }
                } else if (child != null) {
                    onBookAppointment(child, date, timeHHmm, reason) {
                        showBookDialog = false
                    }
                }
            },
        )
    }

    cancelTarget?.let { appt ->
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            title = { Text("لغو نوبت", fontWeight = FontWeight.Bold) },
            text = { Text("آیا مطمئن هستید که می‌خواهید نوبت ${appt.jalaliDate.toPersianDigits()} ساعت ${appt.timeHHmm.toPersianDigits()} را لغو کنید؟") },
            confirmButton = {
                Button(
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = Color.White),
                    onClick = { onCancelAppointment(appt); cancelTarget = null },
                ) { Text("بله، لغو شود") }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) { Text("بازگشت") }
            },
        )
    }
}

private data class Sextet<A, B, C, D, E, F>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookSlotDialog(
    children: List<ChildProfile>,
    initialChild: ChildProfile?,
    rescheduling: Appointment?,
    settings: ClinicSettings,
    selectedDateIso: String,
    lockedTimes: Set<String>,
    isSaving: Boolean,
    onSelectDate: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (ChildProfile?, JalaliCalendar.GregorianDate, String, String) -> Unit,
) {
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    var chosenChild by remember { mutableStateOf(initialChild) }
    var chosenTime by remember(selectedDateIso) { mutableStateOf<String?>(null) }
    var reason by remember { mutableStateOf(rescheduling?.reason ?: ClinicConstants.APPOINTMENT_REASONS.first()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val today = remember { JalaliCalendar.todayTehran() }
    val nextDays = remember(today, settings) {
        (0..20).map { today.plusDays(it) }.filter { d ->
            val dow = d.dayOfWeekSaturdayFirst()
            val jal = d.toJalali().formattedIso()
            dow in settings.workingDays && jal !in settings.holidaysJalali
        }
    }

    val selectedGreg = JalaliCalendar.parseGregorianIso(selectedDateIso)
        ?: nextDays.firstOrNull()
        ?: today.plusDays(1)

    val allSlots = remember(settings) {
        JalaliCalendar.generateSlots(settings.startTimeHHmm, settings.endTimeHHmm, settings.slotLengthMinutes)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.2.dp, PastelLavenderBorder),
            shadowElevation = 6.dp,
        ) {
            PastelBackdrop(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Header with X button, centered title, and sparkle dashes matching mockup
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PastelSparkleDashes(isLeftSide = false)
                        Text(
                            text = if (rescheduling != null) "تغییر زمان نوبت" else "رزرو نوبت جدید",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = CircleShape,
                            color = lavBg,
                            border = BorderStroke(1.dp, PastelLavenderBorder),
                            modifier = Modifier.size(48.dp),
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, contentDescription = "بستن", tint = lavInk)
                            }
                        }
                    }

                    if (rescheduling == null) {
                        Text("انتخاب فرزند:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            children.forEach { c ->
                                val selected = chosenChild?.id == c.id
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) MaterialTheme.colorScheme.primary else lavBg,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { chosenChild = c },
                                ) {
                                    Text(
                                        text = c.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else lavInk,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        "انتخاب روز (تقویم جلالی — شروع از شنبه):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        nextDays.forEach { d ->
                            val iso = d.formattedIso()
                            val jal = d.toJalali()
                            val selected = iso == selectedGreg.formattedIso()
                            val dowLabel = JalaliCalendar.WEEKDAY_NAMES_SHORT.getOrElse(d.dayOfWeekSaturdayFirst()) { "" }
                            Box(contentAlignment = Alignment.BottomCenter) {
                                Surface(
                                    color = if (selected) mintBg else lavBg,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) mintInk else PastelLavenderBorder,
                                    ),
                                    modifier = Modifier
                                        .padding(bottom = 8.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onSelectDate(iso); errorMsg = null },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            dowLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) mintInk else lavInk,
                                        )
                                        Text(
                                            "${jal.day.toPersianDigits()}/${jal.month.toPersianDigits()}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) mintInk else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(mintInk),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        "انتخاب ساعت آزاد (وقت تهران):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    val nowMs = System.currentTimeMillis()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        allSlots.chunked(3).forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowSlots.forEach { hhmm ->
                                    val hh = hhmm.substring(0, 2).toInt()
                                    val mm = hhmm.substring(3, 5).toInt()
                                    val epoch = selectedGreg.toTehranEpochMillis(hh, mm)
                                    val isPast = epoch <= nowMs
                                    val isBusy = hhmm in lockedTimes && !(rescheduling?.gregorianDate == selectedGreg.formattedIso() && rescheduling.timeHHmm == hhmm)
                                    val enabled = !isPast && !isBusy
                                    val selected = chosenTime == hhmm
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = when {
                                            selected -> BerryPrimary
                                            !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        border = BorderStroke(
                                            width = 1.2.dp,
                                            color = when {
                                                selected -> BerryPrimary
                                                !enabled -> MaterialTheme.colorScheme.outlineVariant
                                                else -> PastelLavenderBorder
                                            },
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .clickable(enabled = enabled) { chosenTime = hhmm; errorMsg = null },
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = if (isBusy) "${hhmm.toPersianDigits()} پر" else hhmm.toPersianDigits(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    selected -> Color.White
                                                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                },
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowSlots.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it; errorMsg = null },
                        label = { Text("علت مراجعه *") },
                        trailingIcon = {
                            Icon(Icons.Filled.Vaccines, contentDescription = null, tint = lavInk, modifier = Modifier.size(18.dp))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().testTag("appointment_reason_input"),
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClinicConstants.APPOINTMENT_REASONS.take(4).forEach { preset ->
                            val activePreset = reason == preset
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (activePreset) BerryPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (activePreset) BerryPrimary else PastelLavenderBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { reason = preset },
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (activePreset) FontWeight.Bold else FontWeight.Medium,
                                    color = if (activePreset) Color.White else lavInk,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    if (errorMsg != null) {
                        Text(errorMsg!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            enabled = !isSaving,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = mintBg,
                                contentColor = mintInk,
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            onClick = {
                                when {
                                    rescheduling == null && chosenChild == null -> errorMsg = "لطفاً فرزند را انتخاب کنید."
                                    chosenTime == null -> errorMsg = "لطفاً یک ساعت آزاد انتخاب کنید."
                                    reason.trim().isEmpty() -> errorMsg = "لطفاً علت مراجعه را وارد کنید."
                                    else -> onConfirm(chosenChild, selectedGreg, chosenTime!!, reason.trim())
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("confirm_book_appointment_button"),
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = mintInk, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تأیید نوبت", fontWeight = FontWeight.Bold)
                            }
                        }
                        PastelOutlinedPillButton(
                            text = "انصراف",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    PastelHeartDivider()
                }
            }
        }
    }
}
