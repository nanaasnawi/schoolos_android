package com.schoolos.android.core.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Subject
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import com.schoolos.android.core.common.toHumanReadableError
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// ─── Brand Logo — Dynamic School Logo & Vector Crest Support ───────────────
@Composable
fun SchoolOsBrandLogo(
    modifier: Modifier = Modifier,
    size: Int = 40,
    logoUrl: String? = null,
) {
    if (!logoUrl.isNullOrBlank()) {
        Box(
            modifier = modifier.size(size.dp),
            contentAlignment = Alignment.Center,
        ) {
            DynamicSchoolLogo(
                logoUrl = logoUrl,
                modifier = Modifier
                    .size(size.dp)
                    .clip(RoundedCornerShape((size * 0.28).dp))
                    .border(1.dp, GlassBorder, RoundedCornerShape((size * 0.28).dp)),
                fallback = {
                    DefaultBrandLogoContent(size)
                }
            )
        }
    } else {
        DefaultBrandLogoContent(size, modifier)
    }
}

@Composable
private fun DefaultBrandLogoContent(
    size: Int,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logoGlow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow",
    )

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size((size * 1.25).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            NeonBlue.copy(alpha = 0.2f * glowPulse),
                            StudentNeon.copy(alpha = 0.1f * glowPulse),
                            Color.Transparent,
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape((size * 0.28).dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(NeonBlue, StudentNeon)
                    )
                )
                .shadow(4.dp, RoundedCornerShape((size * 0.28).dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.School,
                contentDescription = "Akselerasi-Edu Logo",
                tint = Color.White,
                modifier = Modifier.size((size * 0.58).dp),
            )
        }
    }
}

// ─── Glass Card (Adaptive Surface Card) ───────────────────────────────────
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = CosmicNavy,
    borderColor: Color = GlassBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(cornerRadius), spotColor = GlassOverlay)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        content()
    }
}

// ─── Neon Card (Soft Light Gradient Fill + Vibrant Border) ──────────────────
@Composable
fun NeonCard(
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        gradientColors.first().copy(alpha = 0.08f),
                        gradientColors.last().copy(alpha = 0.03f),
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(gradientColors.map { it.copy(alpha = 0.5f) }),
                RoundedCornerShape(cornerRadius),
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        content()
    }
}

// ─── Gradient Card ────────────────────────────────────────────────────────────
@Composable
fun GradientCard(
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(gradientColors))
            .shadow(4.dp, RoundedCornerShape(cornerRadius), spotColor = gradientColors.first().copy(alpha = 0.3f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        content()
    }
}

// ─── Donut Chart — Bright Light Version ──────────────────────────────────────
@Composable
fun DonutChart(
    percentage: Float = 0.90f,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 24f,
    activeColor: Color = NeonSuccess,
    backgroundColor: Color = NeonSuccess.copy(alpha = 0.12f),
    labelText: String = "Hadir",
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = size.minDimension
            val radius = (canvasSize - strokeWidth) / 2
            val cx = size.width / 2
            val cy = size.height / 2
            drawArc(
                color = backgroundColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * percentage.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(percentage * 100).toInt()}%",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = activeColor,
            )
            Text(
                text = labelText,
                fontSize = 10.sp,
                color = TextSecondary,
            )
        }
    }
}

// ─── Multi-Segment Donut Chart ────────────────────────────────────────────────
data class DonutSegment(val value: Float, val color: Color, val label: String)

