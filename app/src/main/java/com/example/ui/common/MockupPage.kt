package com.example.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.PlumOnBackground
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

@Composable
fun MockupPage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    imageAspectRatio: Float = 852f / 1846f,
    modifier: Modifier = Modifier,
    maxDecodePx: Int = 1100,
    overlays: @Composable BoxScope.(width: Dp, height: Dp) -> Unit = { _, _ -> },
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            contentAlignment = Alignment.Center,
        ) {
            val containerRatio = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else imageAspectRatio
            val displayW: Dp
            val displayH: Dp
            if (containerRatio > imageAspectRatio) {
                displayH = maxHeight
                displayW = min(maxWidth, maxHeight * imageAspectRatio)
            } else {
                displayW = maxWidth
                displayH = min(maxHeight, maxWidth / imageAspectRatio)
            }

            Box(
                modifier = Modifier.size(width = displayW, height = displayH),
            ) {
                if (LocalInspectionMode.current) {
                    Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    val context = LocalContext.current
                    val density = LocalDensity.current
                    val reqW = with(density) { displayW.roundToPx() }.coerceIn(240, maxDecodePx)
                    val reqH = with(density) { displayH.roundToPx() }.coerceIn(400, (maxDecodePx * 2.3f).toInt())
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(drawableRes)
                            .size(reqW, reqH)
                            .precision(Precision.INEXACT)
                            .allowRgb565(true)
                            .crossfade(false)
                            .build(),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        overlays(displayW, displayH)
                    }
                }
            }
        }
    }
}

@Composable
fun BoxScope.MockupHotspot(
    frameW: Dp,
    frameH: Dp,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    contentDescription: String,
    testTag: String? = null,
    cornerRadius: Dp = 18.dp,
    debugTint: Color = Color.Transparent,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val rawW = frameW * w
    val rawH = frameH * h
    val targetW = if (rawW < 48.dp) 48.dp else rawW
    val targetH = if (rawH < 48.dp) 48.dp else rawH
    val offsetX = frameW * x - (targetW - rawW) / 2f
    val offsetY = frameH * y - (targetH - rawH) / 2f

    Box(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .size(width = targetW, height = targetH)
            .clip(RoundedCornerShape(cornerRadius))
            .background(debugTint)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics {
                this.contentDescription = contentDescription
            }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    )
}

@Composable
fun BoxScope.MockupLabelOverlay(
    frameW: Dp,
    frameH: Dp,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    text: String,
    backgroundColor: Color,
    textColor: Color = PlumOnBackground,
    fontSize: TextUnit = 15.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.End,
    cornerRadius: Dp = 10.dp,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .offset(x = frameW * x, y = frameH * y)
                .size(width = frameW * w, height = frameH * h)
                .clip(RoundedCornerShape(cornerRadius))
                .background(backgroundColor)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                ),
                color = textColor,
                textAlign = textAlign,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightBackendSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CreamBackground,
        contentColor = PlumOnBackground,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 660.dp)
                    .padding(bottom = 18.dp),
            ) {
                content()
            }
        }
    }
}
