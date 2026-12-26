package com.example.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.ui.theme.BerryPrimary
import com.example.ui.theme.BerryPrimaryContainer
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.PastelBlobLavender
import com.example.ui.theme.PastelBlobMint
import com.example.ui.theme.PastelBlobPeach
import com.example.ui.theme.PastelBlobPink
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelLavenderCard
import com.example.ui.theme.PastelLavenderInk
import com.example.ui.theme.PastelMintCard
import com.example.ui.theme.PastelMintInk
import com.example.ui.theme.PastelPeachCard
import com.example.ui.theme.PastelPeachInk
import com.example.ui.theme.PastelRoseCard
import com.example.ui.theme.PastelRoseInk
import com.example.ui.theme.PlumOnBackground

data class PastelNavItem<T>(
    val destination: T,
    val label: String,
    val icon: ImageVector,
    val testTag: String,
)

/**
 * Full-screen warm cream backdrop (#FFFBF8) with organic pastel corner clouds
 * matching the storybook pastel mockups (always light, no iOS status bar).
 */
@Composable
fun PastelBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val baseColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
            .drawWithCache {
                val w = size.width
                val h = size.height

                val pinkBlob = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.44f, 0f)
                    cubicTo(w * 0.34f, h * 0.10f, w * 0.14f, h * 0.15f, 0f, h * 0.12f)
                    close()
                }
                val mintBlob = Path().apply {
                    moveTo(w * 0.62f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h * 0.13f)
                    cubicTo(w * 0.80f, h * 0.16f, w * 0.66f, h * 0.09f, w * 0.62f, 0f)
                    close()
                }
                val lavBlob = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.86f)
                    cubicTo(w * 0.18f, h * 0.91f, w * 0.42f, h * 0.93f, w * 0.48f, h)
                    close()
                }
                val peachBlob = Path().apply {
                    moveTo(w, h)
                    lineTo(w * 0.50f, h)
                    cubicTo(w * 0.64f, h * 0.92f, w * 0.84f, h * 0.90f, w, h * 0.84f)
                    close()
                }

                val pinkColor = PastelBlobPink.copy(alpha = 0.72f)
                val mintColor = PastelBlobMint.copy(alpha = 0.72f)
                val lavColor = PastelBlobLavender.copy(alpha = 0.74f)
                val peachColor = PastelBlobPeach.copy(alpha = 0.68f)
                val peachGlow = PastelBlobPeach.copy(alpha = 0.28f)
                val mintGlow = PastelBlobMint.copy(alpha = 0.24f)

                onDrawBehind {
                    drawPath(pinkBlob, color = pinkColor)
                    drawPath(mintBlob, color = mintColor)
                    drawCircle(color = peachGlow, radius = w * 0.24f, center = Offset(x = w * 0.96f, y = h * 0.38f))
                    drawCircle(color = mintGlow, radius = w * 0.20f, center = Offset(x = w * 0.04f, y = h * 0.58f))
                    drawPath(lavBlob, color = lavColor)
                    drawPath(peachBlob, color = peachColor)
                }
            },
    ) {
        content()
    }
}

/**
 * Custom Canvas pediatric logo: pastel pink heart with baby face + teal stethoscope,
 * paired with two-tone "کودک یار" typography and flanked subtitle lines.
 */
@Composable
fun PastelBrandLogo(
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true,
    compact: Boolean = false,
) {
    val iconSize = if (compact) 48.dp else 64.dp
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .semantics { contentDescription = "نشان کودک‌یار" },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Outer pink heart outline & soft fill
                val heart = Path().apply {
                    moveTo(w * 0.50f, h * 0.80f)
                    cubicTo(w * 0.14f, h * 0.60f, w * 0.12f, h * 0.22f, w * 0.34f, h * 0.16f)
                    cubicTo(w * 0.44f, h * 0.14f, w * 0.49f, h * 0.22f, w * 0.50f, h * 0.27f)
                    cubicTo(w * 0.51f, h * 0.22f, w * 0.56f, h * 0.14f, w * 0.66f, h * 0.16f)
                    cubicTo(w * 0.88f, h * 0.22f, w * 0.86f, h * 0.60f, w * 0.50f, h * 0.80f)
                    close()
                }
                drawPath(heart, color = BerryPrimaryContainer)
                drawPath(
                    heart,
                    color = BerryPrimary,
                    style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )

                // Baby smile & eyes inside heart
                drawCircle(color = BerryPrimary, radius = w * 0.03f, center = Offset(w * 0.42f, h * 0.41f))
                drawCircle(color = BerryPrimary, radius = w * 0.03f, center = Offset(w * 0.58f, h * 0.41f))
                drawArc(
                    color = BerryPrimary,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.41f, h * 0.42f),
                    size = Size(w * 0.18f, h * 0.13f),
                    style = Stroke(width = w * 0.042f, cap = StrokeCap.Round),
                )

                // Teal stethoscope curve & chestpiece at bottom
                val steth = Path().apply {
                    moveTo(w * 0.26f, h * 0.60f)
                    cubicTo(w * 0.26f, h * 0.88f, w * 0.72f, h * 0.90f, w * 0.74f, h * 0.56f)
                }
                drawPath(
                    steth,
                    color = MintSecondary,
                    style = Stroke(width = w * 0.06f, cap = StrokeCap.Round),
                )
                drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(w * 0.27f, h * 0.61f))
                drawCircle(
                    color = MintSecondary,
                    radius = w * 0.09f,
                    center = Offset(w * 0.27f, h * 0.61f),
                    style = Stroke(width = w * 0.045f),
                )
                drawCircle(color = MintSecondary, radius = w * 0.065f, center = Offset(w * 0.74f, h * 0.55f))

                // 3 sunny yellow sparkle rays on top-left/top-right
                val rayColor = Color(0xFFFFBD59)
                val rays = listOf(
                    Offset(w * 0.86f, h * 0.22f) to Offset(w * 0.96f, h * 0.16f),
                    Offset(w * 0.88f, h * 0.31f) to Offset(w * 0.98f, h * 0.31f),
                    Offset(w * 0.86f, h * 0.40f) to Offset(w * 0.95f, h * 0.46f),
                )
                rays.forEach { (s, e) ->
                    drawLine(rayColor, start = s, end = e, strokeWidth = w * 0.04f, cap = StrokeCap.Round)
                }
            }
        }

        Spacer(Modifier.height(if (compact) 4.dp else 6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = "کودک",
                style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = PlumOnBackground,
            )
            Text(
                text = "یار",
                style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = BerryPrimary,
            )
        }
        if (showSubtitle) {
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(1.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BerryPrimary.copy(alpha = 0.45f)),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "همراه هوشمند پزشک اطفال",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PlumOnBackground,
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(1.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BerryPrimary.copy(alpha = 0.45f)),
                )
            }
        }
    }
}

