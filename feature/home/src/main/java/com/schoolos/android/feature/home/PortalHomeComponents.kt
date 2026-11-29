package com.schoolos.android.feature.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolos.android.core.R as CoreR
import com.schoolos.android.core.common.formatPublishTimestamp
import com.schoolos.android.core.designsystem.ExecutiveHeroSurface
import com.schoolos.android.core.designsystem.LocalIsDarkTheme
import com.schoolos.android.core.designsystem.NeonError
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.core.designsystem.StudentNeon
import com.schoolos.android.core.designsystem.TeacherNeon
import com.schoolos.android.domain.model.Assignment
import com.schoolos.android.domain.model.LearningSession
import com.schoolos.android.domain.model.Notification
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Shared Quick Action descriptor matching StudentQuickActionsRow geometry (`60.dp x 60.dp`).
 */
@Immutable
internal data class PortalQuickAction(
    val label: String,
    val sub: String,
    @DrawableRes val iconRes: Int,
    val accent: Color,
    val onClick: () -> Unit,
)

/**
 * Shared theme-aware staff tokens matching Student Home & Habits/GradeDetail aesthetic.
 */
internal object PortalPalette {
    @Composable
    fun cardBg(): Color = if (LocalIsDarkTheme.current) Color(0xFF111113) else Color.White

    @Composable
    fun cardBorder(): Color = if (LocalIsDarkTheme.current) Color(0xFF1F1F23) else Color(0xFFE2E8F0)

    @Composable
    fun innerBg(): Color = if (LocalIsDarkTheme.current) Color(0xFF161618) else Color(0xFFF8FAFC)

    @Composable
    fun innerBorder(): Color = if (LocalIsDarkTheme.current) Color(0xFF27272A) else Color(0xFFE2E8F0)

    @Composable
    fun textPrimary(): Color = if (LocalIsDarkTheme.current) Color(0xFFF8FAFC) else Color(0xFF0F172A)

    @Composable
    fun textSecondary(): Color = if (LocalIsDarkTheme.current) Color(0xFF94A3B8) else Color(0xFF64748B)

    @Composable
    fun textTertiary(): Color = if (LocalIsDarkTheme.current) Color(0xFF71717A) else Color(0xFF94A3B8)

    @Composable
    fun staffAccent(): Color = TeacherNeon

    @Composable
    fun skyAccent(): Color = if (LocalIsDarkTheme.current) Color(0xFF38BDF8) else Color(0xFF0284C7)

    @Composable
    fun indigoAccent(): Color = if (LocalIsDarkTheme.current) Color(0xFFA78BFA) else Color(0xFF7C3AED)

    @Composable
    fun amberAccent(): Color = if (LocalIsDarkTheme.current) Color(0xFFFBBF24) else Color(0xFFD97706)
}

/**
 * Flagship Hero Greeting Banner for Principal (Kepsek) and Teacher (Guru/Tutor),
 * sharing exact editorial geometry with StudentHeroBannerCard (`24.dp` surface, ambient circles,
 * white/obsidian dot-badge pill, clean contextual two-line greeting, and two action pills).
 */