@Composable
fun MultiDonutChart(
    segments: List<DonutSegment>,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 20f,
    centerText: String = "",
    centerSubText: String = "",
) {
    val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = size.minDimension
            val radius = (canvasSize - strokeWidth) / 2
            val cx = size.width / 2; val cy = size.height / 2
            var startAngle = -90f
            segments.forEach { seg ->
                val sweep = (seg.value / total) * 360f
                drawArc(
                    color = seg.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (centerText.isNotEmpty()) {
                Text(
                    text = centerText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
            }
            if (centerSubText.isNotEmpty()) {
                Text(
                    text = centerSubText,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ─── Line Trend Chart ─────────────────────────────────────────────────────────
@Composable
fun LineTrendChart(
    dataPoints: List<Float> = emptyList(),
    lineColor: Color = NeonBlue,
    fillColor: Color = lineColor.copy(alpha = 0.12f),
    modifier: Modifier = Modifier,
    minValue: Float = 60f,
    maxValue: Float = 100f,
) {
    Canvas(modifier = modifier) {
        if (dataPoints.size < 2) return@Canvas
        val w = size.width; val h = size.height
        val range = (maxValue - minValue).coerceAtLeast(1f)
        val pts = dataPoints.mapIndexed { i, v ->
            Offset(
                x = i * (w / (dataPoints.size - 1)),
                y = h - ((v - minValue) / range * h),
            )
        }
        val fillPath = Path().apply {
            moveTo(pts.first().x, h)
            pts.forEach { lineTo(it.x, it.y) }
            lineTo(pts.last().x, h)
            close()
        }
        drawPath(fillPath, Brush.verticalGradient(listOf(fillColor, Color.Transparent)))
        val linePath = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            pts.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(linePath, lineColor, style = Stroke(4f, cap = StrokeCap.Round))
        pts.forEach { p ->
            drawCircle(lineColor.copy(alpha = 0.25f), 8f, p)
            drawCircle(lineColor, 5f, p)
            drawCircle(Color.White, 2.5f, p)
        }
    }
}

// ─── Metric Ring (Arc Progress Animation Retained) ───────────────────────────
@Composable
fun MetricRing(
    progress: Float, // 0f..1f
    label: String,
    value: String,
    color: Color = NeonBlue,
    size: Dp = 90.dp,
    strokeWidth: Float = 10f,
) {
    var animTarget by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = animTarget,
        animationSpec = tween(1400, easing = FastOutSlowInEasing),
        label = "metricRing",
    )
    LaunchedEffect(progress) { animTarget = progress }

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = (this.size.minDimension - strokeWidth) / 2
            val cx = this.size.width / 2
            val cy = this.size.height / 2
            drawArc(
                color = color.copy(alpha = 0.12f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2, r * 2),
                style = Stroke(strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2, r * 2),
                style = Stroke(strokeWidth, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
            Text(label, fontSize = 8.sp, color = TextSecondary, textAlign = TextAlign.Center)
        }
    }
}

// ─── Pulse Animation ─────────────────────────────────────────────────────────
@Composable
fun PulseAnimation(
    pulseFraction: Float = 0.08f,
    content: @Composable () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1f + pulseFraction,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )
    Box(modifier = Modifier.scale(scale)) { content() }
}

// ─── Animated Score Circle (Animation Retained) ──────────────────────────────
@Composable
fun AnimatedScoreCircle(
    score: Int,
    maxScore: Int,
    size: Dp = 120.dp,
    color: Color = NeonBlue,
) {
    var animTarget by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = animTarget,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "scoreAnim",
    )
    LaunchedEffect(score) { animTarget = score.toFloat() / maxScore.coerceAtLeast(1) }

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 14f
            val radius = (size.toPx() - stroke) / 2
            val cx = this.size.width / 2; val cy = this.size.height / 2
            drawArc(
                color = color.copy(alpha = 0.12f), -90f, 360f, false,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = color, -90f, 360f * animatedProgress, false,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${(animatedProgress * maxScore).toInt()}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = color,
            )
            Text(
                "/ $maxScore",
                fontSize = 11.sp,
                color = TextSecondary,
            )
        }
    }
}

// ─── Circular Timer ──────────────────────────────────────────────────────────
@Composable
fun CircularTimer(
    progress: Float,
    timeLabel: String,
    modifier: Modifier = Modifier,
    activeColor: Color = NeonError,
    trackColor: Color = NeonError.copy(alpha = 0.12f),
    strokeWidth: Float = 10f,
) {
    val isUrgent = progress < 0.3f
    if (isUrgent) {
        PulseAnimation(0.05f) {
            CircularTimerInner(progress, timeLabel, modifier, activeColor, trackColor, strokeWidth)
        }
    } else {
        CircularTimerInner(progress, timeLabel, modifier, activeColor, trackColor, strokeWidth)
    }
}

@Composable
private fun CircularTimerInner(
    progress: Float, timeLabel: String, modifier: Modifier,
    activeColor: Color, trackColor: Color, strokeWidth: Float,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.minDimension; val r = (s - strokeWidth) / 2
            val cx = this.size.width / 2; val cy = this.size.height / 2
            drawArc(trackColor, -90f, 360f, false,
                Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(strokeWidth, cap = StrokeCap.Round))
            drawArc(activeColor, -90f, 360f * progress, false,
                Offset(cx - r, cy - r), Size(r * 2, r * 2), style = Stroke(strokeWidth, cap = StrokeCap.Round))
        }
        Text(timeLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp,
            color = if (progress < 0.3f) activeColor else TextPrimary)
    }
}

