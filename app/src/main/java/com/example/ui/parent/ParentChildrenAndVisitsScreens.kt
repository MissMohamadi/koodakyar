package com.example.ui.parent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.time.JalaliCalendar
import com.example.core.time.toPersianDigits
import com.example.data.ClinicConstants
import com.example.data.model.ChildProfile
import com.example.data.model.ChildSex
import com.example.data.model.UiState
import com.example.data.model.VisitSummary
import com.example.ui.common.PastelChildAvatar
import com.example.ui.common.PastelHeartDivider
import com.example.ui.common.PastelRoundBackButton
import com.example.ui.common.pastelCardTint
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelMintBorder
import com.example.ui.theme.PastelPeachBorder
import com.example.ui.theme.PastelRoseBorder
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer

@Composable
fun ParentMoreScreen(
    onOpenChildren: () -> Unit,
    onOpenVisits: () -> Unit,
    onOpenEmergency: () -> Unit,
    onSwitchRole: () -> Unit,
    onSignOut: () -> Unit,
) {
    val dark = false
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
            "امکانات و پرونده‌ها",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        MoreMenuRow(Icons.Filled.ChildCare, "مدیریت فرزندان", "افزودن، ویرایش، گروه خونی و حساسیت‌ها", mintInk, mintBg, if (dark) Color.Transparent else PastelMintBorder, onOpenChildren)
        MoreMenuRow(Icons.Filled.HistoryEdu, "سوابق ویزیت و دستورات پزشک", "دستورات مراقبتی و داروهای ثبت‌شده توسط پزشک", lavInk, lavBg, if (dark) Color.Transparent else PastelLavenderBorder, onOpenVisits)
        MoreMenuRow(Icons.Filled.WarningAmber, "علائم هشدار اورژانسی", "مواردی که نیاز به مراجعه فوری دارند", roseInk, roseBg, if (dark) Color.Transparent else PastelRoseBorder, onOpenEmergency)
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
        MoreMenuRow(Icons.Filled.SwapHoriz, "تغییر نقش کاربری", "ورود به پنل پزشک یا منشی", peachInk, peachBg, if (dark) Color.Transparent else PastelPeachBorder, onSwitchRole)
        MoreMenuRow(Icons.AutoMirrored.Filled.Logout, "خروج از حساب کاربری", "خروج امن از حساب گوگل", roseInk, roseBg, if (dark) Color.Transparent else PastelRoseBorder, onSignOut)
        PastelHeartDivider()
    }
}