@Composable
internal fun StaffHeroBannerCard(
    displayName: String,
    fallbackName: String,
    roleBadgeLabel: String,
    contextIdentifier: String?,
    subtitle: String,
    primaryPillLabel: String,
    primaryPillAccent: Color,
    onPrimaryPillClick: () -> Unit,
    secondaryPillLabel: String,
    secondaryPillAccent: Color = PortalPalette.staffAccent(),
    onSecondaryPillClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val accent = PortalPalette.staffAccent()
    val textPrimary = PortalPalette.textPrimary()
    val textSecondary = PortalPalette.textSecondary()

    val hour = remember {
        try { LocalTime.now().hour } catch (_: Throwable) { 12 }
    }
    val timeGreeting = when (hour) {
        in 4..10 -> "Selamat pagi,"
        in 11..14 -> "Selamat siang,"
        in 15..18 -> "Selamat sore,"
        else -> "Selamat malam,"
    }

    val cleanName = displayName.trim().ifBlank { fallbackName }
    val highlightName = if (cleanName.equals("Kepala Sekolah", ignoreCase = true)) {
        "Kepala Sekolah"
    } else {
        cleanName.split(" ")
            .firstOrNull { it.isNotBlank() }
            ?.lowercase()
            ?.replaceFirstChar { it.uppercase() }
            ?: fallbackName
    }

    ExecutiveHeroSurface(
        modifier = Modifier.fillMaxWidth(),
        accentColor = accent,
        lightGradientColors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFF0FDF4),
            Color(0xFFDCFCE7),
        ),
        lightBorderColor = Color(0xFFBBF7D0),
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top badge + Institution/Context Identifier
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF1B1D24) else Color.White,
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) Color(0xFF2A2D37) else Color(0xFFBBF7D0),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accent),
                        )
                        Text(
                            text = roleBadgeLabel.uppercase(),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            letterSpacing = 0.4.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (!contextIdentifier.isNullOrBlank()) {
                    Text(
                        text = contextIdentifier,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }

            // Two-line Editorial Greeting
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = buildAnnotatedString {
                        append("$timeGreeting\n")
                        withStyle(SpanStyle(color = accent)) {
                            append("$highlightName.")
                        }
                    },
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    letterSpacing = (-0.5).sp,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = textSecondary,
                )
            }

            // Bottom Action Pills (clip + clickable avoids Material3 48dp touch-box vertical bloat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPrimaryPillClick),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) primaryPillAccent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) primaryPillAccent.copy(alpha = 0.28f) else primaryPillAccent.copy(alpha = 0.28f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(primaryPillAccent),
                        )
                        Text(
                            text = primaryPillLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) primaryPillAccent else primaryPillAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSecondaryPillClick),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) secondaryPillAccent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) secondaryPillAccent.copy(alpha = 0.30f) else secondaryPillAccent.copy(alpha = 0.26f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = secondaryPillLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryPillAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = secondaryPillAccent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4-item compact squircle shortcut bar matching StudentQuickActionsRow edge-to-edge geometry.
 */
@Composable
internal fun PortalQuickActionsRow(
    actions: List<PortalQuickAction>,
) {
    val isDark = LocalIsDarkTheme.current
    val tileBg = if (isDark) Color(0xFF141519) else Color.White
    val tileBorder = if (isDark) Color(0xFF23252C) else Color(0xFFE2E8F0)
    val textPrimary = PortalPalette.textPrimary()
    val textSecondary = PortalPalette.textSecondary()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        actions.forEach { action ->
            Column(
                modifier = Modifier
                    .width(60.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = action.onClick,
                    )
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .shadow(
                            elevation = if (isDark) 0.dp else 8.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = action.accent.copy(alpha = 0.14f),
                            spotColor = action.accent.copy(alpha = 0.22f),
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(tileBg)
                        .border(0.8.dp, tileBorder, RoundedCornerShape(18.dp))
                        .clickable(onClick = action.onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(action.accent.copy(alpha = if (isDark) 0.16f else 0.11f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = action.iconRes),
                            contentDescription = action.label,
                            tint = action.accent,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.requiredWidth(82.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = action.label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        letterSpacing = (-0.25).sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = action.sub,
                        fontSize = 10.sp,
                        color = textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Clean dual/triple compact command tile replacing noisy full-width banner cards.
 */
@Composable
internal fun StaffCommandTile(
    title: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector? = null,
    @DrawableRes customImageRes: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(1.dp, PortalPalette.cardBorder()),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (customImageRes != null) {
                Image(
                    painter = painterResource(id = customImageRes),
                    contentDescription = title,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.dp, accent.copy(alpha = 0.35f), CircleShape),
                    contentScale = ContentScale.Crop,
                )
            } else if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = if (isDark) 0.16f else 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PortalPalette.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = PortalPalette.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = PortalPalette.textTertiary(),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/**
 * Clean 3-column inner stat tile for supervision/class summaries.
 */
@Composable
internal fun StaffMetricTile(
    label: String,
    value: String,
    valueColor: Color = PortalPalette.textPrimary(),
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = PortalPalette.innerBg(),
        border = BorderStroke(0.8.dp, PortalPalette.innerBorder()),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = PortalPalette.textSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Unified compact schedule list card (`18.dp` radius, hairline border, editorial timeline rows).
 */
@Composable
internal fun StaffTodayScheduleCard(
    todaySessions: List<LearningSession>,
    emptyMessage: String,
    accentColor: Color = PortalPalette.staffAccent(),
    subtitleBuilder: (LearningSession) -> String,
    onSessionClick: (String) -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val textPrimary = PortalPalette.textPrimary()
    val textSecondary = PortalPalette.textSecondary()
    val dividerColor = PortalPalette.cardBorder()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(1.dp, PortalPalette.cardBorder()),
        shadowElevation = 0.dp,
    ) {
        if (todaySessions.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(PortalPalette.textTertiary()),
                )
                Text(
                    text = emptyMessage,
                    fontSize = 12.5.sp,
                    color = textSecondary,
                )
            }
        } else {
            val previewSessions = todaySessions.take(3)
            Column(modifier = Modifier.fillMaxWidth()) {
                previewSessions.forEachIndexed { index, session ->
                    val subjectTitle = session.subjectName?.takeIf { it.isNotBlank() }
                        ?: session.notes?.substringBefore(" • ")?.takeIf { it.isNotBlank() }
                        ?: "Sesi Pembelajaran"
                    val timeStr = formatStaffSessionHour(session.scheduledAt ?: session.startedAt) ?: "Terjadwal"
                    val isLive = session.status.equals("live", ignoreCase = true) ||
                        session.status.equals("in_progress", ignoreCase = true) ||
                        session.status.equals("active", ignoreCase = true)
                    val isEnded = session.status.equals("completed", ignoreCase = true) ||
                        session.status.equals("ended", ignoreCase = true)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSessionClick(session.id) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.width(48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = timeStr,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLive) accentColor else textPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = if (timeStr.contains(":")) "WIB" else "",
                                fontSize = 9.5.sp,
                                color = textSecondary,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(
                                    when {
                                        isLive -> accentColor
                                        isEnded -> PortalPalette.textTertiary().copy(alpha = 0.5f)
                                        else -> accentColor.copy(alpha = 0.35f)
                                    }
                                ),
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = subjectTitle,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = subtitleBuilder(session),
                                fontSize = 11.5.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (isLive) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accentColor.copy(alpha = if (isDark) 0.16f else 0.10f),
                            ) {
                                Text(
                                    text = "LIVE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = PortalPalette.textTertiary(),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    if (index < previewSessions.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = dividerColor,
                            thickness = 0.8.dp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean `18.dp` Grading Ready notification banner shared between Principal & Teacher Home.
 */
@Composable
internal fun UnifiedGradingWarningCard(
    readyAssignments: List<Assignment>,
    isPrincipal: Boolean,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF1A140B) else Color(0xFFFFFBEB)
    val borderColor = NeonWarning.copy(alpha = if (isDark) 0.45f else 0.55f)
    val totalTasks = readyAssignments.size
    val totalUngraded = readyAssignments.sumOf { it.effectiveUngradedCount.coerceAtLeast(1) }
    val pastDueCount = readyAssignments.count { it.isExpiredOrClosed }
    val topTitle = readyAssignments.firstOrNull()?.title?.ifBlank { "Tugas Siswa" } ?: "Tugas Siswa"

    val title = if (isPrincipal) {
        "Supervisi: $totalTasks Tugas Siap Dinilai"
    } else {
        "$totalUngraded Jawaban Siap Dinilai"
    }
    val subtitle = when {
        isPrincipal && pastDueCount > 0 ->
            "$pastDueCount tugas melewati tenggat (mis. \"$topTitle\") belum dinilai."
        isPrincipal ->
            "$totalUngraded pengumpulan siswa pada $totalTasks tugas menunggu koreksi tutor."
        pastDueCount > 0 ->
            "$pastDueCount tugas melewati tenggat (mis. \"$topTitle\"). Segera periksa nilai."
        else ->
            "$totalTasks tugas memiliki jawaban siswa yang siap dikoreksi sekarang."
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(NeonWarning.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = NeonWarning,
                    modifier = Modifier.size(19.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PortalPalette.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = PortalPalette.textSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                shape = RoundedCornerShape(9.dp),
                color = NeonWarning.copy(alpha = 0.16f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = if (isPrincipal) "Pantau" else "Nilai",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonWarning,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NeonWarning,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
    }
}

private fun formatStaffSessionHour(isoOrClock: String?): String? {
    if (isoOrClock.isNullOrBlank()) return null
    val trimmed = isoOrClock.trim()
    if (Regex("""^\d{2}:\d{2}""").containsMatchIn(trimmed)) {
        return trimmed.take(5)
    }
    return try {
        val instant = Instant.parse(trimmed)
        val zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("Asia/Jakarta"))
        "%02d:%02d".format(zdt.hour, zdt.minute)
    } catch (_: Throwable) {
        null
    }
}

internal data class AssignmentCardStatusMeta(
    val label: String,
    val color: Color,
    val dueLine: String,
    val isAttentionRequired: Boolean,
)

@Composable
internal fun resolveAssignmentStatusMeta(
    assignment: Assignment,
    activeAccentColor: Color = PortalPalette.staffAccent(),
): AssignmentCardStatusMeta {
    val isScheduled = assignment.isScheduled || assignment.status.equals("draft", ignoreCase = true)
    val isExpired = !isScheduled && assignment.isExpiredOrClosed
    val ungraded = assignment.effectiveUngradedCount
    val dueFormatted = assignment.dueAt?.takeIf { it.isNotBlank() }?.let {
        formatPublishTimestamp(it)
    }

    return when {
        isScheduled -> AssignmentCardStatusMeta(
            label = "Terjadwal",
            color = NeonWarning,
            dueLine = assignment.releaseAt?.takeIf { it.isNotBlank() }?.let {
                "Tayang: ${formatPublishTimestamp(it)}"
            } ?: "Menunggu jadwal tayang",
            isAttentionRequired = false,
        )
        assignment.isReadyToGrade -> AssignmentCardStatusMeta(
            label = if (isExpired) "Siap Dinilai ($ungraded)" else "Perlu Dinilai ($ungraded)",
            color = NeonWarning,
            dueLine = if (dueFormatted != null) {
                "${if (isExpired) "Lewat tenggat" else "Tenggat"}: $dueFormatted"
            } else {
                "Menunggu penilaian tutor"
            },
            isAttentionRequired = true,
        )
        isExpired && assignment.submittedCount > 0 -> AssignmentCardStatusMeta(
            label = "Selesai Dinilai",
            color = activeAccentColor,
            dueLine = dueFormatted?.let { "Lewat tenggat: $it" } ?: "Tenggat berakhir",
            isAttentionRequired = false,
        )
        isExpired -> AssignmentCardStatusMeta(
            label = "Tenggat Berakhir",
            color = NeonError,
            dueLine = dueFormatted?.let { "Lewat tenggat: $it" } ?: "Tenggat berakhir",
            isAttentionRequired = true,
        )
        else -> AssignmentCardStatusMeta(
            label = "Aktif",
            color = activeAccentColor,
            dueLine = dueFormatted?.let { "Tenggat: $it" } ?: "Tanpa tenggat waktu",
            isAttentionRequired = false,
        )
    }
}

/**
 * Clean `18.dp` editorial assignment supervision card shared by Principal & Teacher Home.
 */
@Composable
internal fun StaffAssignmentOverviewCard(
    assignment: Assignment,
    showTeacherName: Boolean,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val accent = PortalPalette.staffAccent()
    val statusMeta = resolveAssignmentStatusMeta(assignment, accent)
    val cleanClass = assignment.className?.takeIf { it.isNotBlank() && !(it.contains("-") && it.length >= 32) } ?: "Semua Rombel"
    val teacherPart = if (showTeacherName && !assignment.teacherName.isNullOrBlank()) {
        "${assignment.teacherName} • "
    } else {
        ""
    }
    val metaLine = "${teacherPart}Kelas $cleanClass"
    val totalStudents = assignment.totalStudents
    val submitted = assignment.submittedCount
    val progress = if (totalStudents > 0) (submitted.toFloat() / totalStudents.toFloat()).coerceIn(0f, 1f) else 0f

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(
            1.dp,
            if (statusMeta.isAttentionRequired) statusMeta.color.copy(alpha = 0.42f) else PortalPalette.cardBorder(),
        ),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.weight(1f, fill = false),
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = if (isDark) 0.14f else 0.10f),
                ) {
                    Text(
                        text = (assignment.subjectName?.takeIf { it.isNotBlank() } ?: "PENUGASAN").uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusMeta.color.copy(alpha = if (isDark) 0.15f else 0.11f),
                ) {
                    Text(
                        text = statusMeta.label,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusMeta.color,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = assignment.title,
                    fontSize = 14.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = PortalPalette.textPrimary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = metaLine,
                    fontSize = 11.5.sp,
                    color = PortalPalette.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (totalStudents > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Pengumpulan siswa",
                            fontSize = 11.sp,
                            color = PortalPalette.textSecondary(),
                        )
                        Text(
                            text = "$submitted / $totalStudents dikumpulkan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (statusMeta.isAttentionRequired) statusMeta.color else accent,
                        trackColor = PortalPalette.innerBorder(),
                        strokeCap = StrokeCap.Round,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = statusMeta.dueLine,
                    fontSize = 11.sp,
                    color = PortalPalette.textTertiary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (assignment.isReadyToGrade) "Periksa →" else "Detail →",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (assignment.isReadyToGrade) statusMeta.color else accent,
                )
            }
        }
    }
}

/**
 * Clean editorial announcement list card shared on Staff Home portals.
 */
@Composable
internal fun StaffAnnouncementRowCard(
    notification: Notification,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val accent = PortalPalette.staffAccent()
    val timestampText = remember(notification.createdAt) {
        notification.createdAt.takeIf { it.isNotBlank() }?.let { formatPublishTimestamp(it) }.orEmpty()
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(1.dp, PortalPalette.cardBorder()),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = if (isDark) 0.14f else 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = notification.title.ifBlank { "Maklumat Sekolah" },
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PortalPalette.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (notification.body.isNotBlank()) {
                    Text(
                        text = notification.body.trim(),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = PortalPalette.textSecondary(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (timestampText.isNotBlank()) {
                    Text(
                        text = timestampText,
                        fontSize = 10.5.sp,
                        color = PortalPalette.textTertiary(),
                        maxLines = 1,
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = PortalPalette.textTertiary(),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