// ─── REDESIGNED DATE WIDGETS (Bright Light Educational Style) ───────────────

/**
 * EducationalDateBadge — Redesigned date badge with calendar icon chip, clean date typography,
 * and soft background tint.
 */
@Composable
fun EducationalDateBadge(
    dateIso: String?,
    modifier: Modifier = Modifier,
    showTime: Boolean = true,
    accentColor: Color = NeonBlue,
    labelPrefix: String? = null,
) {
    val dateText = dateIso?.let {
        val formatted = formatEducationalDate(it, showTime)
        if (labelPrefix != null) "$labelPrefix$formatted" else formatted
    } ?: "Tanpa Tenggat"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.08f))
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = dateText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
        }
    }
}

/**
 * HeaderDateWidget — Header date badge widget for top page sections (e.g. "Rabu, 7 Agustus 2026")
 */
@Composable
fun HeaderDateWidget(
    dateText: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .shadow(1.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(NeonBlueBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = NeonBlue,
                    modifier = Modifier.size(14.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = dateText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )
        }
    }
}

/**
 * CustomBackButton — A consistent, theme-reactive circular back button.
 * Automatically adapts to Light and Dark themes with zero hardcoded colors.
 * When [onHero] is true (placed over saturated gradient/banner), applies a subtle adaptive overlay.
 */
@Composable
fun CustomBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onHero: Boolean = false,
    backgroundColor: Color = if (onHero) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color.Transparent
    },
    contentColor: Color = if (onHero) {
        Color.White
    } else {
        TextPrimary
    },
    borderColor: Color = if (onHero) {
        Color.White.copy(alpha = 0.25f)
    } else {
        Color.Transparent
    },
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(36.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (onHero) {
                        Modifier
                            .clip(CircleShape)
                            .background(backgroundColor)
                            .border(0.5.dp, borderColor, CircleShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun formatEducationalDate(iso: String, showTime: Boolean): String {
    return if (showTime) {
        com.schoolos.android.core.common.formatPublishTimestamp(iso)
    } else {
        try {
            val trimmed = iso.trim()
            val zone = java.time.ZoneId.of("Asia/Jakarta")
            val instant = when {
                trimmed.endsWith("Z") || trimmed.contains("+") -> java.time.OffsetDateTime.parse(trimmed).toInstant()
                trimmed.contains("T") -> java.time.LocalDateTime.parse(trimmed.substringBefore(".")).atZone(zone).toInstant()
                else -> java.time.Instant.parse(trimmed)
            }
            val formatter = java.time.format.DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", java.util.Locale("id", "ID"))
            instant.atZone(zone).format(formatter)
        } catch (_: Exception) {
            iso
        }
    }
}

// ─── Empty State — Clean Light Version ──────────────────────────────────────
@Composable
fun EmptyState(
    message: String,
    icon: ImageVector = Icons.Default.Inbox,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(NeonBlueBg)
                .border(1.dp, NeonBlue.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = NeonBlue,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = message,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

// ─── Loading State — MODERN SYNCHRONIZED SKELETON SHIMMER ───────────────────
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    ShimmerScope {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ShimmerHeroHeader()
            ShimmerFilterChips()
            repeat(3) {
                ShimmerCard()
            }
        }
    }
}

// ─── Error State ─────────────────────────────────────────────────────────────
@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val humanizedMessage = remember(message) { message.toHumanReadableError() }
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ErrorBg)
                .border(1.dp, NeonError.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Warning, contentDescription = null,
                modifier = Modifier.size(36.dp), tint = NeonError)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = humanizedMessage,
            fontSize = 14.sp,
            color = NeonError,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            lineHeight = 20.sp,
        )
        if (onRetry != null) {
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonError.copy(alpha = 0.12f),
                    contentColor = NeonError,
                ),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonError.copy(alpha = 0.3f)),
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = NeonError, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Coba Lagi", color = NeonError, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ─── Pull Refresh ─────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubleDotRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val distanceFraction = state.distanceFraction
    val isDark = LocalIsDarkTheme.current
    val dotColor = if (isDark) Color(0xFFA1A1AA) else Color(0xFF8E8E93)
    val textColor = if (isDark) Color(0xFFA1A1AA) else Color(0xFF8E8E93)

    // Infinite spinner rotation & pulse when refreshing
    val infiniteTransition = rememberInfiniteTransition(label = "RefreshDotsTransition")
    val spinRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "SpinRotation",
    )
    val orbitScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "OrbitScale",
    )

    // When pulling: rotate from 0° (horizontal ● ●) to 90° (vertical : ) directly with zero lag
    val currentRotation = if (isRefreshing) spinRotation else (distanceFraction.coerceIn(0f, 1f) * 90f)

    // Alpha & appearance
    val targetAlpha = when {
        isRefreshing -> 1f
        distanceFraction > 0.08f -> ((distanceFraction - 0.08f) / 0.4f).coerceIn(0f, 1f)
        else -> 0f
    }
    val animatedAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = 150),
        label = "IndicatorAlpha",
    )

    // Dynamic text in Indonesian
    val statusText = when {
        isRefreshing -> "Sedang memperbarui..."
        distanceFraction >= 1.0f -> "Lepaskan untuk memperbarui"
        else -> "Tarik ke bawah untuk memperbarui"
    }

    if (animatedAlpha > 0.01f) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 6.dp)
                .graphicsLayer {
                    alpha = animatedAlpha
                },
        ) {
            // Dual Dot Canvas
            Canvas(
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        rotationZ = currentRotation
                    },
            ) {
                val baseSpacing = 5.5.dp.toPx()
                val currentSpacing = if (isRefreshing) baseSpacing * orbitScale else baseSpacing
                val dotRadius = 3.5.dp.toPx()

                // Dot 1 (Left / Orbit 1)
                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = Offset(center.x - currentSpacing, center.y),
                )
                // Dot 2 (Right / Orbit 2)
                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = Offset(center.x + currentSpacing, center.y),
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = statusText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                letterSpacing = (-0.1).sp,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullRefreshContainer(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    includeStatusBarPadding: Boolean = false,
    content: @Composable () -> Unit,
) {
    val state = rememberPullToRefreshState()
    val density = LocalDensity.current

    // Single source of truth: continuously driven by state.distanceFraction (fully managed by PullToRefreshBox)
    // Eliminates jump-to-zero, double bounce, and oscillation artifacts!
    val currentOffsetY = 62.dp * state.distanceFraction.coerceIn(0f, 1.25f)

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            DoubleDotRefreshIndicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .then(if (includeStatusBarPadding) Modifier.statusBarsPadding() else Modifier),
            )
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = with(density) { currentOffsetY.toPx() }
                },
        ) {
            content()
        }
    }
}

