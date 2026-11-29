package com.schoolos.android.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolos.android.core.R as CoreR
import com.schoolos.android.core.auth.isPkbmInstitution
import com.schoolos.android.core.designsystem.ExecutiveSectionHeader
import com.schoolos.android.core.designsystem.LocalIsDarkTheme
import com.schoolos.android.core.designsystem.NeonError
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.core.designsystem.StudentNeon
import com.schoolos.android.core.designsystem.TeacherNeon
import com.schoolos.android.domain.model.AcademicClass
import com.schoolos.android.domain.model.ActivityTrendPoint
import com.schoolos.android.domain.model.AnomalySeverity
import com.schoolos.android.domain.model.Assignment
import com.schoolos.android.domain.model.GtkSupervisionOverview
import com.schoolos.android.domain.model.LearningSession
import com.schoolos.android.domain.model.Notification
import com.schoolos.android.domain.model.SchoolHealthMetrics
import java.util.Locale
import kotlin.math.roundToInt

private fun isUuid(str: String?): Boolean {
    if (str.isNullOrBlank()) return false
    return str.contains("-") && str.length >= 32
}

private fun formatClassName(raw: String?, fallback: String = "Semua Rombel"): String {
    if (raw.isNullOrBlank() || raw == "-" || isUuid(raw)) return fallback
    val clean = raw.trim()
    return if (clean.startsWith("Kelas", ignoreCase = true) ||
        clean.startsWith("Paket", ignoreCase = true) ||
        clean.startsWith("Ruang", ignoreCase = true)
    ) {
        clean
    } else {
        "Kelas $clean"
    }
}

