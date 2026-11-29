package com.schoolos.android.core.designsystem

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val SHIMMER_CYCLE_MS = 1400L
private const val SHIMMER_CYCLE_NS = SHIMMER_CYCLE_MS * 1_000_000L
private val ShimmerSweepEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1.0f)

/**
 * Shared screen-level shimmer phase (0f..1f) so all skeleton blocks in a screen
 * sweep together in one unified continuous wave with a single frame clock.
 */
val LocalShimmerProgress = compositionLocalOf<State<Float>?> { null }

private class ShimmerOriginHolder {
    var offset: Offset = Offset.Zero
}

private fun shimmerColorStops(isDark: Boolean): Array<Pair<Float, Color>> = if (isDark) {
    // True OLED Matte Obsidian & Zinc palette (aligned with Theme.kt #000000 / #111113 surfaces)
    arrayOf(
        0.00f to Color(0xFF1A1A1F),
        0.26f to Color(0xFF1A1A1F),
        0.42f to Color(0xFF25252D),
        0.50f to Color(0xFF34343F),
        0.58f to Color(0xFF25252D),
        0.74f to Color(0xFF1A1A1F),
        1.00f to Color(0xFF1A1A1F),
    )
} else {
    // Crisp Apple/Linear Frosted Slate palette (aligned with #F8FAFC / #FFFFFF surfaces)
    arrayOf(
        0.00f to Color(0xFFE6ECF2),
        0.26f to Color(0xFFE6ECF2),
        0.42f to Color(0xFFF1F5F9),
        0.50f to Color(0xFFFFFFFF),
        0.58f to Color(0xFFF1F5F9),
        0.74f to Color(0xFFE6ECF2),
        1.00f to Color(0xFFE6ECF2),
    )
}

@Composable
private fun rememberSynchronizedShimmerProgress(): State<Float> {
    val existing = LocalShimmerProgress.current
    if (existing != null) return existing

    val isInspection = LocalInspectionMode.current
    val progress = remember { mutableFloatStateOf(if (isInspection) 0.38f else 0f) }
    if (!isInspection) {
        LaunchedEffect(Unit) {
            while (true) {
                withFrameNanos { frameNanos ->
                    val raw = ((frameNanos % SHIMMER_CYCLE_NS).toDouble() / SHIMMER_CYCLE_NS.toDouble()).toFloat()
                    progress.floatValue = ShimmerSweepEasing.transform(raw)
                }
            }
        }
    }
    return progress
}

/**
 * Provides a single VSync-locked shimmer phase to all descendant [ShimmerBox] / [shimmerEffect] nodes.
 */
@Composable
fun ShimmerScope(
    content: @Composable () -> Unit,
) {
    if (LocalShimmerProgress.current != null) {
        content()
        return
    }
    val progress = rememberSynchronizedShimmerProgress()
    CompositionLocalProvider(LocalShimmerProgress provides progress) {
        content()
    }
}

/**
 * Zero-recomposition GPU draw-phase shimmer modifier.
 * Every placeholder using this modifier shares one continuous 20-degree diagonal light sweep
 * across screen coordinates in both Dark (OLED Obsidian) and Light (Slate) themes.
 */
@Composable
fun Modifier.shimmerEffect(
    shape: Shape = RoundedCornerShape(8.dp),
    showShimmer: Boolean = true,
): Modifier {
    if (!showShimmer) return this
    val isDark = LocalIsDarkTheme.current
    val progress = rememberSynchronizedShimmerProgress()
    val originHolder = remember { ShimmerOriginHolder() }
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenWidthPx = remember(config.screenWidthDp, density) { with(density) { config.screenWidthDp.dp.toPx() } }
    val screenHeightPx = remember(config.screenHeightDp, density) { with(density) { config.screenHeightDp.dp.toPx() } }
    val bandWidthPx = remember(density) { with(density) { 210.dp.toPx() } }
    val colorStops = remember(isDark) { shimmerColorStops(isDark) }

    return this
        .onGloballyPositioned { coords ->
            originHolder.offset = coords.positionInRoot()
        }
        .clip(shape)
        .drawBehind {
            val totalSweep = screenWidthPx + screenHeightPx * 0.36f + bandWidthPx * 2f
            val translate = -bandWidthPx + progress.value * totalSweep
            val origin = originHolder.offset
            val start = Offset(translate, translate * 0.36f) - origin
            val end = Offset(translate + bandWidthPx, (translate + bandWidthPx) * 0.36f) - origin
            drawRect(
                brush = Brush.linearGradient(
                    *colorStops,
                    start = start,
                    end = end,
                )
            )
        }
}

