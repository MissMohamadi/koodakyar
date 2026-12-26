package com.example.ui.foundation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.auth.onGoogleSignInClicked
import com.example.core.time.JalaliCalendar
import com.example.core.time.toPersianDigits
import com.example.data.ClinicConstants
import com.example.data.model.AppRole
import com.example.data.model.Appointment
import com.example.data.model.ChildProfile
import com.example.data.model.UiState
import com.example.data.repository.FoundationOverview
import com.example.data.repository.SecurityCheckItem
import com.example.ui.common.MockupHotspot
import com.example.ui.common.MockupPage
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.LavenderTertiary
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelMintBorder
import com.example.ui.theme.PastelPeachBorder
import com.example.ui.theme.PlumOnBackground
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    MockupPage(
        drawableRes = R.drawable.screen_auth_splash,
        contentDescription = "صفحه خوش‌آمدگویی کودک‌یار",
        imageAspectRatio = 853f / 1844f,
    ) { w, h ->
        if (errorMessage != null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(
                    color = StatusErrorContainer.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .offset(x = w * 0.08f, y = h * 0.745f)
                        .size(width = w * 0.84f, height = h * 0.07f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = "خطا",
                            tint = StatusError,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusError,
                            maxLines = 2,
                        )
                    }
                }
            }
        }

        // Hotspot over the "شروع کنید" pill button in the mockup
        MockupHotspot(
            frameW = w,
            frameH = h,
            x = 0.24f,
            y = 0.835f,
            w = 0.52f,
            h = 0.080f,
            contentDescription = "شروع کنید - ورود با حساب گوگل",
            testTag = "google_sign_in_button",
            cornerRadius = 32.dp,
            enabled = !isLoading,
            onClick = {
                errorMessage = null
                isLoading = true
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isLoading = false
                        onAuthSuccess()
                    },
                    onAuthError = { msg ->
                        isLoading = false
                        errorMessage = msg
                    },
                    scope = scope,
                    onAuthCancelled = { isLoading = false },
                )
            },
        )

        if (isLoading) {
            Surface(
                color = BerryPrimary.copy(alpha = 0.94f),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .offset(x = w * 0.25f, y = h * 0.838f)
                    .size(width = w * 0.50f, height = h * 0.074f),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "در حال ورود...",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Clickable NovaCode developer credit directly under "شروع کنید"
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .offset(x = w * 0.14f, y = h * 0.916f)
                    .width(w * 0.72f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .testTag("novacode_credit_link")
                    .semantics {
                        contentDescription = "توسعه و اجرا توسط نواکد - باز کردن وب‌سایت"
                    }
                    .clickable(role = Role.Button) {
                        runCatching { uriHandler.openUri("https://missmohamadi.github.io/") }
                    },
                contentAlignment = Alignment.TopCenter,
            ) {
                Text(
                    text = "توسعه و اجرا توسط نواکد",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = Color(0xFF6B3E94),
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
fun RolePickerScreen(
    userEmail: String?,
    currentRole: AppRole?,
    isBusy: Boolean,
    errorMessage: String?,
    canCancel: Boolean,
    onSelectRole: (AppRole) -> Unit,
    onCancel: () -> Unit,
    onSignOut: () -> Unit,
) {
    if (canCancel) {
        BackHandler(onBack = onCancel)
    }

    var selectedRole by remember(currentRole) { mutableStateOf(currentRole ?: AppRole.DOCTOR) }

    MockupPage(
        drawableRes = R.drawable.screen_role_picker,
        contentDescription = "انتخاب نقش کاربری در کودک‌یار",
        imageAspectRatio = 852f / 1846f,
    ) { w, h ->
        // Top-left compact Sign Out button over empty pastel wave corner
        Surface(
            shape = CircleShape,
            color = CreamBackground.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, PastelLavenderBorder),
            modifier = Modifier
                .offset(x = w * 0.03f, y = h * 0.038f)
                .size(48.dp),
        ) {
            IconButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("role_picker_sign_out_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "خروج از حساب",
                    tint = LavenderTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Top-right Back button when switching roles from an active dashboard
        if (canCancel && !isBusy) {
            Surface(
                shape = CircleShape,
                color = CreamBackground.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, PastelMintBorder),
                modifier = Modifier
                    .offset(x = w * 0.85f, y = h * 0.038f)
                    .size(48.dp),
            ) {
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("cancel_role_picker_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "بازگشت به صفحه اصلی",
                        tint = PlumOnBackground,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (!userEmail.isNullOrBlank()) {
            Surface(
                color = CreamBackground.copy(alpha = 0.85f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, PastelPeachBorder),
                modifier = Modifier
                    .offset(x = w * 0.22f, y = h * 0.94f)
                    .size(width = w * 0.56f, height = h * 0.034f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.labelSmall,
                        color = PlumOnBackground.copy(alpha = 0.78f),
                        maxLines = 1,
                    )
                }
            }
        }

        if (errorMessage != null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(
                    color = StatusErrorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .offset(x = w * 0.06f, y = h * 0.79f)
                        .size(width = w * 0.88f, height = h * 0.055f),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusError,
                            maxLines = 2,
                        )
                    }
                }
            }
        }

        // Visual selection border & synced radio dot for Parent / Doctor / Secretary cards
        RoleSelectionOverlayRing(
            frameW = w,
            frameH = h,
            y = 0.342f,
            selected = selectedRole == AppRole.PARENT,
            borderColor = LavenderTertiary,
            fillBg = Color(0xFFE0F3EA),
        )
        RoleSelectionOverlayRing(
            frameW = w,
            frameH = h,
            y = 0.500f,
            selected = selectedRole == AppRole.DOCTOR,
            borderColor = LavenderTertiary,
            fillBg = Color(0xFFFDEBD9),
        )
        RoleSelectionOverlayRing(
            frameW = w,
            frameH = h,
            y = 0.658f,
            selected = selectedRole == AppRole.SECRETARY,
            borderColor = LavenderTertiary,
            fillBg = Color(0xFFF1E6FC),
        )

        // Interactive hotspots over each role card
        MockupHotspot(
            frameW = w,
            frameH = h,
            x = 0.04f,
            y = 0.342f,
            w = 0.92f,
            h = 0.145f,
            contentDescription = "انتخاب نقش والد",
            testTag = "select_role_parent",
            cornerRadius = 26.dp,
            enabled = !isBusy,
            onClick = { selectedRole = AppRole.PARENT },
        )
        MockupHotspot(
            frameW = w,
            frameH = h,
            x = 0.04f,
            y = 0.500f,
            w = 0.92f,
            h = 0.145f,
            contentDescription = "انتخاب نقش پزشک",
            testTag = "select_role_doctor",
            cornerRadius = 26.dp,
            enabled = !isBusy,
            onClick = { selectedRole = AppRole.DOCTOR },
        )
        MockupHotspot(
            frameW = w,
            frameH = h,
            x = 0.04f,
            y = 0.658f,
            w = 0.92f,
            h = 0.145f,
            contentDescription = "انتخاب نقش منشی",
            testTag = "select_role_secretary",
            cornerRadius = 26.dp,
            enabled = !isBusy,
            onClick = { selectedRole = AppRole.SECRETARY },
        )

        // Confirm button hotspot ("تأیید و ادامه")
        MockupHotspot(
            frameW = w,
            frameH = h,
            x = 0.24f,
            y = 0.823f,
            w = 0.52f,
            h = 0.080f,
            contentDescription = "تأیید و ادامه",
            testTag = "confirm_role_button",
            cornerRadius = 32.dp,
            enabled = !isBusy,
            onClick = { onSelectRole(selectedRole) },
        )

        if (isBusy) {
            Surface(
                color = BerryPrimary.copy(alpha = 0.95f),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .offset(x = w * 0.245f, y = h * 0.826f)
                    .size(width = w * 0.51f, height = h * 0.074f),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "در حال آماده‌سازی...",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleSelectionOverlayRing(
    frameW: androidx.compose.ui.unit.Dp,
    frameH: androidx.compose.ui.unit.Dp,
    y: Float,
    selected: Boolean,
    borderColor: Color,
    fillBg: Color,
) {
    if (selected) {
        Box(
            modifier = Modifier
                .offset(x = frameW * 0.042f, y = frameH * y)
                .size(width = frameW * 0.916f, height = frameH * 0.141f)
                .border(2.5.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(24.dp)),
        )
    }

    // Dynamic radio indicator painted over the right-side radio spot of each card
    val radioCenterY = y + 0.036f
    Box(
        modifier = Modifier
            .offset(x = frameW * 0.863f, y = frameH * radioCenterY)
            .size(frameW * 0.064f)
            .clip(CircleShape)
            .background(fillBg),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.86f)
                .clip(CircleShape)
                .background(Color.White)
                .border(
                    width = if (selected) 2.5.dp else 1.5.dp,
                    color = if (selected) borderColor else Color(0xFFB8C0CC),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.54f)
                        .clip(CircleShape)
                        .background(borderColor),
                )
            }
        }
    }
}


@Composable
fun FoundationHubScreen(
    role: AppRole,
    displayName: String,
    overviewState: UiState<FoundationOverview>,
    securityChecks: List<SecurityCheckItem>,
    isAuditing: Boolean,
    actionMessage: String?,
    onSwitchRole: () -> Unit,
    onRefresh: () -> Unit,
    onRunSecurityAudit: () -> Unit,
    onSignOut: () -> Unit,
) {
    val today = remember { JalaliCalendar.todayTehran() }
    val dayName = remember(today) {
        JalaliCalendar.WEEKDAY_NAMES_FULL.getOrElse(today.dayOfWeekSaturdayFirst()) { "" }
    }
    val tehranTime = remember { JalaliCalendar.currentTehranTimeFormatted() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hero header card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    Color(0xFF0D9488),
                                ),
                            ),
                        )
                        .padding(20.dp),
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50.dp),
                                ) {
                                    Text(
                                        text = "نقش فعال: ${role.labelFa}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = onRefresh,
                                    modifier = Modifier.testTag("refresh_overview_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "به‌روزرسانی اطلاعات",
                                        tint = Color.White,
                                    )
                                }
                                IconButton(
                                    onClick = onSignOut,
                                    modifier = Modifier.testTag("sign_out_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = "خروج از حساب",
                                        tint = Color.White,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "سلام، $displayName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$dayName، ${today.toJalali().formattedReadable()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$tehranTime (تهران)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onSwitchRole,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White,
                            ),
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("switch_demo_role_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("تغییر نقش کاربری (والد / پزشک / منشی)")
                        }
                    }
                }

                if (actionMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = actionMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                // Week-starts-Saturday strip confirming Jalali calendar
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "تقویم هفتگی مطب (شروع هفته از شنبه)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(10.dp))
                        val todayDow = today.dayOfWeekSaturdayFirst()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            JalaliCalendar.WEEKDAY_NAMES_SHORT.forEachIndexed { idx, shortName ->
                                val d = today.plusDays(idx - todayDow)
                                val isToday = idx == todayDow
                                val isFriday = idx == 6
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isToday -> MaterialTheme.colorScheme.primary
                                                isFriday -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                                else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = shortName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isToday) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = d.toJalali().day.toPersianDigits(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Database Overview
                when (overviewState) {
                    UiState.Loading -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text("در حال دریافت داده‌ها از پایگاه‌داده...")
                            }
                        }
                    }

                    is UiState.Error -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = StatusErrorContainer),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = overviewState.messageFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StatusError,
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(onClick = onRefresh) { Text("تلاش مجدد") }
                            }
                        }
                    }

                    is UiState.Success -> {
                        val data = overviewState.data
                        MetricsGrid(role = role, data = data)
                        SeedPreviewCard(role = role, data = data)
                    }
                }

                // Live Firestore Security Audit Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "آزمایش زنده امنیت پایگاه‌داده",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "تأیید قوانین Firestore برای نقش ${role.labelFa}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onRunSecurityAudit,
                            enabled = !isAuditing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("run_security_audit_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        ) {
                            if (isAuditing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("در حال بررسی قوانین...")
                            } else {
                                Text("اجرای تست دسترسی روی Firestore")
                            }
                        }

                        AnimatedVisibility(visible = securityChecks.isNotEmpty()) {
                            Column(
                                modifier = Modifier.padding(top = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                securityChecks.forEach { item ->
                                    Surface(
                                        color = if (item.passed) StatusSuccessContainer else StatusErrorContainer,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Icon(
                                                imageVector = if (item.passed) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                                contentDescription = null,
                                                tint = if (item.passed) StatusSuccess else StatusError,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = item.titleFa,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (item.passed) StatusSuccess else StatusError,
                                                )
                                                Text(
                                                    text = item.detailFa,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Phase roadmap banner
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "فاز ۱ (زیرساخت) تکمیل شد ✓",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "پس از تأیید شما، فاز ۲ (صفحات کامل والد: فرزندان، نمودار رشد با منحنی نمونه WHO، واکسن‌ها، نوبت‌دهی بدون رزرو تکراری، سوابق ویزیت و علائم هشدار اورژانسی) ساخته خواهد شد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MetricsGrid(role: AppRole, data: FoundationOverview) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatTile(
            modifier = Modifier.weight(1f),
            icon = Icons.Filled.ChildCare,
            label = if (role == AppRole.PARENT) "فرزندان شما" else "کودکان ثبت‌شده",
            value = data.childrenCount.toPersianDigits(),
            tint = MaterialTheme.colorScheme.primary,
            bg = MaterialTheme.colorScheme.primaryContainer,
        )
        StatTile(
            modifier = Modifier.weight(1f),
            icon = Icons.Filled.EventAvailable,
            label = "نوبت‌های ثبت‌شده",
            value = data.appointmentsCount.toPersianDigits(),
            tint = MaterialTheme.colorScheme.secondary,
            bg = MaterialTheme.colorScheme.secondaryContainer,
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (role) {
            AppRole.PARENT -> {
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.NotificationsActive,
                    label = "یادآورهای خوانده‌نشده",
                    value = data.unreadRemindersCount.toPersianDigits(),
                    tint = MaterialTheme.colorScheme.secondary,
                    bg = MaterialTheme.colorScheme.secondaryContainer,
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Vaccines,
                    label = "واکسن‌ها",
                    value = (if (data.vaccineTemplatesCount > 0) data.vaccineTemplatesCount else ClinicConstants.SAMPLE_VACCINE_TEMPLATES.size).toPersianDigits(),
                    tint = MaterialTheme.colorScheme.tertiary,
                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                )
            }
            AppRole.DOCTOR -> {
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.MedicalServices,
                    label = "خلاصه ویزیت‌ها",
                    value = data.visitsCount.toPersianDigits(),
                    tint = MaterialTheme.colorScheme.tertiary,
                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Lock,
                    label = "یادداشت خصوصی پزشک",
                    value = data.privateNotesCount.toPersianDigits(),
                    tint = StatusSuccess,
                    bg = StatusSuccessContainer,
                )
            }
            AppRole.SECRETARY -> {
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Schedule,
                    label = "طول هر نوبت",
                    value = "${(data.clinicSettings?.slotLengthMinutes ?: 20).toPersianDigits()} دقیقه",
                    tint = MaterialTheme.colorScheme.tertiary,
                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Lock,
                    label = "یادداشت‌های پزشکی",
                    value = "مسدود",
                    tint = StatusError,
                    bg = StatusErrorContainer,
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    bg: Color,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SeedPreviewCard(role: AppRole, data: FoundationOverview) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = if (role == AppRole.PARENT) "فرزندان متصل به حساب شما" else "لیست بیماران مطب",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(10.dp))
            if (data.sampleChildren.isEmpty()) {
                Text(
                    text = "هنوز کودکی ثبت نشده است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                data.sampleChildren.forEachIndexed { idx, child ->
                    ChildPreviewRow(child)
                    if (idx < data.sampleChildren.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }

            if (data.sampleAppointments.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "نوبت‌های نزدیک (ساعت تهران)",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(10.dp))
                data.sampleAppointments.take(4).forEachIndexed { idx, appt ->
                    AppointmentPreviewRow(appt)
                    if (idx < data.sampleAppointments.take(4).lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildPreviewRow(child: ChildProfile) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.ChildCare,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = child.name, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${JalaliCalendar.formatAgePersian(child.birthGregorian)} · ${child.parentName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(50.dp),
        ) {
            Text(
                text = ClinicConstants.bloodTypeLabel(child.bloodType),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun AppointmentPreviewRow(appt: Appointment) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "${appt.childName} — ${appt.reason}", style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${appt.jalaliDate.toPersianDigits()} · ساعت ${appt.timeHHmm.toPersianDigits()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            color = when (appt.parsedStatus.key) {
                "confirmed", "completed" -> StatusSuccessContainer
                "cancelled", "no_show" -> StatusErrorContainer
                else -> MaterialTheme.colorScheme.secondaryContainer
            },
            shape = RoundedCornerShape(50.dp),
        ) {
            Text(
                text = appt.parsedStatus.labelFa,
                style = MaterialTheme.typography.labelSmall,
                color = when (appt.parsedStatus.key) {
                    "confirmed", "completed" -> StatusSuccess
                    "cancelled", "no_show" -> StatusError
                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}
