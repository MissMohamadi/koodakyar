package com.example.ui.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.time.JalaliCalendar
import com.example.core.time.toEnglishDigits
import com.example.core.time.toPersianDigits
import com.example.data.model.ChildProfile
import com.example.data.model.ChildSex
import com.example.data.model.GrowthRecord
import com.example.data.model.UiState
import com.example.ui.common.PastelChildAvatar
import com.example.ui.common.PastelHeartDivider
import com.example.ui.common.PastelIllustration
import com.example.ui.common.PastelRoundBackButton
import com.example.ui.common.PastelStatusPill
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

@Composable
fun ParentGrowthScreen(
    selectedChild: ChildProfile?,
    growthState: UiState<List<GrowthRecord>>,
    isSaving: Boolean,
    onAddRecord: (ChildProfile, JalaliCalendar.JalaliDate, Double?, Double?, Double?, String, () -> Unit) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")

    var metric by remember { mutableStateOf("weight") } // weight | height | head
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Mockup-aligned header: chart badge (right) | centered title | back button (left)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = lavBg,
                    border = BorderStroke(1.dp, PastelLavenderBorder),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ShowChart, contentDescription = null, tint = lavInk, modifier = Modifier.size(26.dp))
                    }
                }
                Text(
                    "پایش و نمودار رشد",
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

            if (selectedChild == null) {
                Text("لطفاً ابتدا یک فرزند را انتخاب یا ثبت کنید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                return@Column
            }

            // Centered lavender child pill + baby avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val isGirl = selectedChild.sex.equals("girl", true) || selectedChild.sex.equals("F", true)
                PastelChildAvatar(
                    name = selectedChild.name,
                    sex = if (isGirl) "F" else "M",
                    size = 48.dp,
                )
                Spacer(Modifier.width(10.dp))
                Surface(
                    color = lavBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, PastelLavenderBorder),
                ) {
                    Text(
                        text = "${selectedChild.name} · ${JalaliCalendar.formatAgePersian(selectedChild.birthGregorian)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = lavInk,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }
            }

            Surface(
                color = peachBg,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PastelPeachBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, null, tint = peachInk, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "منحنی‌های مرجع WHO صرفاً آموزشی هستند؛ ارزیابی نهایی رشد بر عهده پزشک است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = peachInk,
                    )
                }
            }

            // Rounded pastel metric pill switcher (soft rose pink active pill matching mockup)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("weight" to "وزن", "height" to "قد", "head" to "دور سر").forEach { (key, label) ->
                    val selected = metric == key
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) BerryPrimaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) BerryPrimary.copy(alpha = 0.45f) else PastelLavenderBorder,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable { metric = key },
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) BerryOnPrimaryContainer else lavInk,
                            )
                        }
                    }
                }
            }

            when (growthState) {
                UiState.Loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                is UiState.Error -> Text(growthState.messageFa, color = StatusError)
                is UiState.Success -> {
                    val childRecords = growthState.data.filter { it.childId == selectedChild.id }.sortedBy { it.ageMonths }
                    val isBoy = ChildSex.fromKey(selectedChild.sex) == ChildSex.BOY

                    val (chartTitle, unitLabel, pts, ref, lineColor, bandColor) = when (metric) {
                        "height" -> Sextuple(
                            "نمودار قد بر حسب سن",
                            "سانتی‌متر",
                            childRecords.mapNotNull { r -> r.heightCm?.let { GrowthPlotPoint(r.ageMonths.toFloat(), it.toFloat()) } },
                            if (isBoy) WhoSampleCurves.heightBoys else WhoSampleCurves.heightGirls,
                            MaterialTheme.colorScheme.tertiary,
                            MaterialTheme.colorScheme.tertiaryContainer,
                        )
                        "head" -> Sextuple(
                            "نمودار دور سر بر حسب سن",
                            "سانتی‌متر",
                            childRecords.mapNotNull { r -> r.headCm?.let { GrowthPlotPoint(r.ageMonths.toFloat(), it.toFloat()) } },
                            if (isBoy) WhoSampleCurves.headBoys else WhoSampleCurves.headGirls,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.secondaryContainer,
                        )
                        else -> Sextuple(
                            "نمودار وزن بر حسب سن",
                            "کیلوگرم",
                            childRecords.mapNotNull { r -> r.weightKg?.let { GrowthPlotPoint(r.ageMonths.toFloat(), it.toFloat()) } },
                            if (isBoy) WhoSampleCurves.weightBoys else WhoSampleCurves.weightGirls,
                            MaterialTheme.colorScheme.primary,
                            mintBg,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        GrowthChartCanvas(
                            title = chartTitle,
                            unitLabel = unitLabel,
                            points = pts,
                            reference = ref,
                            lineColor = lineColor,
                            bandColor = bandColor,
                            modifier = Modifier.padding(18.dp),
                        )
                    }

                    Text(
                        "سوابق اندازه‌گیری",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    if (childRecords.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "هنوز اندازه‌گیری ثبت نشده است. با دکمه + اولین رکورد را اضافه کنید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    } else {
                        childRecords.asReversed().forEachIndexed { idx, rec ->
                            val rowBg = if (idx % 2 == 0) mintBg else lavBg
                            val rowBorder = if (idx % 2 == 0) PastelMintBorder else PastelLavenderBorder
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = rowBg,
                                border = BorderStroke(1.dp, rowBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${rec.recordedJalali.toPersianDigits()} (${rec.ageMonths.toPersianDigits(1)} ماهگی)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        val summary = buildList {
                                            rec.weightKg?.let { add("وزن: ${it.toPersianDigits(1)} ک‌گ") }
                                            rec.heightCm?.let { add("قد: ${it.toPersianDigits(1)} س‌م") }
                                            rec.headCm?.let { add("دور سر: ${it.toPersianDigits(1)} س‌م") }
                                        }.joinToString(" · ")
                                        Text(
                                            summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteRecord(rec.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف رکورد رشد", tint = StatusError)
                                    }
                                }
                            }
                        }
                    }
                    PastelHeartDivider()
                    Spacer(Modifier.height(80.dp))
                }
            }
        }

        if (selectedChild != null) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
                    .testTag("add_growth_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "ثبت اندازه جدید")
            }
        }
    }

    if (showAddDialog && selectedChild != null) {
        AddGrowthDialog(
            isSaving = isSaving,
            onDismiss = { showAddDialog = false },
            onSave = { date, w, h, head, note ->
                onAddRecord(selectedChild, date, w, h, head, note) { showAddDialog = false }
            },
        )
    }
}