/**
 * High-performance Luminous Shimmer Brush (retained for backward compatibility with direct Brush callers).
 */
@Composable
fun ShimmerBrush(
    targetValue: Float? = null,
    showShimmer: Boolean = true,
    origin: Offset = Offset.Zero,
): Brush {
    if (!showShimmer) return Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))

    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val bandWidthPx = remember(density) { with(density) { 210.dp.toPx() } }
    val screenWidthPx = remember(config.screenWidthDp, density) { with(density) { config.screenWidthDp.dp.toPx() } }
    val screenHeightPx = remember(config.screenHeightDp, density) { with(density) { config.screenHeightDp.dp.toPx() } }
    val endValue = targetValue ?: (screenWidthPx + screenHeightPx * 0.36f + bandWidthPx)
    val progress = rememberSynchronizedShimmerProgress()
    val translateAnim = -bandWidthPx + progress.value * (endValue + bandWidthPx)

    val isDark = LocalIsDarkTheme.current
    val colorStops = remember(isDark) { shimmerColorStops(isDark) }
    val start = Offset(translateAnim, translateAnim * 0.36f) - origin
    val end = Offset(translateAnim + bandWidthPx, (translateAnim + bandWidthPx) * 0.36f) - origin
    return Brush.linearGradient(*colorStops, start = start, end = end)
}

/**
 * Standard placeholder block rendered with zero-recomposition [shimmerEffect].
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
) {
    Box(modifier = modifier.shimmerEffect(shape = shape))
}

@Composable
private fun SkeletonSurfaceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ModernCardBg)
            .border(1.dp, borderColor ?: ModernCardBorder, shape)
            .padding(padding),
        content = content,
    )
}

/**
 * Authentic card skeleton matching redesigned Assignment, Quiz, Material & Notification list cards.
 */
@Composable
fun ShimmerCard(
    modifier: Modifier = Modifier,
) {
    ShimmerScope {
        SkeletonSurfaceCard(
            modifier = modifier,
            cornerRadius = 18.dp,
            padding = 16.dp,
        ) {
            // Top Row: Subject label + Status/Points pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerBox(modifier = Modifier.width(104.dp).height(12.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.width(62.dp).height(18.dp), shape = RoundedCornerShape(9.dp))
            }

            Spacer(Modifier.height(12.dp))

            // Middle Row: Rounded Thumbnail / Icon + 2-line Title & Meta subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerBox(modifier = Modifier.width(84.dp).height(60.dp), shape = RoundedCornerShape(12.dp))
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.90f).height(14.dp), shape = RoundedCornerShape(4.dp))
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.62f).height(14.dp), shape = RoundedCornerShape(4.dp))
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.48f).height(10.dp), shape = RoundedCornerShape(4.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            // Bottom Row: Meta info + Action CTA pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    ShimmerBox(modifier = Modifier.width(88.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
                    ShimmerBox(modifier = Modifier.width(64.dp).height(9.dp), shape = RoundedCornerShape(3.dp))
                }
                ShimmerBox(modifier = Modifier.width(96.dp).height(30.dp), shape = RoundedCornerShape(10.dp))
            }
        }
    }
}

/**
 * Refined Hero Progress Header skeleton matching redesigned Tugas, Modul, Nilai & Karakter screens.
 */