/**
 * Playful 3-ray hand-drawn pastel sparkle accent flanking pill buttons in the mockups.
 */
@Composable
fun PastelSparkleDashes(
    isLeftSide: Boolean,
    color: Color = BerryPrimary.copy(alpha = 0.72f),
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        if (isLeftSide) {
            drawLine(color, Offset(w * 0.85f, h * 0.25f), Offset(w * 0.25f, h * 0.12f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.82f, h * 0.50f), Offset(w * 0.14f, h * 0.50f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.85f, h * 0.75f), Offset(w * 0.25f, h * 0.88f), strokeWidth = 4.5f, cap = StrokeCap.Round)
        } else {
            drawLine(color, Offset(w * 0.15f, h * 0.25f), Offset(w * 0.75f, h * 0.12f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.15f, h * 0.75f), Offset(w * 0.75f, h * 0.88f), strokeWidth = 4.5f, cap = StrokeCap.Round)
        }
    }
}

/**
 * Coil 2 wrapper for pre-bundled watercolor illustrations.
 */
@Composable
fun PastelIllustration(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDecodePx: Int = 512,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val fallbackPainter = if (isPreview) painterResource(id = resId) else null
    val request = androidx.compose.runtime.remember(context, resId, maxDecodePx) {
        ImageRequest.Builder(context)
            .data(resId)
            .size(maxDecodePx)
            .precision(Precision.INEXACT)
            .allowRgb565(true)
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        placeholder = fallbackPainter,
        error = fallbackPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun PastelRoundBackButton(
    onClick: () -> Unit,
    contentDescription: String = "بازگشت",
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFFF3EBFF),
        border = BorderStroke(1.dp, PastelLavenderBorder),
        modifier = modifier.size(48.dp),
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Composable
fun PastelStatusPill(
    label: String,
    bgColor: Color,
    fgColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fgColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun PastelPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = contentPadding,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PastelOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    borderColor: Color = PastelLavenderBorder,
    contentColor: Color = MaterialTheme.colorScheme.tertiary,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.2.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = contentPadding,
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PastelHeartDivider(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(1.5.dp)
                .clip(RoundedCornerShape(50))
                .background(tint),
        )
        Spacer(Modifier.width(10.dp))
        Icon(
            imageVector = Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = tint.copy(alpha = (tint.alpha + 0.25f).coerceAtMost(1f)),
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(1.5.dp)
                .clip(RoundedCornerShape(50))
                .background(tint),
        )
    }
}

@Composable
fun PastelChildAvatar(
    name: String,
    sex: String = "M",
    size: Dp = 50.dp,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = if (sex.equals("F", ignoreCase = true) || sex.equals("girl", ignoreCase = true)) {
        PastelRoseCard to PastelRoseInk
    } else {
        PastelMintCard to PastelMintInk
    }
    val initial = name.trim().firstOrNull()?.toString()
    Surface(
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
        modifier = modifier.size(size),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (!initial.isNullOrBlank()) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.ChildCare,
                    contentDescription = name,
                    tint = fg,
                    modifier = Modifier.size(size * 0.52f),
                )
            }
        }
    }
}

/**
 * Floating white rounded pill bottom bar matching the pastel mockups.
 */
@Composable
fun <T> PastelFloatingBottomBar(
    items: List<PastelNavItem<T>>,
    selectedDestination: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    activeContainerColor: Color = BerryPrimaryContainer,
    activeContentColor: Color = BerryPrimary,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = item.destination == selectedDestination
                    val pillColor = if (selected) activeContainerColor else Color.Transparent
                    val contentColor = if (selected) activeContentColor else PlumOnBackground.copy(alpha = 0.78f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillColor)
                            .clickable { onSelect(item.destination) }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag(item.testTag),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun pastelCardTint(tone: String): Pair<Color, Color> {
    return when (tone) {
        "mint" -> PastelMintCard to PastelMintInk
        "peach" -> PastelPeachCard to PastelPeachInk
        "rose" -> PastelRoseCard to PastelRoseInk
        else -> PastelLavenderCard to PastelLavenderInk
    }
}