private data class Sextuple<A, B, C, D, E, F>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F)

@Composable
private fun AddGrowthDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (JalaliCalendar.JalaliDate, Double?, Double?, Double?, String) -> Unit,
) {
    var dateText by remember { mutableStateOf(JalaliCalendar.todayTehran().toJalali().formattedIso()) }
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var headText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = { Text("ثبت اندازه‌گیری رشد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(dateText, { dateText = it; errorMsg = null }, label = { Text("تاریخ شمسی *") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(weightText, { weightText = it; errorMsg = null }, label = { Text("وزن (کیلوگرم)") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("growth_weight_input"))
                OutlinedTextField(heightText, { heightText = it; errorMsg = null }, label = { Text("قد (سانتی‌متر)") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("growth_height_input"))
                OutlinedTextField(headText, { headText = it; errorMsg = null }, label = { Text("دور سر (سانتی‌متر)") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(note, { note = it }, label = { Text("یادداشت (اختیاری)") }, singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth())
                if (errorMsg != null) {
                    Text(errorMsg!!, color = StatusError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                shape = RoundedCornerShape(50),
                onClick = {
                    val date = JalaliCalendar.parseJalali(dateText)
                    val w = weightText.toEnglishDigits().trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    val h = heightText.toEnglishDigits().trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    val hd = headText.toEnglishDigits().trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    when {
                        date == null -> errorMsg = "فرمت تاریخ شمسی صحیح نیست."
                        weightText.isNotBlank() && (w == null || w < 0.5 || w > 150) -> errorMsg = "وزن باید بین ۰.۵ تا ۱۵۰ کیلوگرم باشد."
                        heightText.isNotBlank() && (h == null || h < 30 || h > 220) -> errorMsg = "قد باید بین ۳۰ تا ۲۲۰ سانتی‌متر باشد."
                        headText.isNotBlank() && (hd == null || hd < 20 || hd > 70) -> errorMsg = "دور سر باید بین ۲۰ تا ۷۰ سانتی‌متر باشد."
                        w == null && h == null && hd == null -> errorMsg = "حداقل یکی از مقادیر وزن، قد یا دور سر را وارد کنید."
                        else -> onSave(date, w, h, hd, note)
                    }
                },
                modifier = Modifier.testTag("save_growth_button"),
            ) { Text(if (isSaving) "در حال ذخیره..." else "ثبت") }
        },
        dismissButton = { OutlinedButton(shape = RoundedCornerShape(50), onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
fun ParentVaccinesScreen(
    selectedChild: ChildProfile?,
    vaccineItems: List<ChildVaccineItem>,
    onToggleVaccine: (String, ChildVaccineItem, Boolean) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")
    val (lavBg, lavInk) = pastelCardTint("lavender")
    val (roseBg, roseInk) = pastelCardTint("rose")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Watercolor Vaccination Header Banner matching mockup
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = mintBg,
                    modifier = Modifier.size(86.dp),
                ) {
                    PastelIllustration(
                        resId = R.drawable.img_hero_pediatric_care_1798321550466,
                        contentDescription = "واکسیناسیون کودک",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = lavBg,
                        border = BorderStroke(1.dp, PastelLavenderBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.Vaccines, contentDescription = null, tint = lavInk, modifier = Modifier.size(18.dp))
                            Text(
                                "واکسیناسیون",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = lavInk,
                            )
                        }
                    }
                    if (selectedChild != null) {
                        Text(
                            "${selectedChild.name} · ${JalaliCalendar.formatAgePersian(selectedChild.birthGregorian)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (onBack != null) {
                    PastelRoundBackButton(onClick = onBack)
                }
            }
        }

        if (selectedChild == null) {
            Text("لطفاً ابتدا یک فرزند را انتخاب کنید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            return
        }

        // Soft pink welcome & disclaimer card matching mockup
        Surface(
            color = BerryPrimaryContainer.copy(alpha = 0.85f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, PastelRoseBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Favorite, null, tint = BerryPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "سلام، واکسن‌ها و برنامه واکسیناسیون کودکتان را در این بخش مشاهده کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = BerryOnPrimaryContainer,
                    )
                    Text(
                        "ثبت والد غیررسمی است و تأیید نهایی بر عهده پزشک مطب می‌باشد.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vaccineItems, key = { it.template.id }) { item ->
                val (cardBg, borderColor, iconBg, tint, icon) = when (item.status) {
                    VaccineStatus.DONE -> Quintet(mintBg, PastelMintBorder, StatusSuccessContainer, StatusSuccess, Icons.Filled.CheckCircle)
                    VaccineStatus.OVERDUE -> Quintet(roseBg, PastelRoseBorder, StatusErrorContainer, roseInk, Icons.Filled.WarningAmber)
                    VaccineStatus.UPCOMING -> Quintet(peachBg, PastelPeachBorder, MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), peachInk, Icons.Filled.Schedule)
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(iconBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${item.template.name} — ${item.template.doseLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = when (item.status) {
                                    VaccineStatus.DONE -> "انجام‌شده در ${item.event?.completedJalali?.toPersianDigits() ?: "ثبت‌شده"}"
                                    else -> item.template.description
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { onToggleVaccine(selectedChild.id, item, item.status != VaccineStatus.DONE) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (item.status == VaccineStatus.DONE) MaterialTheme.colorScheme.surface else mintInk,
                                contentColor = if (item.status == VaccineStatus.DONE) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp).testTag("toggle_vaccine_${item.template.id}"),
                        ) {
                            Text(
                                text = if (item.status == VaccineStatus.DONE) "لغو ثبت" else "ثبت انجام",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
            item {
                PastelHeartDivider()
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

private data class Quintet<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