// ─── Status Chip ──────────────────────────────────────────────────────────────
@Composable
fun StatusChip(label: String, modifier: Modifier = Modifier) {
    val isDark = LocalIsDarkTheme.current
    val normalized = label.trim().lowercase()

    // Standarisasi Bahasa Indonesia resmi untuk semua status sistem
    val displayLabel = when (normalized) {
        "completed", "selesai"               -> "Selesai"
        "active", "berjalan", "open"         -> "Sedang Berlangsung"
        "scheduled", "terjadwal", "upcoming" -> "Terjadwal"
        "submitted", "terkirim"              -> "Terkirim"
        "graded", "dinilai", "sudah dinilai" -> "Sudah Dinilai"
        "due_soon", "segera"                 -> "Segera Berakhir"
        "present", "hadir"                   -> "Hadir"
        "absent", "alpa"                     -> "Alpa"
        "late", "terlambat"                  -> "Terlambat"
        "excused", "izin"                    -> "Izin"
        "draft", "draf"                      -> "Draf"
        "closed", "nonaktif", "inactive"     -> "Ditutup"
        "belum_ada", "belum ada", "none"     -> "Belum Tercatat"
        else -> label.replace("_", " ").replaceFirstChar { it.uppercase() }
    }

    // Warna dinamis adaptif terhadap Light / Dark Mode tanpa hardcode kontras pekat
    val (bg, border, fg) = when (normalized) {
        "completed", "selesai", "present", "hadir" -> {
            if (isDark) {
                Triple(
                    NeonSuccess.copy(alpha = 0.16f),
                    NeonSuccess.copy(alpha = 0.35f),
                    Color(0xFF34D399),
                )
            } else {
                Triple(
                    Color(0xFFECFDF5),
                    Color(0xFFA7F3D0),
                    Color(0xFF047857),
                )
            }
        }
        "active", "berjalan", "open", "submitted", "terkirim" -> {
            if (isDark) {
                Triple(
                    NeonBlue.copy(alpha = 0.16f),
                    NeonBlue.copy(alpha = 0.35f),
                    Color(0xFF60A5FA),
                )
            } else {
                Triple(
                    Color(0xFFEFF6FF),
                    Color(0xFFBFDBFE),
                    Color(0xFF1D4ED8),
                )
            }
        }
        "graded", "dinilai", "sudah dinilai" -> {
            if (isDark) {
                Triple(
                    StudentNeon.copy(alpha = 0.16f),
                    StudentNeon.copy(alpha = 0.35f),
                    Color(0xFFA78BFA),
                )
            } else {
                Triple(
                    Color(0xFFF5F3FF),
                    Color(0xFFDDD6FE),
                    Color(0xFF6D28D9),
                )
            }
        }
        "due_soon", "segera", "scheduled", "terjadwal", "upcoming", "late", "terlambat" -> {
            if (isDark) {
                Triple(
                    NeonWarning.copy(alpha = 0.16f),
                    NeonWarning.copy(alpha = 0.35f),
                    Color(0xFFFBBF24),
                )
            } else {
                Triple(
                    Color(0xFFFFFBEB),
                    Color(0xFFFDE68A),
                    Color(0xFFB45309),
                )
            }
        }
        "absent", "alpa" -> {
            if (isDark) {
                Triple(
                    NeonError.copy(alpha = 0.16f),
                    NeonError.copy(alpha = 0.35f),
                    Color(0xFFF87171),
                )
            } else {
                Triple(
                    Color(0xFFFEF2F2),
                    Color(0xFFFECACA),
                    Color(0xFFB91C1C),
                )
            }
        }
        "excused", "izin" -> {
            if (isDark) {
                Triple(
                    AccentNeonPurple.copy(alpha = 0.16f),
                    AccentNeonPurple.copy(alpha = 0.35f),
                    Color(0xFFA5B4FC),
                )
            } else {
                Triple(
                    Color(0xFFEEF2FF),
                    Color(0xFFC7D2FE),
                    Color(0xFF4338CA),
                )
            }
        }
        else -> {
            if (isDark) {
                Triple(
                    CosmicDark,
                    GlassBorder,
                    TextSecondary,
                )
            } else {
                Triple(
                    Color(0xFFF1F5F9),
                    Color(0xFFCBD5E1),
                    Color(0xFF475569),
                )
            }
        }
    }

    val dotColor = when (normalized) {
        "completed", "selesai", "present", "hadir" -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
        "active", "berjalan", "open"                -> if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
        "due_soon", "segera", "scheduled", "terjadwal" -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
        "absent", "alpa"                            -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
        else -> null
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .padding(horizontal = 9.dp, vertical = 3.5.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = displayLabel,
                fontSize = 11.sp,
                color = fg,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

// ─── Score Badge ──────────────────────────────────────────────────────────────
@Composable
fun ScoreBadge(score: Int?, maxScore: Int, modifier: Modifier = Modifier) {
    if (score != null) {
        val color = when {
            score >= maxScore * 0.8 -> NeonSuccess
            score >= maxScore * 0.6 -> NeonBlue
            else -> NeonError
        }
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.1f))
                .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text("$score / $maxScore", color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    } else {
        Text("— / $maxScore", color = TextTertiary, fontSize = 12.sp, modifier = modifier)
    }
}

// ─── Role Badge ───────────────────────────────────────────────────────────────
@Composable
fun RoleBadge(role: String, modifier: Modifier = Modifier) {
    val isDark = LocalIsDarkTheme.current
    val r = role.lowercase()
    val (bg, border, fg) = when {
        r.contains("parent") || r.contains("guardian") || r.contains("ortu") || r.contains("wali") -> {
            if (isDark) Triple(ParentContainer, ParentNeon.copy(alpha = 0.35f), ParentNeon)
            else Triple(Color(0xFFFFE4E6), Color(0xFFFECDD3), Color(0xFFBE123C))
        }
        r.contains("teacher") || r.contains("guru") -> {
            if (isDark) Triple(TeacherContainer, TeacherNeon.copy(alpha = 0.35f), TeacherNeon)
            else Triple(Color(0xFFD1FAE5), Color(0xFFA7F3D0), Color(0xFF047857))
        }
        r.contains("student") || r.contains("siswa") -> {
            if (isDark) Triple(StudentContainer, StudentNeon.copy(alpha = 0.35f), StudentNeon)
            else Triple(Color(0xFFEDE9FE), Color(0xFFDDD6FE), Color(0xFF5B21B6))
        }
        r.contains("admin") -> {
            if (isDark) Triple(Color(0xFF1E293B), NeonBlue.copy(alpha = 0.35f), NeonBlue)
            else Triple(Color(0xFFDBEAFE), Color(0xFFBFDBFE), Color(0xFF1D4ED8))
        }
        else -> {
            if (isDark) Triple(GlassBorder, GlassBorder, TextTertiary)
            else Triple(Color(0xFFF1F5F9), Color(0xFFCBD5E1), Color(0xFF64748B))
        }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .padding(horizontal = 11.dp, vertical = 3.5.dp),
    ) {
        Text(
            text = role.replaceFirstChar { it.uppercase() },
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

// ─── Info Card ────────────────────────────────────────────────────────────────
@Composable
fun InfoCard(title: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .shadow(1.dp, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Column {
            Text(title, fontSize = 11.sp, color = TextTertiary, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

// ─── Subject Icon / Gradient ─────────────────────────────────────────────────
@Composable
fun subjectIcon(subject: String): ImageVector = when {
    subject.contains("Matematika", ignoreCase = true)       -> Icons.Default.Calculate
    subject.contains("IPA", ignoreCase = true) ||
    subject.contains("Sains", ignoreCase = true)            -> Icons.Default.Science
    subject.contains("IPS", ignoreCase = true)              -> Icons.Default.Public
    subject.contains("Bahasa Indonesia", ignoreCase = true) -> Icons.Default.MenuBook
    subject.contains("Bahasa Inggris", ignoreCase = true)   -> Icons.Default.School
    subject.contains("PKn", ignoreCase = true)              -> Icons.Default.AccountBalance
    subject.contains("Agama", ignoreCase = true)            -> Icons.Default.Mosque
    subject.contains("Seni", ignoreCase = true)             -> Icons.Default.Palette
    subject.contains("Penjaskes", ignoreCase = true)        -> Icons.Default.SportsBasketball
    subject.contains("Komputer", ignoreCase = true)         -> Icons.Default.Computer
    else                                                    -> Icons.Default.Subject
}

@Composable
fun subjectGradient(subject: String): List<Color> = when {
    subject.contains("Matematika", ignoreCase = true)       -> listOf(StudentNeon, NeonBlue)
    subject.contains("IPA", ignoreCase = true)              -> listOf(NeonBlue, TeacherNeon)
    subject.contains("IPS", ignoreCase = true)              -> listOf(NeonWarning, AccentNeonAmber)
    subject.contains("Bahasa Indonesia", ignoreCase = true) -> listOf(TeacherNeon, NeonBlue)
    subject.contains("Bahasa Inggris", ignoreCase = true)   -> listOf(NeonWarning, ParentNeon)
    else                                                    -> listOf(NeonBlue, StudentNeon)
}

/**
 * Shared flagship Hero Card container matching the Student Home editorial surface:
 * - Light mode: luminous 3-stop soft-tinted white gradient, gentle ambient shadow, 0.8.dp hairline border.
 * - Dark mode: matte obsidian charcoal gradient (`#16171C -> #111114`) so the hero integrates cleanly
 *   with `#000000` OLED background and `#111113` content cards without looking like an odd navy block.
 */
@Composable
fun ExecutiveHeroSurface(
    modifier: Modifier = Modifier,
    accentColor: Color = if (LocalIsDarkTheme.current) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
    lightGradientColors: List<Color> = listOf(Color(0xFFFFFFFF), Color(0xFFF1F6FF), Color(0xFFE3ECFF)),
    lightBorderColor: Color = Color(0xFFDCE8FF),
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val bgBrush = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF16171C), Color(0xFF111114)))
    } else {
        Brush.linearGradient(lightGradientColors)
    }
    val borderColor = if (isDark) Color(0xFF24262E) else lightBorderColor
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 0.dp else 12.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.08f),
                spotColor = accentColor.copy(alpha = 0.14f),
            )
            .clip(shape)
            .background(bgBrush)
            .border(0.8.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = accentColor.copy(alpha = if (isDark) 0.055f else 0.06f),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 0.92f, size.height * 0.14f),
            )
            drawCircle(
                color = accentColor.copy(alpha = if (isDark) 0.025f else 0.04f),
                radius = size.minDimension * 0.30f,
                center = Offset(size.width * 0.78f, size.height * 0.04f),
            )
        }
        content()
    }
}

/**
 * Shared editorial section header matching the Home screen hierarchy.
 */
@Composable
fun ExecutiveSectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    accentColor: Color = if (LocalIsDarkTheme.current) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = if (subtitle != null) Alignment.Top else Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = (-0.2).sp,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp,
                )
            }
        }
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionText,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}
