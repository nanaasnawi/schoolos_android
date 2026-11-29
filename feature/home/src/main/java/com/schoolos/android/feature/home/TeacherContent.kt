package com.schoolos.android.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolos.android.core.R as CoreR
import com.schoolos.android.core.designsystem.ExecutiveSectionHeader
import com.schoolos.android.core.designsystem.LocalIsDarkTheme
import com.schoolos.android.core.designsystem.NeonError
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.domain.model.AcademicClass
import com.schoolos.android.domain.model.AcademicSubject
import com.schoolos.android.domain.model.Assignment
import com.schoolos.android.domain.model.LearningSession
import com.schoolos.android.domain.model.Notification

private fun isUuid(str: String?): Boolean {
    if (str.isNullOrBlank()) return false
    return str.contains("-") && str.length >= 32
}

private fun formatClassName(raw: String?, fallback: String = "Kelas Pengampu"): String {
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

private fun abbreviateSingleSubject(sub: String): String {
    val s = sub.trim().uppercase()
    return when {
        s.contains("AGAMA") -> "PAI"
        s.contains("ALAM DAN SOSIAL") || s.contains("IPAS") -> "IPAS"
        s.contains("ALAM") || s == "IPA" -> "IPA"
        (s.contains("SOSIAL") && !s.contains("SOSIOLOGI")) || s == "IPS" -> "IPS"
        s.contains("PANCASILA") || s.contains("PKN") || s.contains("PPKN") -> "PPKn"
        s.contains("INDONESIA") -> "B. INDONESIA"
        s.contains("INGGRIS") -> "B. INGGRIS"
        s.contains("CIREBON") -> "B. CIREBON"
        s.contains("MATEMATIKA") || s.contains("MTK") -> "MATEMATIKA"
        s.contains("KOMPUTER") || s.contains("TIK") || s.contains("INFORMATIKA") -> "INFORMATIKA"
        s.contains("FUNGSIONAL") || s.contains("KETERAMPILAN") -> "KETERAMPILAN"
        s.contains("SENI") -> "SENI BUDAYA"
        s.contains("GEOGRAFI") -> "GEOGRAFI"
        s.contains("SOSIOLOGI") -> "SOSIOLOGI"
        s.contains("EKONOMI") -> "EKONOMI"
        s.contains("SEJARAH") -> "SEJARAH"
        s.contains("PJOK") || s.contains("OLAHRAGA") || s.contains("PENJAS") -> "PJOK"
        s.length > 20 -> s.take(18) + "..."
        else -> s
    }
}

private fun formatSubjectAbbreviation(rawSubject: String?): String {
    val s = rawSubject?.trim()?.uppercase().orEmpty()
    if (s.isBlank() || s == "-" || s == "PENDIDIK & GTK" || s == "GURU" || s == "TUTOR" || s == "UMUM") {
        return "TUTOR PENGAMPU"
    }
    val delimiter = when {
        s.contains("&") -> "&"
        s.contains(",") -> ","
        s.contains(";") -> ";"
        s.contains("/") -> "/"
        else -> null
    }
    if (delimiter != null) {
        val parts = s.split(delimiter).map { it.trim() }.filter { it.isNotBlank() }
        return parts.map { abbreviateSingleSubject(it) }.distinct().joinToString(" & ")
    }
    return abbreviateSingleSubject(s)
}

fun LazyListScope.teacherContent(
    teacherName: String,
    onNavigateToSessions: () -> Unit,
    onNavigateToSessionDetail: (String) -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToGrades: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAssignmentCreator: () -> Unit,
    onNavigateToQuizBuilder: () -> Unit,
    onNavigateToMaterialCreator: () -> Unit = {},
    onNavigateToBroadcastCenter: () -> Unit = {},
    onNavigateToLearning: () -> Unit = {},
    onNavigateToRombelStudents: (String) -> Unit = {},
    activeSubject: String,
    activeClass: String,
    isHomeroom: Boolean = false,
    teacherClasses: List<AcademicClass> = emptyList(),
    teacherSubjects: List<AcademicSubject> = emptyList(),
    todaySessions: List<LearningSession>,
    teacherAssignments: List<Assignment>,
    assignmentsReadyToGrade: List<Assignment> = emptyList(),
    teacherAnnouncements: List<Notification>,
    pendingAssignmentsCount: String,
    materialsCount: String,
    scheduleCount: String,
    attendanceRate: String,
    quizzesCount: String = "0",
    urgentTeachingSession: UrgentTeachingSession? = null,
) {
    val hasRealActiveClass = activeClass.isNotBlank() && activeClass != "-" && !isUuid(activeClass)
    val isPkbm = activeClass.contains("Paket", ignoreCase = true) ||
        teacherClasses.any { it.name.contains("Paket", ignoreCase = true) }
    val rombelTargetParam = if (isHomeroom && hasRealActiveClass) activeClass else "ALL"
    val rombelCount = teacherClasses.size.coerceAtLeast(if (hasRealActiveClass) 1 else 0)
    val roleBadgeText = if (isHomeroom && hasRealActiveClass) {
        "WALI ${formatClassName(activeClass)}"
    } else {
        formatSubjectAbbreviation(activeSubject)
    }

    // ── 1. URGENT LIVE / UPCOMING TEACHING REMINDER ──────────────────────────
    if (urgentTeachingSession != null) {
        item(key = "teacher-urgent-session") {
            TeacherScheduleAlertCard(
                urgentSession = urgentTeachingSession,
                onAddMaterial = onNavigateToMaterialCreator,
                onCreateAssignment = onNavigateToAssignmentCreator,
                onCreateQuiz = onNavigateToQuizBuilder,
            )
        }
    }

    // ── 2. EDITORIAL HERO GREETING CARD ──────────────────────────────────────
    item(key = "teacher-hero") {
        val subjCountText = if (teacherSubjects.isNotEmpty()) {
            "${teacherSubjects.size} Mapel Diampu"
        } else if (isPkbm) {
            "Tutor Kesetaraan"
        } else {
            "Portal Pendidik"
        }

        StaffHeroBannerCard(
            displayName = teacherName,
            fallbackName = if (isPkbm) "Tutor" else "Guru",
            roleBadgeLabel = roleBadgeText,
            contextIdentifier = subjCountText,
            subtitle = "Kelola jadwal mengajar, materi ajar, penugasan, dan evaluasi rombel Anda.",
            primaryPillLabel = if (rombelCount > 0) "$rombelCount Rombel Diampu" else formatClassName(activeClass),
            primaryPillAccent = PortalPalette.staffAccent(),
            onPrimaryPillClick = { onNavigateToRombelStudents(rombelTargetParam) },
            secondaryPillLabel = "$scheduleCount sesi hari ini",
            secondaryPillAccent = PortalPalette.skyAccent(),
            onSecondaryPillClick = onNavigateToSessions,
        )
    }

    // ── 4. 4-ICON QUICK ACTION DOCK (IDENTIK STUDENT HOME) ───────────────────
    item(key = "teacher-quick-actions") {
        val actions = listOf(
            PortalQuickAction(
                label = "Tugas",
                sub = "$pendingAssignmentsCount Terbit",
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
                sub = "Input Rapor",
                iconRes = CoreR.drawable.ic_modern_grades,
                accent = PortalPalette.amberAccent(),
                onClick = onNavigateToGrades,
            ),
        )
        PortalQuickActionsRow(actions = actions)
    }

    // ── 4. STUDIO AJAR CEPAT (BUAT MATERI KIRI, BUAT TUGAS KANAN) ──────────
    item(key = "teacher-studio-strip") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StaffCommandTile(
                title = "Buat Materi",
                subtitle = "Modul & Bacaan",
                accent = PortalPalette.staffAccent(),
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                onClick = onNavigateToMaterialCreator,
                modifier = Modifier.weight(1f),
            )
            StaffCommandTile(
                title = "Buat Tugas",
                subtitle = "Mandiri & AI",
                accent = PortalPalette.skyAccent(),
                icon = Icons.AutoMirrored.Filled.Assignment,
                onClick = onNavigateToAssignmentCreator,
                modifier = Modifier.weight(1f),
            )
        }
    }

    // ── 5. GRADING READY ALERT (DI ATAS JADWAL HARI INI) ─────────────────────
    if (assignmentsReadyToGrade.isNotEmpty()) {
        item(key = "teacher-grading-warning") {
            UnifiedGradingWarningCard(
                readyAssignments = assignmentsReadyToGrade,
                isPrincipal = false,
                onClick = onNavigateToAssignments,
            )
        }
    }

    // ── 6. JADWAL MENGAJAR HARI INI ──────────────────────────────────────────
    item(key = "teacher-today-schedule") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExecutiveSectionHeader(
                title = "Jadwal mengajar hari ini",
                subtitle = "$scheduleCount sesi dijadwalkan",
                actionText = "Lihat semua",
                accentColor = PortalPalette.staffAccent(),
                onActionClick = onNavigateToSessions,
            )
            StaffTodayScheduleCard(
                todaySessions = todaySessions,
                emptyMessage = "Tidak ada jadwal mengajar pada hari ini.",
                accentColor = PortalPalette.staffAccent(),
                subtitleBuilder = { session ->
                    val cls = formatClassName(session.className, fallback = "Rombel Diampu")
                    val room = session.room?.takeIf { it.isNotBlank() && !isUuid(it) }
                    if (room != null) "$cls • $room" else cls
                },
                onSessionClick = onNavigateToSessionDetail,
            )
        }
    }

    // ── 7. RINGKASAN KELAS & KBM DIAMPU ──────────────────────────────────────
    item(key = "teacher-class-summary") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExecutiveSectionHeader(
                title = "Rombel & KBM diampu",
                actionText = "Lihat rombel",
                accentColor = PortalPalette.staffAccent(),
                onActionClick = { onNavigateToRombelStudents(rombelTargetParam) },
            )
            TeacherClassSummaryCard(
                classLabel = formatClassName(activeClass),
                isHomeroom = isHomeroom,
                attendanceRate = attendanceRate.ifBlank { "—" },
                pendingAssignmentsCount = pendingAssignmentsCount,
                quizzesCount = quizzesCount,
                materialsCount = materialsCount,
                onClick = { onNavigateToRombelStudents(rombelTargetParam) },
            )
        }
    }

    // ── 8. TUGAS & KOREKSI SISWA ─────────────────────────────────────────────
    item(key = "teacher-assignments-header") {
        ExecutiveSectionHeader(
            title = "Tugas & koreksi",
            subtitle = "Pantau pengumpulan & beri nilai",
            actionText = "Kelola",
            accentColor = PortalPalette.staffAccent(),
            onActionClick = onNavigateToAssignments,
        )
    }

    if (teacherAssignments.isEmpty()) {
        item(key = "teacher-assignments-empty") {
            Surface(
                onClick = onNavigateToAssignmentCreator,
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Belum ada tugas aktif. Ketuk untuk membuat tugas baru.",
                        fontSize = 12.5.sp,
                        color = PortalPalette.textSecondary(),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "+ Buat",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PortalPalette.staffAccent(),
                    )
                }
            }
        }
    } else {
        items(teacherAssignments.take(3), key = { "t-task-${it.id}" }) { assignment ->
            StaffAssignmentOverviewCard(
                assignment = assignment,
                showTeacherName = false,
                onClick = onNavigateToAssignments,
            )
        }
    }

    // ── 9. PENGUMUMAN & MAKLUMAT ─────────────────────────────────────────────
    item(key = "teacher-announcements-header") {
        ExecutiveSectionHeader(
            title = "Pengumuman & siaran",
            actionText = "Kirim siaran",
            accentColor = PortalPalette.staffAccent(),
            onActionClick = onNavigateToBroadcastCenter,
        )
    }

    if (teacherAnnouncements.isEmpty()) {
        item(key = "teacher-announcements-empty") {
            Surface(
                onClick = onNavigateToBroadcastCenter,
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PortalPalette.staffAccent().copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Campaign,
                            contentDescription = null,
                            tint = PortalPalette.staffAccent(),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Siaran Pengumuman Kelas",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                        )
                        Text(
                            text = "Belum ada siaran baru. Kirim informasi ke siswa atau wali murid.",
                            fontSize = 11.5.sp,
                            color = PortalPalette.textSecondary(),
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
    } else {
        items(teacherAnnouncements.take(3), key = { "t-ann-${it.id}" }) { note ->
            StaffAnnouncementRowCard(
                notification = note,
                onClick = onNavigateToNotifications,
            )
        }
    }
}

@Composable
private fun TeacherClassSummaryCard(
    classLabel: String,
    isHomeroom: Boolean,
    attendanceRate: String,
    pendingAssignmentsCount: String,
    quizzesCount: String,
    materialsCount: String,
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Class,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = classLabel,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PortalPalette.textPrimary(),
                        )
                        Text(
                            text = if (isHomeroom) "Wali Kelas • $materialsCount modul ajar" else "$materialsCount modul ajar tersedia",
                            fontSize = 11.sp,
                            color = PortalPalette.textSecondary(),
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = PortalPalette.textTertiary(),
                    modifier = Modifier.size(18.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StaffMetricTile(
                    label = "Kehadiran",
                    value = attendanceRate,
                    valueColor = accent,
                    modifier = Modifier.weight(1f),
                )
                StaffMetricTile(
                    label = "Tugas Aktif",
                    value = pendingAssignmentsCount,
                    valueColor = PortalPalette.skyAccent(),
                    modifier = Modifier.weight(1f),
                )
                StaffMetricTile(
                    label = "Kuis CBT",
                    value = quizzesCount,
                    valueColor = PortalPalette.amberAccent(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TeacherScheduleAlertCard(
    urgentSession: UrgentTeachingSession,
    onAddMaterial: () -> Unit,
    onCreateAssignment: () -> Unit,
    onCreateQuiz: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val isLive = urgentSession.isLive
    val tint = if (isLive) NeonError else NeonWarning
    val cardBg = if (isDark) tint.copy(alpha = 0.08f) else tint.copy(alpha = 0.06f)
    val cardBorder = tint.copy(alpha = 0.42f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = tint.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = if (isLive) "SESI SEDANG BERLANGSUNG" else "MENGAJAR ${urgentSession.minutesUntilStart} MENIT LAGI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tint,
                        letterSpacing = 0.3.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                Text(
                    text = urgentSession.scheduledTimeStr,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tint,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = urgentSession.subjectName,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PortalPalette.textPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${urgentSession.className} • ${if (isLive) "Lengkapi materi atau evaluasi siswa" else "Siapkan bahan ajar sebelum sesi dimulai"}",
                    fontSize = 11.5.sp,
                    color = PortalPalette.textSecondary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AlertActionButton(
                    label = "+ Materi",
                    accentColor = PortalPalette.amberAccent(),
                    icon = Icons.Default.Book,
                    onClick = onAddMaterial,
                    modifier = Modifier.weight(1f),
                )
                AlertActionButton(
                    label = "+ Tugas",
                    accentColor = PortalPalette.staffAccent(),
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    onClick = onCreateAssignment,
                    modifier = Modifier.weight(1f),
                )
                AlertActionButton(
                    label = "+ Kuis",
                    accentColor = PortalPalette.skyAccent(),
                    icon = Icons.Default.Quiz,
                    onClick = onCreateQuiz,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AlertActionButton(
    label: String,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isDark) accentColor.copy(alpha = 0.14f) else Color.White)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1,
        )
    }
}