fun LazyListScope.principalContent(
    onNavigateToSessions: () -> Unit,
    onNavigateToSessionDetail: (String) -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToGrades: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToBroadcastCenter: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToRombelStudents: (String) -> Unit = {},
    onNavigateToTeacherStaffSupervision: () -> Unit = {},
    onNavigateToAiChat: () -> Unit = {},
    principalName: String,
    schoolClasses: List<AcademicClass>,
    totalStudentsCount: String,
    todaySessions: List<LearningSession>,
    teacherAssignments: List<Assignment>,
    assignmentsReadyToGrade: List<Assignment> = emptyList(),
    teacherAnnouncements: List<Notification>,
    pendingAssignmentsCount: String,
    materialsCount: String,
    scheduleCount: String,
    quizzesCount: String = "0",
    schoolHealthMetrics: SchoolHealthMetrics? = null,
    gtkSupervisionOverview: GtkSupervisionOverview? = null,
    schoolName: String = "",
) {
    val isPkbm = isPkbmInstitution(schoolName) ||
        schoolClasses.any { it.name.contains("Paket", ignoreCase = true) }
    val studentWord = if (isPkbm) "Warga Belajar" else "Siswa"
    val teacherWord = if (isPkbm) "Tutor" else "Guru"
    val totalRombelCount = schoolHealthMetrics?.totalClasses?.takeIf { it > 0 } ?: schoolClasses.size
    val resolvedStudentsCount = schoolHealthMetrics?.totalActiveStudents?.takeIf { it > 0 }?.toString()
        ?: totalStudentsCount.ifBlank { "0" }

    // ── 1. EDITORIAL HERO GREETING CARD ──────────────────────────────────────
    item(key = "principal-hero") {
        StaffHeroBannerCard(
            displayName = principalName,
            fallbackName = "Kepala Sekolah",
            roleBadgeLabel = if (isPkbm) "PIMPINAN PKBM" else "KEPALA SEKOLAH",
            contextIdentifier = schoolName.ifBlank { if (isPkbm) "Satuan Pendidikan Nonformal" else "Manajemen Sekolah" },
            subtitle = "Pantau kehadiran, kinerja $teacherWord & tendik, serta mutu pembelajaran aktif.",
            primaryPillLabel = "$totalRombelCount Rombel • $resolvedStudentsCount $studentWord",
            primaryPillAccent = PortalPalette.staffAccent(),
            onPrimaryPillClick = { onNavigateToRombelStudents("SUPERVISION") },
            secondaryPillLabel = "$scheduleCount sesi hari ini",
            secondaryPillAccent = PortalPalette.skyAccent(),
            onSecondaryPillClick = onNavigateToSessions,
        )
    }

    // ── 2. 4-ICON QUICK ACTION DOCK (IDENTIK STUDENT HOME) ───────────────────
    item(key = "principal-quick-actions") {
        val actions = listOf(
            PortalQuickAction(
                label = "Tugas",
                sub = "$pendingAssignmentsCount Aktif",
                iconRes = CoreR.drawable.ic_modern_tasks,
                accent = PortalPalette.skyAccent(),
                onClick = onNavigateToAssignments,
            ),
            PortalQuickAction(
                label = "Kuis & Ujian",
                sub = "$quizzesCount CBT",
                iconRes = CoreR.drawable.ic_modern_quiz,
                accent = PortalPalette.staffAccent(),
                onClick = onNavigateToQuizzes,
            ),
            PortalQuickAction(
                label = "Materi",
                sub = "$materialsCount Modul",
                iconRes = CoreR.drawable.ic_modern_book,
                accent = PortalPalette.indigoAccent(),
                onClick = onNavigateToLearning,
            ),
            PortalQuickAction(
                label = "Buku Nilai",
                sub = "Leger Sekolah",
                iconRes = CoreR.drawable.ic_modern_grades,
                accent = PortalPalette.amberAccent(),
                onClick = onNavigateToGrades,
            ),
        )
        PortalQuickActionsRow(actions = actions)
    }

    // ── 3. EXECUTIVE COMMAND STRIP (AI ANALITIK & MAKLUMAT) ──────────────────
    item(key = "principal-command-strip") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StaffCommandTile(
                title = "AI Analitik",
                subtitle = "Wawasan & risiko",
                accent = PortalPalette.staffAccent(),
                customImageRes = CoreR.drawable.mascot_akselerasi_edu,
                onClick = onNavigateToAiChat,
                modifier = Modifier.weight(1f),
            )
            StaffCommandTile(
                title = "Kirim Siaran",
                subtitle = "Maklumat resmi",
                accent = PortalPalette.skyAccent(),
                icon = Icons.Outlined.Campaign,
                onClick = onNavigateToBroadcastCenter,
                modifier = Modifier.weight(1f),
            )
        }
    }

    // ── 4. TOP PRIORITY ALERTS (ANOMALI & TUGAS SIAP DINILAI) ────────────────
    val topAnomaly = schoolHealthMetrics?.anomalies?.firstOrNull()
    if (topAnomaly != null) {
        item(key = "principal-anomaly") {
            val isCritical = topAnomaly.severity == AnomalySeverity.HIGH
            val tint = if (isCritical) NeonError else NeonWarning
            val isDark = LocalIsDarkTheme.current
            Surface(
                onClick = onNavigateToBroadcastCenter,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) tint.copy(alpha = 0.08f) else tint.copy(alpha = 0.07f),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.40f)),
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
                            .background(tint.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = topAnomaly.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = topAnomaly.description,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = PortalPalette.textSecondary(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }

    if (assignmentsReadyToGrade.isNotEmpty()) {
        item(key = "principal-grading-warning") {
            UnifiedGradingWarningCard(
                readyAssignments = assignmentsReadyToGrade,
                isPrincipal = true,
                onClick = onNavigateToAssignments,
            )
        }
    }

    // ── 5. JADWAL SEKOLAH HARI INI ───────────────────────────────────────────
    item(key = "principal-today-schedule") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExecutiveSectionHeader(
                title = "Jadwal sekolah hari ini",
                subtitle = "$scheduleCount sesi KBM terdaftar",
                actionText = "Lihat semua",
                accentColor = PortalPalette.staffAccent(),
                onActionClick = onNavigateToSessions,
            )
            StaffTodayScheduleCard(
                todaySessions = todaySessions,
                emptyMessage = "Tidak ada sesi pembelajaran terjadwal hari ini.",
                accentColor = PortalPalette.staffAccent(),
                subtitleBuilder = { session ->
                    val cls = formatClassName(session.className, fallback = "Rombel Umum")
                    val room = session.room?.takeIf { it.isNotBlank() && !isUuid(it) }
                    val teacher = session.teacherName?.takeIf { it.isNotBlank() }
                    listOfNotNull(cls, teacher, room).joinToString(" • ")
                },
                onSessionClick = onNavigateToSessionDetail,
            )
        }
    }

    // ── 6. SUPERVISI SEKOLAH (ROMBEL, GTK, BUKU NILAI) ───────────────────────
    item(key = "principal-supervision-header") {
        ExecutiveSectionHeader(
            title = "Supervisi sekolah",
            subtitle = "Pantauan rombel, kinerja pendidik & leger",
            accentColor = PortalPalette.staffAccent(),
        )
    }

    item(key = "principal-rombel-supervision") {
        PrincipalRombelSupervisionCard(
            totalRombel = totalRombelCount,
            totalStudents = resolvedStudentsCount,
            studentWord = studentWord,
            healthMetrics = schoolHealthMetrics,
            onClick = { onNavigateToRombelStudents("SUPERVISION") },
        )
    }

    item(key = "principal-gtk-supervision") {
        PrincipalGtkSupervisionCard(
            overview = gtkSupervisionOverview,
            teacherWord = teacherWord,
            totalActiveTeachersFallback = schoolHealthMetrics?.totalActiveTeachers ?: 0,
            onClick = onNavigateToTeacherStaffSupervision,
        )
    }

    item(key = "principal-gradebook-card") {
        PrincipalGradebookSummaryCard(
            materialsCount = materialsCount,
            quizzesCount = quizzesCount,
            pendingAssignmentsCount = pendingAssignmentsCount,
            masteryRate = schoolHealthMetrics?.academicMasteryRate ?: 0.0,
            hasRealData = schoolHealthMetrics?.hasRealData == true,
            onClick = onNavigateToGrades,
        )
    }

    // ── 7. MONITORING TUGAS TERBARU ──────────────────────────────────────────
    item(key = "principal-assignments-header") {
        ExecutiveSectionHeader(
            title = "Monitoring tugas",
            subtitle = if (teacherAssignments.isNotEmpty()) "${teacherAssignments.size} penugasan aktif" else "Penugasan & evaluasi guru",
            actionText = "Lihat semua",
            accentColor = PortalPalette.staffAccent(),
            onActionClick = onNavigateToAssignments,
        )
    }

    if (teacherAssignments.isEmpty()) {
        item(key = "principal-assignments-empty") {
            Surface(
                onClick = onNavigateToAssignments,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PortalPalette.cardBg(),
                border = BorderStroke(1.dp, PortalPalette.cardBorder()),
                shadowElevation = 0.dp,
            ) {
                Text(
                    text = "Belum ada penugasan aktif dari pendidik.",
                    fontSize = 12.5.sp,
                    color = PortalPalette.textSecondary(),
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    } else {
        items(teacherAssignments.take(3), key = { "p-task-${it.id}" }) { assignment ->
            StaffAssignmentOverviewCard(
                assignment = assignment,
                showTeacherName = true,
                onClick = onNavigateToAssignments,
            )
        }
    }

    // ── 8. TREN AKTIVITAS MINGGUAN SEKOLAH ───────────────────────────────────
    item(key = "principal-charts-header") {
        ExecutiveSectionHeader(
            title = "Aktivitas mingguan",
            subtitle = "Statistik partisipasi 7 hari terakhir",
            accentColor = PortalPalette.staffAccent(),
        )
    }

    item(key = "principal-teacher-chart") {
        PrincipalTeacherWeeklyActivityCard(
            healthMetrics = schoolHealthMetrics,
            gtkOverview = gtkSupervisionOverview,
            teacherWord = teacherWord,
            onClick = onNavigateToTeacherStaffSupervision,
        )
    }

    item(key = "principal-student-chart") {
        PrincipalStudentWeeklyActivityCard(
            healthMetrics = schoolHealthMetrics,
            totalStudentsCount = resolvedStudentsCount,
            studentWord = studentWord,
            onClick = { onNavigateToRombelStudents("SUPERVISION") },
        )
    }

    // ── 9. PENGUMUMAN & MAKLUMAT TERBARU ─────────────────────────────────────
    if (teacherAnnouncements.isNotEmpty()) {
        item(key = "principal-announcements-header") {
            ExecutiveSectionHeader(
                title = "Maklumat & notifikasi",
                actionText = "Lihat semua",
                accentColor = PortalPalette.staffAccent(),
                onActionClick = onNavigateToNotifications,
            )
        }
        items(teacherAnnouncements.take(2), key = { "p-ann-${it.id}" }) { note ->
            StaffAnnouncementRowCard(
                notification = note,
                onClick = onNavigateToNotifications,
            )
        }
    }
}

@Composable
private fun PrincipalRombelSupervisionCard(
    totalRombel: Int,
    totalStudents: String,
    studentWord: String,
    healthMetrics: SchoolHealthMetrics?,
    onClick: () -> Unit,
) {
    val accent = PortalPalette.staffAccent()
    val attendanceStr = if (healthMetrics != null && healthMetrics.hasRealData) {
        "${healthMetrics.attendanceRate.roundToInt()}%"
    } else {
        "—"
    }
    val complianceRate = ((healthMetrics?.complianceRate ?: 0.0).coerceIn(0.0, 100.0) / 100.0).toFloat()

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(1.dp, PortalPalette.cardBorder()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Groups,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Rombel & Peserta Didik",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                        )
                        Text(
                            text = "Pantauan presensi & profil rombel",
                            fontSize = 11.sp,
                            color = PortalPalette.textSecondary(),
                        )
                    }
                }
                Text(
                    text = "Kelola ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StaffMetricTile(
                    label = "Total Rombel",
                    value = "$totalRombel",
                    modifier = Modifier.weight(1f),
                )
                StaffMetricTile(
                    label = studentWord,
                    value = totalStudents,
                    valueColor = accent,
                    modifier = Modifier.weight(1f),
                )
                StaffMetricTile(
                    label = "Kehadiran",
                    value = attendanceStr,
                    valueColor = PortalPalette.skyAccent(),
                    modifier = Modifier.weight(1f),
                )
            }

            if (healthMetrics != null && healthMetrics.hasRealData) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Kepatuhan KBM & Absensi",
                            fontSize = 11.sp,
                            color = PortalPalette.textSecondary(),
                        )
                        Text(
                            text = "${healthMetrics.complianceRate.roundToInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { complianceRate },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = accent,
                        trackColor = PortalPalette.innerBorder(),
                        strokeCap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrincipalGtkSupervisionCard(
    overview: GtkSupervisionOverview?,
    teacherWord: String,
    totalActiveTeachersFallback: Int,
    onClick: () -> Unit,
) {
    val accent = PortalPalette.skyAccent()
    val totalTeachers = overview?.totalTeachers?.takeIf { it > 0 } ?: totalActiveTeachersFallback
    val activeTeachers = overview?.activeTeachersCount?.takeIf { it > 0 } ?: totalActiveTeachersFallback
    val avgScore = overview?.averagePerformanceScore ?: 0
    val needsCoaching = overview?.needsCoachingCount ?: 0

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(1.dp, PortalPalette.cardBorder()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SupervisorAccount,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Kinerja $teacherWord & Tendik",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                        )
                        Text(
                            text = "Produktivitas modul, tugas & pengajaran",
                            fontSize = 11.sp,
                            color = PortalPalette.textSecondary(),
                        )
                    }
                }
                Text(
                    text = "Detail ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PortalPalette.staffAccent(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StaffMetricTile(
                    label = "$teacherWord Aktif",
                    value = if (totalTeachers > 0) "$activeTeachers/$totalTeachers" else "—",
                    valueColor = PortalPalette.staffAccent(),
                    modifier = Modifier.weight(1f),
                )
                StaffMetricTile(
                    label = "Skor Rata2",
                    value = if (avgScore > 0) "$avgScore" else "—",
                    valueColor = accent,
                    modifier = Modifier.weight(1f),
                )
                StaffMetricTile(
                    label = "Pembinaan",
                    value = "$needsCoaching",
                    valueColor = if (needsCoaching > 0) NeonWarning else PortalPalette.textPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PrincipalGradebookSummaryCard(
    materialsCount: String,
    quizzesCount: String,
    pendingAssignmentsCount: String,
    masteryRate: Double,
    hasRealData: Boolean,
    onClick: () -> Unit,
) {
    val accent = PortalPalette.staffAccent()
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
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PortalPalette.amberAccent().copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.School,
                    contentDescription = null,
                    tint = PortalPalette.amberAccent(),
                    modifier = Modifier.size(20.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Buku Nilai & Leger Sekolah",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PortalPalette.textPrimary(),
                )
                Text(
                    text = "$materialsCount Modul • $quizzesCount Kuis CBT • $pendingAssignmentsCount Tugas",
                    fontSize = 11.5.sp,
                    color = PortalPalette.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                if (hasRealData) {
                    Text(
                        text = "${masteryRate.roundToInt()}%",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                    )
                    Text(
                        text = "Tuntas KKTP",
                        fontSize = 10.sp,
                        color = PortalPalette.textSecondary(),
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Buka",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrincipalTeacherWeeklyActivityCard(
    healthMetrics: SchoolHealthMetrics?,
    gtkOverview: GtkSupervisionOverview?,
    teacherWord: String,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val accent = TeacherNeon
    val points: List<ActivityTrendPoint> = healthMetrics?.teacherWeeklyTrend.orEmpty()
    val avgPct = if (points.isNotEmpty()) {
        (points.map { it.value.coerceIn(0f, 100f) }.average()).roundToInt()
    } else {
        gtkOverview?.averagePerformanceScore ?: 0
    }
    val totalActions = points.sumOf { it.rawCount }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(1.dp, PortalPalette.cardBorder()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Tren Keaktifan $teacherWord",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                        )
                        Text(
                            text = if (totalActions > 0) "$totalActions aktivitas tercatat minggu ini" else "Ringkasan produktivitas mingguan",
                            fontSize = 11.sp,
                            color = PortalPalette.textSecondary(),
                        )
                    }
                }
                Text(
                    text = "$avgPct%",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                )
            }

            if (points.size >= 2) {
                val gridColor = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                ) {
                    val maxVal = (points.maxOfOrNull { it.value } ?: 100f).coerceAtLeast(10f)
                    val topPad = 10.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                    val stepX = size.width / (points.size - 1).coerceAtLeast(1)

                    listOf(0.25f, 0.75f).forEach { frac ->
                        val y = topPad + usableH * frac
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                        )
                    }

                    val coords = points.mapIndexed { idx, p ->
                        val norm = (p.value / maxVal).coerceIn(0f, 1f)
                        Offset(
                            x = idx * stepX,
                            y = topPad + usableH * (1f - norm),
                        )
                    }

                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 0 until coords.lastIndex) {
                            val p0 = coords[i]
                            val p1 = coords[i + 1]
                            val midX = (p0.x + p1.x) / 2f
                            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, size.height)
                        lineTo(coords.first().x, size.height)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                accent.copy(alpha = if (isDark) 0.25f else 0.18f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    drawPath(
                        path = linePath,
                        color = accent,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    coords.forEachIndexed { idx, pt ->
                        val isLast = idx == coords.lastIndex
                        drawCircle(
                            color = accent,
                            radius = if (isLast) 4.dp.toPx() else 2.5.dp.toPx(),
                            center = pt,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    points.forEach { pt ->
                        Text(
                            text = pt.day.take(3),
                            fontSize = 10.sp,
                            color = PortalPalette.textTertiary(),
                        )
                    }
                }
            } else {
                HorizontalDivider(color = PortalPalette.cardBorder(), thickness = 0.8.dp)
                Text(
                    text = "Grafik tren akan muncul otomatis saat aktivitas mengajar minggu ini terakumulasi.",
                    fontSize = 11.5.sp,
                    color = PortalPalette.textSecondary(),
                )
            }
        }
    }
}

@Composable
private fun PrincipalStudentWeeklyActivityCard(
    healthMetrics: SchoolHealthMetrics?,
    totalStudentsCount: String,
    studentWord: String,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val accent = StudentNeon
    val points: List<ActivityTrendPoint> = healthMetrics?.studentWeeklyTrend.orEmpty()
    val totalActions = points.sumOf { it.rawCount }
    val avgPct = if (points.isNotEmpty()) {
        (points.map { it.value.coerceIn(0f, 100f) }.average()).roundToInt()
    } else {
        (healthMetrics?.attendanceRate ?: 0.0).roundToInt()
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PortalPalette.cardBg(),
        border = BorderStroke(1.dp, PortalPalette.cardBorder()),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Partisipasi $studentWord",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                        )
                        Text(
                            text = if (totalActions > 0) "$totalActions interaksi belajar dari $totalStudentsCount $studentWord"
                            else "$totalStudentsCount $studentWord aktif terdaftar",
                            fontSize = 11.sp,
                            color = PortalPalette.textSecondary(),
                        )
                    }
                }
                Text(
                    text = String.format(Locale.US, "%d%%", avgPct),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                )
            }

            if (points.isNotEmpty()) {
                val trackBg = if (isDark) Color(0xFF1F1F23) else Color(0xFFF1F5F9)
                val maxVal = (points.maxOfOrNull { it.value } ?: 100f).coerceAtLeast(10f)
                val peakValue = points.maxOfOrNull { it.value } ?: 0f

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp),
                ) {
                    val count = points.size
                    val slotW = size.width / count.coerceAtLeast(1)
                    val barW = (slotW * 0.42f).coerceIn(10.dp.toPx(), 24.dp.toPx())
                    val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                    points.forEachIndexed { idx, pt ->
                        val left = idx * slotW + (slotW - barW) / 2f
                        drawRoundRect(
                            color = trackBg,
                            topLeft = Offset(left, 0f),
                            size = Size(barW, size.height),
                            cornerRadius = radius,
                        )
                        val frac = (pt.value / maxVal).coerceIn(0.06f, 1f)
                        val barH = size.height * frac
                        val isPeak = pt.value > 0f && pt.value >= peakValue
                        drawRoundRect(
                            color = if (isPeak) accent else accent.copy(alpha = if (isDark) 0.55f else 0.45f),
                            topLeft = Offset(left, size.height - barH),
                            size = Size(barW, barH),
                            cornerRadius = radius,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    points.forEach { pt ->
                        Text(
                            text = pt.day.take(3),
                            fontSize = 10.sp,
                            color = PortalPalette.textTertiary(),
                        )
                    }
                }
            } else {
                HorizontalDivider(color = PortalPalette.cardBorder(), thickness = 0.8.dp)
                Text(
                    text = "Statistik partisipasi belajar harian siswa akan tampil otomatis.",
                    fontSize = 11.5.sp,
                    color = PortalPalette.textSecondary(),
                )
            }
        }
    }
}
