package com.schoolos.android.feature.assignments

import com.schoolos.android.core.R as CoreR
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolos.android.core.common.formatPublishTimestamp
import com.schoolos.android.core.designsystem.*
import com.schoolos.android.domain.model.Assignment

fun LazyListScope.studentAssignmentListContent(
    activeItems: List<Assignment>,
    dueSoonItems: List<Assignment>,
    completedItems: List<Assignment>,
    selectedTab: String,
    onAssignmentClick: (String) -> Unit,
) {
    val isGameTab = selectedTab == "Misi Game"
    val showAll = selectedTab == "Semua"
    val showDueSoon = showAll || isGameTab || selectedTab == "Segera" || selectedTab == "Aktif" || selectedTab == "Belum"
    val showActive = showAll || isGameTab || selectedTab == "Aktif" || selectedTab == "Belum"
    val showCompleted = showAll || selectedTab == "Selesai"

    val effDueSoon = when {
        isGameTab -> dueSoonItems.filter { it.hasAnyGame }
        selectedTab == "Aktif" -> dueSoonItems.filter { !it.isExpiredOrClosed }
        else -> dueSoonItems
    }
    val effActive = when {
        isGameTab -> activeItems.filter { it.hasAnyGame }
        selectedTab == "Aktif" -> activeItems.filter { !it.isExpiredOrClosed }
        else -> activeItems
    }

    val hasAnyItems = (showDueSoon && effDueSoon.isNotEmpty()) ||
            (showActive && effActive.isNotEmpty()) ||
            (showCompleted && completedItems.isNotEmpty())

    if (!hasAnyItems) {
        item {
            EmptyAssignmentState(selectedTab = selectedTab)
        }
    } else {
        // Show due soon (urgent) first
        if (showDueSoon && effDueSoon.isNotEmpty()) {
            renderAssignmentSection(
                title = if (isGameTab) "Misi Game Segera Berakhir" else "Segera Berakhir",
                items = effDueSoon,
                type = AssignmentSectionType.DUE_SOON,
                onAssignmentClick = onAssignmentClick
            )
        }

        // Show active assignments
        if (showActive && effActive.isNotEmpty()) {
            renderAssignmentSection(
                title = if (isGameTab) "Misi Game Berlangsung" else "Sedang Berlangsung",
                items = effActive,
                type = AssignmentSectionType.ACTIVE,
                onAssignmentClick = onAssignmentClick
            )
        }

        // Show completed assignments
        if (showCompleted && completedItems.isNotEmpty()) {
            renderAssignmentSection(
                title = "Tugas Selesai",
                items = completedItems,
                type = AssignmentSectionType.COMPLETED,
                onAssignmentClick = onAssignmentClick
            )
        }
    }
}

private enum class AssignmentSectionType {
    DUE_SOON,
    ACTIVE,
    COMPLETED
}