@Composable
fun ShimmerHeroHeader(
    modifier: Modifier = Modifier,
) {
    ShimmerScope {
        SkeletonSurfaceCard(
            modifier = modifier,
            cornerRadius = 20.dp,
            padding = 16.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerBox(modifier = Modifier.width(136.dp).height(15.dp), shape = RoundedCornerShape(5.dp))
                ShimmerBox(modifier = Modifier.width(74.dp).height(14.dp), shape = RoundedCornerShape(6.dp))
            }
            Spacer(Modifier.height(10.dp))
            ShimmerBox(modifier = Modifier.fillMaxWidth(0.46f).height(12.dp), shape = RoundedCornerShape(4.dp))
            Spacer(Modifier.height(12.dp))
            ShimmerBox(modifier = Modifier.fillMaxWidth().height(7.dp), shape = RoundedCornerShape(4.dp))
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ShimmerBox(modifier = Modifier.width(82.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.width(68.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.width(72.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
            }
        }
    }
}

/**
 * Role selector for [HomeShimmerSkeleton] so each role's loading state matches its real layout
 * without visual layout shift (CLS).
 */
enum class HomeSkeletonRole {
    STUDENT,
    TEACHER,
    PRINCIPAL,
    PARENT,
}

/**
 * Role-accurate Shimmer Skeleton for HomeScreen initial loading state across all 4 roles
 * (Student, Teacher/Tutor, Principal/Kepsek, Parent/Wali).
 */
@Composable
fun HomeShimmerSkeleton(
    modifier: Modifier = Modifier,
    role: HomeSkeletonRole = HomeSkeletonRole.STUDENT,
) {
    val isDark = LocalIsDarkTheme.current
    val heroTintBorder = when (role) {
        HomeSkeletonRole.TEACHER, HomeSkeletonRole.PRINCIPAL ->
            if (isDark) Color(0xFF10B981).copy(alpha = 0.20f) else Color(0xFFA7F3D0)
        HomeSkeletonRole.PARENT ->
            if (isDark) Color(0xFFF43F5E).copy(alpha = 0.22f) else Color(0xFFFECDD3)
        HomeSkeletonRole.STUDENT ->
            if (isDark) Color(0xFF3B82F6).copy(alpha = 0.20f) else Color(0xFFBFDBFE)
    }

    ShimmerScope {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(CosmicBlack)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Unified Top Bar (Matches HomeScreen: 40dp Circle Logo + School/Role + 2x 40dp Circle Icons)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    ShimmerBox(modifier = Modifier.size(40.dp), shape = CircleShape)
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        ShimmerBox(modifier = Modifier.width(138.dp).height(13.dp), shape = RoundedCornerShape(4.dp))
                        ShimmerBox(modifier = Modifier.width(108.dp).height(10.dp), shape = RoundedCornerShape(4.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShimmerBox(modifier = Modifier.size(40.dp), shape = CircleShape)
                    ShimmerBox(modifier = Modifier.size(40.dp), shape = CircleShape)
                }
            }

            when (role) {
                HomeSkeletonRole.TEACHER -> TeacherHomeSkeletonBody(heroTintBorder)
                HomeSkeletonRole.PRINCIPAL -> PrincipalHomeSkeletonBody(heroTintBorder)
                HomeSkeletonRole.PARENT -> ParentHomeSkeletonBody(heroTintBorder)
                HomeSkeletonRole.STUDENT -> StudentHomeSkeletonBody(heroTintBorder)
            }
        }
    }
}

@Composable
private fun ColumnScope.PortalQuickDockSkeleton() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        repeat(4) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(ModernCardBg)
                        .border(1.dp, ModernCardBorder, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    ShimmerBox(modifier = Modifier.size(30.dp), shape = RoundedCornerShape(9.dp))
                }
                ShimmerBox(modifier = Modifier.width(52.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.width(42.dp).height(9.dp), shape = RoundedCornerShape(3.dp))
            }
        }
    }
}