@Composable
private fun MoreMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
        border = if (border == Color.Transparent) null else BorderStroke(1.dp, border),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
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
fun ParentChildrenScreen(
    childrenState: UiState<List<ChildProfile>>,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSaveChild: (String?, String, String, JalaliCalendar.JalaliDate, String, String, String, () -> Unit) -> Unit,
    onDeleteChild: (String) -> Unit,
) {
    BackHandler(onBack = onBack)
    val dark = false
    val (mintBg, _) = pastelCardTint("mint")
    val (roseBg, _) = pastelCardTint("rose")
    var editingChild by remember { mutableStateOf<ChildProfile?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var childToDelete by remember { mutableStateOf<ChildProfile?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PastelRoundBackButton(onClick = onBack)
                Text(
                    "مدیریت فرزندان",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(Modifier.height(14.dp))

            when (childrenState) {
                UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is UiState.Error -> Text(childrenState.messageFa, color = StatusError)
                is UiState.Success -> {
                    if (childrenState.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.ChildCare, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("هنوز فرزندی ثبت نکرده‌اید", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(childrenState.data, key = { it.id }) { child ->
                                val isGirl = child.sex.equals("girl", ignoreCase = true) || child.sex.equals("F", ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = if (isGirl) roseBg else mintBg,
                                    border = if (dark) null else BorderStroke(1.dp, if (isGirl) PastelRoseBorder else PastelMintBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            PastelChildAvatar(
                                                name = child.name,
                                                sex = if (isGirl) "F" else "M",
                                                size = 52.dp,
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(child.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "${ChildSex.fromKey(child.sex).labelFa} · ${JalaliCalendar.formatAgePersian(child.birthGregorian)} · تولد ${child.birthJalali.toPersianDigits()}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            IconButton(onClick = { editingChild = child; showFormDialog = true }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "ویرایش کودک", tint = MaterialTheme.colorScheme.tertiary)
                                            }
                                            IconButton(onClick = { childToDelete = child }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف کودک", tint = StatusError)
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        InfoPill(Icons.Filled.Bloodtype, "گروه خونی: ${ClinicConstants.bloodTypeLabel(child.bloodType)}")
                                        if (child.allergies.isNotBlank() && child.allergies != "ندارد") {
                                            Spacer(Modifier.height(6.dp))
                                            Text("حساسیت‌ها: ${child.allergies}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        if (child.chronicConditions.isNotBlank() && child.chronicConditions != "ندارد") {
                                            Spacer(Modifier.height(4.dp))
                                            Text("بیماری مزمن: ${child.chronicConditions}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(80.dp)) }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { editingChild = null; showFormDialog = true },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
                .testTag("add_child_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "افزودن فرزند")
        }
    }

    if (showFormDialog) {
        ChildFormDialog(
            initial = editingChild,
            isSaving = isSaving,
            onDismiss = { showFormDialog = false },
            onSave = { name, sex, jalali, blood, allergies, chronic ->
                onSaveChild(editingChild?.id, name, sex, jalali, blood, allergies, chronic) {
                    showFormDialog = false
                }
            },
        )
    }

    childToDelete?.let { child ->
        AlertDialog(
            onDismissRequest = { childToDelete = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("حذف پرونده ${child.name}", fontWeight = FontWeight.Bold) },
            text = { Text("آیا از حذف این پرونده مطمئن هستید؟") },
            confirmButton = {
                Button(shape = RoundedCornerShape(50), onClick = { onDeleteChild(child.id); childToDelete = null }) { Text("حذف") }
            },
            dismissButton = {
                TextButton(onClick = { childToDelete = null }) { Text("انصراف") }
            },
        )
    }
}

@Composable
private fun InfoPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), shape = RoundedCornerShape(50)) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(4.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ChildFormDialog(
    initial: ChildProfile?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, JalaliCalendar.JalaliDate, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var sex by remember { mutableStateOf(initial?.sex ?: ChildSex.BOY.key) }
    var birthText by remember { mutableStateOf(initial?.birthJalali ?: JalaliCalendar.todayTehran().plusDays(-180).toJalali().formattedIso()) }
    var bloodType by remember { mutableStateOf(initial?.bloodType ?: "unknown") }
    var allergies by remember { mutableStateOf(initial?.allergies ?: "") }
    var chronic by remember { mutableStateOf(initial?.chronicConditions ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initial == null) "افزودن فرزند جدید" else "ویرایش مشخصات فرزند", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("نام و نام خانوادگی *") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().testTag("child_name_input"),
                )
                OutlinedTextField(
                    value = birthText,
                    onValueChange = { birthText = it; errorMsg = null },
                    label = { Text("تاریخ تولد شمسی (مثال: 1404/05/12) *") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().testTag("child_birth_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = sex == "boy", onClick = { sex = "boy" }, label = { Text("پسر") })
                    FilterChip(selected = sex == "girl", onClick = { sex = "girl" }, label = { Text("دختر") })
                }
                Text("گروه خونی:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ClinicConstants.BLOOD_TYPES.forEach { bt ->
                        FilterChip(
                            selected = bloodType == bt,
                            onClick = { bloodType = bt },
                            label = { Text(ClinicConstants.bloodTypeLabel(bt)) },
                        )
                    }
                }
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("حساسیت‌های دارویی یا غذایی") },
                    maxLines = 2,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = chronic,
                    onValueChange = { chronic = it },
                    label = { Text("بیماری‌های زمینه‌ای یا مزمن") },
                    maxLines = 2,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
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
                    val parsed = JalaliCalendar.parseJalali(birthText)
                    val birthGreg = parsed?.let { JalaliCalendar.jalaliToGregorian(it.year, it.month, it.day) }
                    when {
                        name.trim().isEmpty() -> errorMsg = "لطفاً نام کودک را وارد کنید."
                        parsed == null || birthGreg == null -> errorMsg = "فرمت تاریخ تولد شمسی نامعتبر است (مثال: 1404/05/12)."
                        birthGreg.toTehranEpochMillis(0, 0) > System.currentTimeMillis() -> errorMsg = "تاریخ تولد نمی‌تواند در آینده باشد."
                        else -> onSave(name.trim(), sex, parsed, bloodType, allergies, chronic)
                    }
                },
                modifier = Modifier.testTag("save_child_button"),
            ) { Text(if (isSaving) "در حال ذخیره..." else "ذخیره") }
        },
        dismissButton = {
            OutlinedButton(shape = RoundedCornerShape(50), onClick = onDismiss) { Text("انصراف") }
        },
    )
}

@Composable
fun ParentVisitsScreen(
    visitsState: UiState<List<VisitSummary>>,
    selectedChild: ChildProfile?,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val dark = false
    val (mintBg, mintInk) = pastelCardTint("mint")
    val (peachBg, peachInk) = pastelCardTint("peach")

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PastelRoundBackButton(onClick = onBack)
            Text(
                "سوابق ویزیت",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            color = peachBg,
            shape = RoundedCornerShape(20.dp),
            border = if (dark) null else BorderStroke(1.dp, PastelPeachBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, null, tint = peachInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "در این بخش فقط دستورات پزشک و داروهای ثبت‌شده برای والدین نمایش داده می‌شود. تشخیص و یادداشت خصوصی پزشک محرمانه است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = peachInk,
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        when (visitsState) {
            UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is UiState.Error -> Text(visitsState.messageFa, color = StatusError)
            is UiState.Success -> {
                val filtered = if (selectedChild == null) visitsState.data
                else visitsState.data.filter { it.childId == selectedChild.id }
                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("هنوز ویزیتی برای نمایش ثبت نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filtered, key = { it.id }) { visit ->
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(visit.childName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(visit.visitJalali.toPersianDigits(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text("پزشک: ${visit.doctorName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    if (visit.symptoms.isNotBlank()) {
                                        Text("علائم گزارش‌شده: ${visit.symptoms}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Text("دستورات پزشک برای والد:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = mintInk)
                                    Text(visit.parentInstructions.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(2.dp))
                                    Surface(color = mintBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                            Icon(Icons.Filled.Medication, null, tint = mintInk, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text("داروها و دستور مصرف (ثبت‌شده توسط پزشک):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = mintInk)
                                                Text(visit.medicinesText.ifBlank { "دارویی ثبت نشده است." }, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyWarningSignsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val dark = false
    val (roseBg, roseInk) = pastelCardTint("rose")
    val signs = listOf(
        "تنگی نفس یا سختی در تنفس" to "نفس کشیدن تند، فرو رفتن قفسه سینه هنگام دم یا کبودی اطراف لب‌ها.",
        "تب بالا یا تب در نوزاد زیر ۳ ماه" to "تب ۳۸ درجه یا بیشتر در نوزاد زیر سه ماه، یا تب مداوم مقاوم به دارو.",
        "بی‌حالی شدید یا عدم هوشیاری" to "بیدار نشدن کودک، ضعف غیرعادی، گریه بی‌وقفه یا کاهش شدید واکنش.",
        "علائم کم‌آبی شدید بدن" to "نداشتن ادرار بیش از ۶ تا ۸ ساعت، گریه بدون اشک و خشکی شدید دهان.",
        "تشنج یا لرزش غیرعادی" to "حرکات تکراری کنترل‌نشده دست و پا یا خیره شدن همراه با بی‌واکنشی.",
        "استفراغ مداوم یا بثورات پوستی هشداردهنده" to "ناتوانی در نگه داشتن مایعات، یا لکه‌های بنفش/قرمز که با فشار محو نمی‌شوند.",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PastelRoundBackButton(onClick = onBack)
            Text("علائم هشدار اورژانسی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = roseInk)
        }

        Surface(
            color = roseBg,
            shape = RoundedCornerShape(26.dp),
            border = if (dark) null else BorderStroke(1.2.dp, PastelRoseBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape).background(StatusError),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.WarningAmber, null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "توجه مهم: این اپلیکیشن برای شرایط اورژانسی نیست",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = roseInk,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "در صورت مشاهده هر یک از علائم زیر، منتظر پاسخ یا نوبت مطب نمانید و فوراً با اورژانس ۱۱۵ تماس بگیرید یا به نزدیک‌ترین مرکز درمانی مراجعه کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        signs.forEachIndexed { idx, (title, detail) ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(StatusErrorContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text((idx + 1).toPersianDigits(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = StatusError)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        PastelHeartDivider()
        Spacer(Modifier.height(12.dp))
    }
}
