package com.example.ui.foundation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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
import com.example.ui.common.PastelBackdrop
import com.example.ui.common.PastelBrandLogo
import com.example.ui.common.PastelHeartDivider
import com.example.ui.common.PastelIllustration
import com.example.ui.common.PastelOutlinedPillButton
import com.example.ui.common.PastelPillButton
import com.example.ui.common.PastelSparkleDashes
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryContainer
import com.example.ui.theme.PastelBlobMint
import com.example.ui.theme.PastelBlobPeach
import com.example.ui.theme.PastelBlobPink
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelLavenderCard
import com.example.ui.theme.PastelLavenderInk
import com.example.ui.theme.PastelMintBorder
import com.example.ui.theme.PastelMintCard
import com.example.ui.theme.PastelMintInk
import com.example.ui.theme.PastelPeachBorder
import com.example.ui.theme.PastelPeachCard
import com.example.ui.theme.PastelPeachInk
import com.example.ui.theme.PlumOnBackground
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.sp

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

    PastelBackdrop(modifier = Modifier.safeDrawingPadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Spacer(Modifier.height(10.dp))
                PastelBrandLogo(showSubtitle = true)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "با کودک‌یار، سلامت و رشد فرزندتان\nرا بهتر همراهی کنید.",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = PlumOnBackground,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                )
                Spacer(Modifier.height(6.dp))
                PastelHeartDivider(tint = BerryPrimary.copy(alpha = 0.55f))
            }

            Spacer(Modifier.height(8.dp))

            // Watercolor illustration framed with gentle pastel waves underneath
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    PastelIllustration(
                        resId = R.drawable.img_hero_pediatric_care_1798321550466,
                        contentDescription = "تصویر پزشک اطفال همراه کودک و عروسک",
                        contentScale = ContentScale.Crop,
                        maxDecodePx = 800,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                    )
                }

                // Soft pastel mint-peach wave ribbon matching the splash artwork
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val waveMint = Path().apply {
                        moveTo(0f, h * 0.45f)
                        cubicTo(w * 0.25f, h * 0.05f, w * 0.60f, h * 0.85f, w, h * 0.30f)
                        lineTo(w, h)
                        cubicTo(w * 0.65f, h * 0.95f, w * 0.30f, h * 0.35f, 0f, h * 0.80f)
                        close()
                    }
                    val wavePeach = Path().apply {
                        moveTo(w * 0.45f, h * 0.52f)
                        cubicTo(w * 0.72f, h * 0.15f, w * 0.88f, h * 0.20f, w, h * 0.45f)
                        lineTo(w, h * 0.82f)
                        cubicTo(w * 0.82f, h * 0.60f, w * 0.62f, h * 0.82f, w * 0.45f, h * 0.52f)
                        close()
                    }
                    drawPath(waveMint, color = PastelBlobMint.copy(alpha = 0.85f))
                    drawPath(wavePeach, color = PastelBlobPeach.copy(alpha = 0.75f))
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (errorMessage != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        color = StatusErrorContainer,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, StatusError.copy(alpha = 0.3f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = "خطا",
                                tint = StatusError,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Wide berry-pink CTA pill button flanked by sparkle dashes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    PastelSparkleDashes(isLeftSide = false)
                    Spacer(Modifier.width(10.dp))
                    Button(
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
                        enabled = !isLoading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BerryPrimary,
                            contentColor = Color.White,
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                        modifier = Modifier
                            .widthIn(min = 210.dp, max = 270.dp)
                            .height(58.dp)
                            .testTag("google_sign_in_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "در حال ورود...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Text(
                                text = "شروع کنید",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    PastelSparkleDashes(isLeftSide = true)
                }

                // Developer credit link right under the Start button
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("novacode_credit_link")
                        .semantics {
                            contentDescription = "توسعه و اجرا توسط نواکد - باز کردن وب‌سایت"
                        }
                        .clickable(role = Role.Button) {
                            runCatching { uriHandler.openUri("https://missmohamadi.github.io/") }
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "توسعه و اجرا توسط نواکد",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6B3E94),
                        textDecoration = TextDecoration.Underline,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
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

    PastelBackdrop(modifier = Modifier.safeDrawingPadding()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!userEmail.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("role_picker_sign_out_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "خروج از حساب",
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }

                PastelBrandLogo(showSubtitle = true, compact = false)

                // Soft pink pill title flanked by pastel sparkles
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    PastelSparkleDashes(isLeftSide = false)
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = BerryPrimaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = "نقش خود را انتخاب کنید",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PlumOnBackground,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    PastelSparkleDashes(isLeftSide = true)
                }

                if (errorMessage != null) {
                    Surface(
                        color = StatusErrorContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusError,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                RoleSelectionCard(
                    role = AppRole.PARENT,
                    illustrationRes = R.drawable.img_role_parent_1798321550549,
                    illustrationDesc = "تصویر مادر و کودک",
                    cardColor = PastelMintCard,
                    borderColor = PastelMintBorder,
                    inkColor = PastelMintInk,
                    description = "مشاهده پرونده فرزندتان و پیگیری روند رشد او",
                    selected = selectedRole == AppRole.PARENT,
                    isCurrentActive = currentRole == AppRole.PARENT,
                    enabled = !isBusy,
                    testTag = "select_role_parent",
                    onClick = { selectedRole = AppRole.PARENT },
                )

                RoleSelectionCard(
                    role = AppRole.DOCTOR,
                    illustrationRes = R.drawable.img_role_doctor_1798321550719,
                    illustrationDesc = "تصویر پزشک اطفال",
                    cardColor = PastelPeachCard,
                    borderColor = PastelPeachBorder,
                    inkColor = PastelPeachInk,
                    description = "ثبت معاینه، مدیریت بیماران و پیگیری رشد کودکان",
                    selected = selectedRole == AppRole.DOCTOR,
                    isCurrentActive = currentRole == AppRole.DOCTOR,
                    enabled = !isBusy,
                    testTag = "select_role_doctor",
                    onClick = { selectedRole = AppRole.DOCTOR },
                )

                RoleSelectionCard(
                    role = AppRole.SECRETARY,
                    illustrationRes = R.drawable.img_role_secretary_1798321550070,
                    illustrationDesc = "تصویر منشی مطب",
                    cardColor = PastelLavenderCard,
                    borderColor = PastelLavenderBorder,
                    inkColor = PastelLavenderInk,
                    description = "مدیریت نوبت‌ها و پیگیری مراجعه‌کنندگان",
                    selected = selectedRole == AppRole.SECRETARY,
                    isCurrentActive = currentRole == AppRole.SECRETARY,
                    enabled = !isBusy,
                    testTag = "select_role_secretary",
                    onClick = { selectedRole = AppRole.SECRETARY },
                )

                Spacer(Modifier.height(4.dp))

                if (isBusy) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = BerryPrimary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "در حال تنظیم نقش و آماده‌سازی پنل...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumOnBackground,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        PastelSparkleDashes(isLeftSide = false)
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onSelectRole(selectedRole) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BerryPrimary,
                                contentColor = Color.White,
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .widthIn(min = 210.dp, max = 260.dp)
                                .height(56.dp)
                                .testTag("confirm_role_button"),
                        ) {
                            Text(
                                text = "تأیید و ادامه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        PastelSparkleDashes(isLeftSide = true)
                    }
                }

                if (canCancel && !isBusy) {
                    PastelOutlinedPillButton(
                        text = "بازگشت به صفحه اصلی",
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .testTag("cancel_role_picker_button"),
                    )
                }

                PastelHeartDivider()
            }
        }
    }
}

@Composable
private fun RoleSelectionCard(
    role: AppRole,
    illustrationRes: Int,
    illustrationDesc: String,
    cardColor: Color,
    borderColor: Color,
    inkColor: Color,
    description: String,
    selected: Boolean,
    isCurrentActive: Boolean,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(26.dp),
        color = cardColor,
        shadowElevation = if (selected) 2.dp else 0.dp,
        border = BorderStroke(
            width = if (selected) 2.2.dp else 1.2.dp,
            color = if (selected) MaterialTheme.colorScheme.tertiary else borderColor,
        ),
    ) {
        // In RTL Row: Radio sits on far right, title+desc in center, illustration on far left (exact mockup order)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (selected) "انتخاب شده" else "انتخاب نشده",
                tint = if (selected) MaterialTheme.colorScheme.tertiary else inkColor.copy(alpha = 0.45f),
                modifier = Modifier.size(26.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = role.labelFa,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = inkColor,
                    )
                    if (isCurrentActive) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "فعلی",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = inkColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = inkColor.copy(alpha = 0.9f),
                )
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface),
                modifier = Modifier.size(width = 104.dp, height = 94.dp),
            ) {
                PastelIllustration(
                    resId = illustrationRes,
                    contentDescription = illustrationDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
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