@Composable
private fun ColumnScope.HeroGreetingCardSkeleton(borderColor: Color) {
    SkeletonSurfaceCard(
        cornerRadius = 22.dp,
        borderColor = borderColor,
        padding = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.width(106.dp).height(22.dp), shape = RoundedCornerShape(11.dp))
            ShimmerBox(modifier = Modifier.width(86.dp).height(13.dp), shape = RoundedCornerShape(4.dp))
        }
        Spacer(Modifier.height(16.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.62f).height(22.dp), shape = RoundedCornerShape(6.dp))
        Spacer(Modifier.height(7.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.36f).height(22.dp), shape = RoundedCornerShape(6.dp))
        Spacer(Modifier.height(12.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.92f).height(12.dp), shape = RoundedCornerShape(4.dp))
        Spacer(Modifier.height(6.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.65f).height(12.dp), shape = RoundedCornerShape(4.dp))
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ShimmerBox(modifier = Modifier.width(126.dp).height(30.dp), shape = RoundedCornerShape(15.dp))
            ShimmerBox(modifier = Modifier.width(114.dp).height(30.dp), shape = RoundedCornerShape(15.dp))
        }
    }
}

@Composable
private fun ColumnScope.SectionHeaderSkeleton() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            ShimmerBox(modifier = Modifier.width(152.dp).height(15.dp), shape = RoundedCornerShape(4.dp))
            ShimmerBox(modifier = Modifier.width(96.dp).height(10.dp), shape = RoundedCornerShape(4.dp))
        }
        ShimmerBox(modifier = Modifier.width(68.dp).height(13.dp), shape = RoundedCornerShape(4.dp))
    }
}

@Composable
private fun ColumnScope.StudentHomeSkeletonBody(heroBorder: Color) {
    HeroGreetingCardSkeleton(heroBorder)
    PortalQuickDockSkeleton()

    // Jadwal Hari Ini (positioned above Lanjutkan Membaca)
    SectionHeaderSkeleton()
    SkeletonSurfaceCard(cornerRadius = 18.dp, padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.width(46.dp).height(46.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.70f).height(14.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.48f).height(11.dp), shape = RoundedCornerShape(4.dp))
            }
            ShimmerBox(modifier = Modifier.width(56.dp).height(22.dp), shape = RoundedCornerShape(11.dp))
        }
    }

    // Lanjutkan Membaca card
    SectionHeaderSkeleton()
    SkeletonSurfaceCard(cornerRadius = 18.dp, padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.width(88.dp).height(62.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.84f).height(13.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.55f).height(11.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth().height(6.dp), shape = RoundedCornerShape(3.dp))
            }
        }
    }

    // Performa Akademik & Aktivitas Belajar
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SkeletonSurfaceCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp, padding = 14.dp) {
            ShimmerBox(modifier = Modifier.width(84.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
            Spacer(Modifier.height(10.dp))
            ShimmerBox(modifier = Modifier.width(64.dp).height(24.dp), shape = RoundedCornerShape(6.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(modifier = Modifier.fillMaxWidth().height(5.dp), shape = RoundedCornerShape(3.dp))
        }
        SkeletonSurfaceCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp, padding = 14.dp) {
            ShimmerBox(modifier = Modifier.width(92.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
            Spacer(Modifier.height(10.dp))
            ShimmerBox(modifier = Modifier.width(58.dp).height(24.dp), shape = RoundedCornerShape(6.dp))
            Spacer(Modifier.height(8.dp))
            ShimmerBox(modifier = Modifier.fillMaxWidth().height(5.dp), shape = RoundedCornerShape(3.dp))
        }
    }
}

@Composable
private fun ColumnScope.TeacherHomeSkeletonBody(heroBorder: Color) {
    HeroGreetingCardSkeleton(heroBorder)
    PortalQuickDockSkeleton()

    // 2-Column Quick Create Row (Buat Materi | Buat Tugas)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(2) {
            SkeletonSurfaceCard(modifier = Modifier.weight(1f), cornerRadius = 16.dp, padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShimmerBox(modifier = Modifier.size(38.dp), shape = RoundedCornerShape(11.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.85f).height(12.dp), shape = RoundedCornerShape(4.dp))
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.65f).height(9.dp), shape = RoundedCornerShape(3.dp))
                    }
                }
            }
        }
    }

    // Warning Banner (Jawaban Siap Dinilai — above Jadwal Hari Ini)
    SkeletonSurfaceCard(cornerRadius = 18.dp, padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.68f).height(13.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.92f).height(10.dp), shape = RoundedCornerShape(4.dp))
            }
            Spacer(Modifier.width(8.dp))
            ShimmerBox(modifier = Modifier.width(64.dp).height(28.dp), shape = RoundedCornerShape(14.dp))
        }
    }

    // Jadwal Mengajar Hari Ini
    SectionHeaderSkeleton()
    SkeletonSurfaceCard(cornerRadius = 16.dp, padding = 16.dp) {
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.66f).height(13.dp), shape = RoundedCornerShape(4.dp))
    }

    // Rombel & KBM Diampu
    SectionHeaderSkeleton()
    SkeletonSurfaceCard(cornerRadius = 18.dp, padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.size(42.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.58f).height(14.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.42f).height(10.dp), shape = RoundedCornerShape(4.dp))
            }
            ShimmerBox(modifier = Modifier.width(56.dp).height(22.dp), shape = RoundedCornerShape(8.dp))
        }
    }
}