private fun LazyListScope.renderAssignmentSection(
    title: String,
    items: List<Assignment>,
    type: AssignmentSectionType,
    onAssignmentClick: (String) -> Unit,
) {
    if (items.isEmpty()) return

    item {
        SectionHeader(
            title = title,
            count = items.size,
        )
    }

    items(items, key = { it.id }) { assignment ->
        val accentColor = when (type) {
            AssignmentSectionType.DUE_SOON -> NeonWarning
            AssignmentSectionType.ACTIVE -> StudentNeon
            AssignmentSectionType.COMPLETED -> NeonSuccess
        }
        StudentAssignmentCard(
            assignment = assignment,
            accentColor = accentColor,
            onClick = { onAssignmentClick(assignment.id) }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
) {
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = textPrimary,
        )
        Text(
            "$count Tugas",
            color = textSecondary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StudentAssignmentCard(
    assignment: Assignment,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val studentAccentColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val urgencyColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)

    val dueInfo = dueDateInfo(assignment.dueAt)
    val isOverdue = dueInfo?.label?.contains("Terlambat") == true
    val isCompleted = assignment.status == "submitted" || assignment.status == "graded"
    val title = assignment.title.ifBlank { "Tugas Tanpa Judul" }
    val subjectLabel = assignment.subjectName ?: assignment.className ?: "Umum"

    val ctaBg = when {
        isCompleted -> if (isDark) NeonSuccess.copy(alpha = 0.16f) else Color(0xFFDCFCE7)
        else -> if (isDark) studentAccentColor.copy(alpha = 0.16f) else Color(0xFFE0F2FE)
    }
    val ctaTextColor = when {
        isCompleted -> if (isDark) NeonSuccess else Color(0xFF15803D)
        else -> studentAccentColor
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (isOverdue) 1.5.dp else 1.dp,
            color = if (isOverdue) NeonWarning.copy(alpha = 0.6f) else cardBorder
        ),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // TOP ROW: SUBJECT LABEL & SCORE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = subjectLabel.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = studentAccentColor,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (assignment.hasAnyGame) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.45f) else Color(0xFFDCFCE7),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF10B981).copy(alpha = 0.45f) else Color(0xFF86EFAC)),
                        ) {
                            Text(
                                text = "🎮 MISI GAME",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (assignment.maxScore > 0) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${assignment.maxScore} Poin",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // MAIN HERO ROW: 112x76dp LANDSCAPE THUMBNAIL + TITLE, TEACHER/CLASS & RELEASE TIME
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                ModuleThumbnailBox(
                    thumbnailUrl = assignment.thumbnailUrl,
                    fallbackIconRes = if (isCompleted) CoreR.drawable.ic_modern_check_circle else CoreR.drawable.ic_modern_tasks,
                    accentColor = if (isCompleted) NeonSuccess else accentColor,
                    width = 112.dp,
                    height = 76.dp,
                    cornerRadius = 12.dp,
                )

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 19.sp,
                    )

                    val teacher = assignment.teacherName?.takeIf { it.isNotBlank() }
                    val rombel = assignment.className?.takeIf { it.isNotBlank() }?.let { raw ->
                        if (raw.startsWith("Kelas ", ignoreCase = true)) raw else "Kelas $raw"
                    }
                    if (teacher != null || rombel != null) {
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = listOfNotNull(teacher, rombel).joinToString(" · "),
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val releaseDate = assignment.releaseAt?.takeIf { it.isNotBlank() } ?: assignment.createdAt
                    if (releaseDate.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Rilis: ${formatPublishTimestamp(releaseDate)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // BOTTOM ACTION ROW: DEADLINE + STATUS LEFT, CTA PILL BUTTON RIGHT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val timeColor = when {
                            isCompleted -> NeonSuccess
                            isOverdue -> NeonWarning
                            dueInfo != null && dueInfo.color == NeonWarning -> urgencyColor
                            dueInfo != null -> dueInfo.color
                            else -> textSecondary
                        }
                        Icon(
                            painter = painterResource(id = CoreR.drawable.ic_modern_clock),
                            contentDescription = null,
                            tint = timeColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = dueInfo?.label ?: "Tanpa batas waktu",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = timeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    val statusText = when {
                        isCompleted -> "Sudah Dikumpulkan"
                        isOverdue -> "Terlambat"
                        else -> "Belum Dikumpulkan"
                    }
                    val statusColor = when {
                        isCompleted -> NeonSuccess
                        isOverdue -> NeonWarning
                        else -> textSecondary
                    }

                    Text(
                        text = statusText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ctaBg,
                    shadowElevation = 0.dp,
                ) {
                    Text(
                        text = if (isCompleted) "Lihat hasil →" else "Lihat tugas →",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ctaTextColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyAssignmentState(selectedTab: String) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)

    val (title, subtitle, accentColor) = when (selectedTab) {
        "Segera" -> Triple(
            "Tidak Ada Tugas Mendesak",
            "Bagus sekali! Semua tugas aman dan tidak ada tenggat waktu yang mepet.",
            NeonSuccess
        )
        "Aktif" -> Triple(
            "Semua Tugas Aktif Selesai",
            "Tidak ada tugas yang sedang berjalan saat ini. Kerja bagus!",
            StudentNeon
        )
        "Selesai" -> Triple(
            "Belum Ada Tugas Selesai",
            "Tugas yang telah kamu kumpulkan akan tersimpan dan tampil di sini.",
            textTertiary
        )
        else -> Triple(
            "Semua Tugas Selesai",
            "Belum ada penugasan baru dari tutor pamong. Waktunya istirahat atau pelajari modul berikutnya.",
            NeonSuccess
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.12f))
                    .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = if (selectedTab == "Selesai") CoreR.drawable.ic_modern_tasks else CoreR.drawable.ic_modern_check_circle
                    ),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = textTertiary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 17.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}