@Composable
private fun ColumnScope.PrincipalHomeSkeletonBody(heroBorder: Color) {
    HeroGreetingCardSkeleton(heroBorder)
    PortalQuickDockSkeleton()

    // Executive Health KPI Grid (2x2)
    SectionHeaderSkeleton()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(2) {
            SkeletonSurfaceCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp, padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShimmerBox(modifier = Modifier.size(32.dp), shape = RoundedCornerShape(10.dp))
                    ShimmerBox(modifier = Modifier.width(44.dp).height(16.dp), shape = RoundedCornerShape(8.dp))
                }
                Spacer(Modifier.height(12.dp))
                ShimmerBox(modifier = Modifier.width(72.dp).height(22.dp), shape = RoundedCornerShape(6.dp))
                Spacer(Modifier.height(6.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.75f).height(11.dp), shape = RoundedCornerShape(4.dp))
            }
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(2) {
            SkeletonSurfaceCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp, padding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShimmerBox(modifier = Modifier.size(32.dp), shape = RoundedCornerShape(10.dp))
                    ShimmerBox(modifier = Modifier.width(44.dp).height(16.dp), shape = RoundedCornerShape(8.dp))
                }
                Spacer(Modifier.height(12.dp))
                ShimmerBox(modifier = Modifier.width(64.dp).height(22.dp), shape = RoundedCornerShape(6.dp))
                Spacer(Modifier.height(6.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.80f).height(11.dp), shape = RoundedCornerShape(4.dp))
            }
        }
    }

    // Supervisi GTK / Early Warning Summary Card
    SectionHeaderSkeleton()
    ShimmerCard()
}

@Composable
private fun ColumnScope.ParentHomeSkeletonBody(heroBorder: Color) {
    // Child Presence Spotlight Card
    SkeletonSurfaceCard(
        cornerRadius = 18.dp,
        borderColor = heroBorder,
        padding = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.size(52.dp), shape = CircleShape)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.68f).height(16.dp), shape = RoundedCornerShape(5.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(12.dp), shape = RoundedCornerShape(4.dp))
                ShimmerBox(modifier = Modifier.width(92.dp).height(20.dp), shape = RoundedCornerShape(10.dp))
            }
        }
    }

    // Attendance Ring & Stat Pills Card
    SkeletonSurfaceCard(cornerRadius = 18.dp, padding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(modifier = Modifier.size(72.dp), shape = CircleShape)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.65f).height(14.dp), shape = RoundedCornerShape(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        ShimmerBox(modifier = Modifier.weight(1f).height(34.dp), shape = RoundedCornerShape(10.dp))
                    }
                }
            }
        }
    }

    PortalQuickDockSkeleton()
    SectionHeaderSkeleton()
    ShimmerCard()
}

/**
 * Executive Supervision & GTK Performance skeleton (Principal / Kepsek role).
 */
@Composable
fun SupervisionShimmerSkeleton(
    modifier: Modifier = Modifier,
) {
    ShimmerScope {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ShimmerHeroHeader()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(3) {
                    SkeletonSurfaceCard(modifier = Modifier.weight(1f), cornerRadius = 16.dp, padding = 12.dp) {
                        ShimmerBox(modifier = Modifier.width(38.dp).height(18.dp), shape = RoundedCornerShape(5.dp))
                        Spacer(Modifier.height(6.dp))
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.8f).height(10.dp), shape = RoundedCornerShape(3.dp))
                    }
                }
            }
            ShimmerFilterChips(count = 3)
            repeat(3) {
                SkeletonSurfaceCard(cornerRadius = 18.dp, padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ShimmerBox(modifier = Modifier.size(44.dp), shape = CircleShape)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ShimmerBox(modifier = Modifier.fillMaxWidth(0.65f).height(14.dp), shape = RoundedCornerShape(4.dp))
                            ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(11.dp), shape = RoundedCornerShape(4.dp))
                        }
                        ShimmerBox(modifier = Modifier.width(56.dp).height(24.dp), shape = RoundedCornerShape(10.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    ShimmerBox(modifier = Modifier.fillMaxWidth().height(6.dp), shape = RoundedCornerShape(3.dp))
                }
            }
        }
    }
}

/**
 * Official Profile, GTK Data & Student Dossier skeleton (All roles).
 */
@Composable
fun ProfileShimmerSkeleton(
    modifier: Modifier = Modifier,
) {
    ShimmerScope {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Identity Avatar Banner
            SkeletonSurfaceCard(cornerRadius = 20.dp, padding = 18.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShimmerBox(modifier = Modifier.size(64.dp), shape = CircleShape)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.72f).height(16.dp), shape = RoundedCornerShape(5.dp))
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.48f).height(12.dp), shape = RoundedCornerShape(4.dp))
                        ShimmerBox(modifier = Modifier.width(96.dp).height(22.dp), shape = RoundedCornerShape(11.dp))
                    }
                }
            }

            // Two Biodata Section Cards
            repeat(2) {
                SkeletonSurfaceCard(cornerRadius = 18.dp, padding = 16.dp) {
                    ShimmerBox(modifier = Modifier.width(140.dp).height(14.dp), shape = RoundedCornerShape(4.dp))
                    Spacer(Modifier.height(14.dp))
                    repeat(4) { rowIdx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ShimmerBox(modifier = Modifier.width(96.dp).height(11.dp), shape = RoundedCornerShape(4.dp))
                            ShimmerBox(
                                modifier = Modifier
                                    .width(if (rowIdx % 2 == 0) 142.dp else 116.dp)
                                    .height(12.dp),
                                shape = RoundedCornerShape(4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Filter Chip Row skeleton.
 */
@Composable
fun ShimmerFilterChips(
    count: Int = 4,
    modifier: Modifier = Modifier,
) {
    ShimmerScope {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val widths = listOf(72.dp, 64.dp, 84.dp, 74.dp)
            repeat(count) { index ->
                val width = widths[index % widths.size]
                ShimmerBox(
                    modifier = Modifier.width(width).height(34.dp),
                    shape = RoundedCornerShape(20.dp),
                )
            }
        }
    }
}

@Composable
fun ShimmerList(
    count: Int = 4,
    modifier: Modifier = Modifier,
) {
    ShimmerScope {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(count) {
                ShimmerCard()
            }
        }
    }
}
