package com.schoolos.android.feature.home

import com.schoolos.android.core.R as CoreR
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.schoolos.android.core.designsystem.*
import com.schoolos.android.domain.model.*
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

fun LazyListScope.studentContent(
    onNavigateToSessions: () -> Unit,
    onNavigateToSessionDetail: (String) -> Unit = {},
    onNavigateToAssignments: () -> Unit,
    onNavigateToAssignmentDetail: (String) -> Unit = {},
    onNavigateToQuizzes: () -> Unit,
    onNavigateToQuizDetail: (String) -> Unit = {},
    onNavigateToGrades: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToDailyQuest: () -> Unit = {},
    onNavigateToMaterialDetail: (String) -> Unit = {},
    onNavigateToAssignmentWithSubject: (String) -> Unit = {},
    onNavigateToQuizWithSubject: (String) -> Unit = {},
    onNavigateToMaterialWithSubject: (String) -> Unit = {},
    nextSessionSubject: String = "-",
    nextSessionRoom: String = "-",
    nextSessionTime: String = "-",
    nextSessionIsLive: Boolean = false,
    todaySessions: List<LearningSession> = emptyList(),
    gradeAverage: String = "-",
    gradeStatus: String = "Belum ada data nilai",
    gradeTrendPoints: List<Float> = emptyList(),
    topGradeSubjects: List<SubjectGradeSummary> = emptyList(),
    studentProgress: Progress? = null,
    progressPercentage: Float = 0f,
    activeReadingHistory: List<BookReadingItem> = emptyList(),
    recommendedSibiBook: LibraryBook? = null,
    onOpenBookReading: (BookReadingItem) -> Unit = {},
    onStartReadingSibi: (LibraryBook) -> Unit = {},
    xpCount: String = "0",
    dailyQuestSummary: DailyQuest? = null,
    assignmentsCount: String = "0",
    materialsCount: String = "0",
    weeklyActivity: WeeklyActivity? = null,
    studentName: String = "",
    studentClass: String = "",
    studentNisn: String = "",
    streakDays: Int = 0,
    studentAssignments: List<Assignment> = emptyList(),
    studentMaterials: List<LearningMaterial> = emptyList(),
    studyTracker: com.schoolos.android.domain.model.StudyTracker? = null,
    activeLiveExams: List<Quiz> = emptyList(),
    onNavigateToActiveQuizzesToday: () -> Unit = onNavigateToQuizzes,
) {
    // ── 0. GREETING HERO BANNER (SOFT BLUE EDITORIAL DESIGN) ─────────────────
    item {
        StudentHeroBannerCard(
            studentName = studentName,
            studentClass = studentClass,
            studentNisn = studentNisn,
            streakDays = streakDays,
            todaySessionsCount = todaySessions.size,
            onNavigateToSessions = onNavigateToSessions,
        )
    }

    if (activeLiveExams.isNotEmpty()) {
        item {
            val isDark = LocalIsDarkTheme.current
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onNavigateToActiveQuizzesToday),
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) Color(0xFF0C2233) else Color(0xFFECFEFF),
                border = BorderStroke(1.2.dp, StudentNeon.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(NeonSuccess.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = NeonSuccess,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${activeLiveExams.size} Ujian Aktif Sedang Berlangsung",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${activeLiveExams.first().title} • Ketuk untuk fokus ke ujian aktif hari ini",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = StudentNeon,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }

    // ── 0.5. MISI GAME TUGAS DARI GURU (TAMPIL HANYA JIKA ADA TUGAS GAME AKTIF) ──
    val activeTeacherGameMissions = studentAssignments.filter {
        it.hasAnyGame &&
            !it.isScheduled &&
            !it.status.equals("submitted", ignoreCase = true) &&
            !it.status.equals("graded", ignoreCase = true)
    }
    if (activeTeacherGameMissions.isNotEmpty()) {
        item {
            val isDark = LocalIsDarkTheme.current
            val cardBg = if (isDark) Color(0xFF111113) else Color.White
            val emeraldTint = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
            val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
            val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
            val firstMission = activeTeacherGameMissions.first()

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (activeTeacherGameMissions.size == 1) {
                            onNavigateToAssignmentDetail(firstMission.id)
                        } else {
                            onNavigateToAssignments()
                        }
                    },
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = BorderStroke(1.2.dp, emeraldTint.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(emeraldTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = emeraldTint) {
                                Text(
                                    text = "MISI GAME DARI GURU",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = emeraldTint.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = "${activeTeacherGameMissions.size} AKTIF",
                                    color = emeraldTint,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }

                        Text(
                            text = if (activeTeacherGameMissions.size == 1) {
                                firstMission.title.ifBlank { "Tugas Game Interaktif" }
                            } else {
                                "${activeTeacherGameMissions.size} Tugas Game Menunggu Dikerjakan"
                            },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${firstMission.subjectName ?: "Penugasan Guru"} • Ketuk untuk langsung bermain",
                            fontSize = 11.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    // ── 1. AKSES CEPAT (4-KOLOM HORIZONTAL MINIMALIS) ────────────────────────
    item {
        StudentQuickActionsRow(
            assignmentsCount = assignmentsCount,
            materialsCount = materialsCount,
            gradeAverage = gradeAverage,
            onNavigateToAssignments = onNavigateToAssignments,
            onNavigateToQuizzes = onNavigateToQuizzes,
            onNavigateToLearning = onNavigateToLearning,
            onNavigateToGrades = onNavigateToGrades,
        )
    }

    // ── 2. JADWAL HARI INI ────────────────────────────────────────────────────
    item {
        StudentTodayScheduleSection(
            todaySessions = todaySessions,
            onNavigateToSessions = onNavigateToSessions,
            onNavigateToSessionDetail = onNavigateToSessionDetail,
        )
    }

    // ── 3. LANJUTKAN MEMBACA ──────────────────────────────────────────────────
    item {
        StudentContinueReadingSection(
            activeReadingHistory = activeReadingHistory,
            recommendedSibiBook = recommendedSibiBook,
            studentMaterials = studentMaterials,
            onOpenBookReading = onOpenBookReading,
            onStartReadingSibi = onStartReadingSibi,
            onNavigateToMaterialDetail = onNavigateToMaterialDetail,
            onNavigateToLearning = onNavigateToLearning,
        )
    }

    // ── 4. PUSAT BELAJAR & TUGAS + MATERI TERTINGGAL ──────────────────────────
    item {
        StudentStudyCenterSection(
            weeklyActivity = weeklyActivity,
            studentAssignments = studentAssignments,
            studentMaterials = studentMaterials,
            activeReadingHistory = activeReadingHistory,
            studyTracker = studyTracker,
            onNavigateToMaterials = onNavigateToLearning,
            onNavigateToAssignments = onNavigateToAssignments,
            onNavigateToQuizzes = onNavigateToQuizzes,
            onNavigateToProgress = onNavigateToProgress,
            onNavigateToAssignmentDetail = onNavigateToAssignmentDetail,
            onNavigateToMaterialDetail = onNavigateToMaterialDetail,
            onNavigateToQuizDetail = onNavigateToQuizDetail,
            onOpenBookReading = onOpenBookReading,
        )
    }

    // ── 5. PERFORMA AKADEMIK ──────────────────────────────────────────────────
    item {
        StudentAcademicPerformanceSection(
            gradeAverage = gradeAverage,
            gradeStatus = gradeStatus,
            gradeTrendPoints = gradeTrendPoints,
            topGradeSubjects = topGradeSubjects,
            studentProgress = studentProgress,
            progressPercentage = progressPercentage,
            onNavigateToGrades = onNavigateToGrades,
            onNavigateToProgress = onNavigateToProgress,
        )
    }

    // ── 6. AKTIVITAS BELAJAR ──────────────────────────────────────────────────
    item {
        StudentWeeklyActivitySection(
            weeklyActivity = weeklyActivity,
            onNavigateToMaterials = onNavigateToLearning,
            onNavigateToAssignments = onNavigateToAssignments,
            onNavigateToQuizzes = onNavigateToQuizzes,
            onNavigateToProgress = onNavigateToProgress,
        )
    }
}

// ── NEW STUDENT HOME DESIGN SECTIONS ─────────────────────────────────────────

@Composable
private fun StudentHeroBannerCard(
    studentName: String,
    studentClass: String,
    studentNisn: String,
    streakDays: Int,
    todaySessionsCount: Int,
    onNavigateToSessions: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val bgBrush = if (isDark) {
        androidx.compose.ui.graphics.Brush.linearGradient(
            listOf(Color(0xFF16171C), Color(0xFF111114))
        )
    } else {
        androidx.compose.ui.graphics.Brush.linearGradient(
            listOf(Color(0xFFFFFFFF), Color(0xFFF1F6FF), Color(0xFFE3ECFF))
        )
    }
    val cardBorder = if (isDark) Color(0xFF24262E) else Color(0xFFDCE8FF)
    val blueAccent = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val pillBg = if (isDark) Color(0xFF1B1D24) else Color.White

    val hour = remember {
        try { LocalTime.now().hour } catch (_: Throwable) { 12 }
    }
    val greeting = when (hour) {
        in 4..10 -> "Selamat pagi"
        in 11..14 -> "Selamat siang"
        in 15..18 -> "Selamat sore"
        else -> "Selamat malam"
    }

    val rawName = studentName.trim().ifBlank { "Siswa" }
    val firstToken = rawName.substringBefore(" ")
    val displayFirstName = firstToken.lowercase().replaceFirstChar { it.uppercase() }

    val isUuidLike = studentClass.contains("-") && studentClass.length >= 32
    val effectiveClass = if (studentClass.isNotBlank() && !isUuidLike) studentClass.uppercase() else "WARGA BELAJAR"
    val effectiveNisn = if (studentNisn.isNotBlank()) {
        if (studentNisn.startsWith("NISN:", ignoreCase = true) || studentNisn.contains(" ") || studentNisn.any { it.isLetter() }) {
            studentNisn
        } else {
            "NISN: $studentNisn"
        }
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 0.dp else 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = blueAccent.copy(alpha = 0.08f),
                spotColor = blueAccent.copy(alpha = 0.14f),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(bgBrush)
            .border(0.8.dp, cardBorder, RoundedCornerShape(24.dp)),
    ) {
        // Subtle ambient corner highlights for executive visual depth
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = blueAccent.copy(alpha = if (isDark) 0.055f else 0.06f),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 0.92f, size.height * 0.14f),
            )
            drawCircle(
                color = blueAccent.copy(alpha = if (isDark) 0.025f else 0.04f),
                radius = size.minDimension * 0.30f,
                center = Offset(size.width * 0.78f, size.height * 0.04f),
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = pillBg,
                    border = if (isDark) BorderStroke(0.6.dp, Color(0xFF2A2D37)) else null,
                    shadowElevation = if (isDark) 0.dp else 2.dp,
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
                                .background(blueAccent)
                        )
                        Text(
                            text = effectiveClass,
                            color = blueAccent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                        )
                    }
                }

                if (effectiveNisn != null) {
                    Text(
                        text = effectiveNisn,
                        color = textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "$greeting,",
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary,
                    letterSpacing = (-0.3).sp,
                )
                Text(
                    text = "$displayFirstName.",
                    fontSize = 25.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = blueAccent,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Siap melanjutkan belajar hari ini?\nCek ringkasan tugas dan jadwalmu di bawah.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = textSecondary,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF1D1912) else Color.White,
                    border = if (isDark) BorderStroke(0.6.dp, Color(0xFFFBBF24).copy(alpha = 0.24f)) else null,
                    shadowElevation = if (isDark) 0.dp else 2.dp,
                ) {
                    Text(
                        text = "✦ Streak $streakDays hari",
                        color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onNavigateToSessions),
                    shape = RoundedCornerShape(10.dp),
                    color = blueAccent.copy(alpha = if (isDark) 0.14f else 0.10f),
                    border = if (isDark) BorderStroke(0.6.dp, blueAccent.copy(alpha = 0.28f)) else null,
                    shadowElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "$todaySessionsCount sesi hari ini",
                            color = blueAccent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = blueAccent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentQuickActionsRow(
    assignmentsCount: String,
    materialsCount: String,
    gradeAverage: String,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToGrades: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val tileBg = if (isDark) Color(0xFF14161D) else Color.White
    val tileBorder = if (isDark) Color(0xFF232632) else Color(0xFFF1F5F9)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val assSub = if (assignmentsCount.isNotBlank() && assignmentsCount != "0") "$assignmentsCount Tugas" else "0 Tugas"
    val matSub = if (materialsCount.isNotBlank() && materialsCount != "0") "$materialsCount Modul" else "0 Modul"
    val gradeSub = if (gradeAverage.isNotBlank() && gradeAverage != "-" && gradeAverage != "0.0") "Nilai $gradeAverage" else "Triwulan"

    data class QuickAction(
        val label: String,
        val sub: String,
        val iconRes: Int,
        val accent: Color,
        val onClick: () -> Unit,
    )

    val actions = listOf(
        QuickAction(
            label = "Tugas",
            sub = assSub,
            iconRes = CoreR.drawable.ic_modern_tasks,
            accent = if (isDark) Color(0xFF38BDF8) else Color(0xFF2563EB),
            onClick = onNavigateToAssignments,
        ),
        QuickAction(
            label = "Kuis & Ujian",
            sub = "CBT Online",
            iconRes = CoreR.drawable.ic_modern_clock,
            accent = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
            onClick = onNavigateToQuizzes,
        ),
        QuickAction(
            label = "Materi",
            sub = matSub,
            iconRes = CoreR.drawable.ic_modern_book,
            accent = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED),
            onClick = onNavigateToLearning,
        ),
        QuickAction(
            label = "Rapor",
            sub = gradeSub,
            iconRes = CoreR.drawable.ic_modern_grades,
            accent = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
            onClick = onNavigateToGrades,
        ),
    )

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
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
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
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = action.sub,
                        fontSize = 10.sp,
                        color = textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentSectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = "Lihat semua",
    onActionClick: (() -> Unit)? = null,
) {
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val blueAccent = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)

    Row(
        modifier = Modifier.fillMaxWidth(),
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
                color = textPrimary,
                letterSpacing = (-0.2).sp,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = textSecondary,
                    lineHeight = 15.sp,
                )
            }
        }

        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionText,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = blueAccent,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun StudentContinueReadingSection(
    activeReadingHistory: List<BookReadingItem>,
    recommendedSibiBook: LibraryBook?,
    studentMaterials: List<LearningMaterial>,
    onOpenBookReading: (BookReadingItem) -> Unit,
    onStartReadingSibi: (LibraryBook) -> Unit,
    onNavigateToMaterialDetail: (String) -> Unit,
    onNavigateToLearning: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val blueAccent = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val trackBg = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)

    val currentBook = activeReadingHistory.firstOrNull()
    val fallbackMat = remember(studentMaterials) {
        studentMaterials.firstOrNull { !it.isCompleted } ?: studentMaterials.firstOrNull()
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudentSectionHeader(
            title = "Lanjutkan membaca",
            actionText = "Lihat semua",
            onActionClick = onNavigateToLearning,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable {
                    when {
                        currentBook != null -> onOpenBookReading(currentBook)
                        recommendedSibiBook != null -> onStartReadingSibi(recommendedSibiBook)
                        fallbackMat != null -> onNavigateToMaterialDetail(fallbackMat.id)
                        else -> onNavigateToLearning()
                    }
                },
            shape = RoundedCornerShape(18.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            shadowElevation = 0.dp,
        ) {
            when {
                currentBook != null -> {
                    val pctFloat = currentBook.progressPercentage.coerceIn(0.05f, 1f)
                    val pctInt = (currentBook.progressPercentage * 100).toInt().coerceIn(0, 100)
                    val overlineSubj = (currentBook.subjectName ?: "MODUL BACAAN").uppercase()
                    val formatBadge = if (currentBook.title.contains("audio", ignoreCase = true)) "BUKU AUDIO" else "BUKU DIGITAL"
                    val normalizedTitle = currentBook.title.trim().lowercase()
                    val fallbackMatThumb = remember(currentBook.id, currentBook.materialId, currentBook.title, studentMaterials) {
                        studentMaterials.firstOrNull { mat ->
                            (mat.id == (currentBook.materialId ?: currentBook.id) ||
                                mat.id == currentBook.id ||
                                mat.title.trim().lowercase() == normalizedTitle) &&
                                !mat.thumbnailUrl.isNullOrBlank()
                        }?.thumbnailUrl
                    }
                    val resolvedBookCover = currentBook.coverUrl?.takeIf { it.isNotBlank() } ?: fallbackMatThumb

                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ModuleThumbnailBox(
                            thumbnailUrl = resolvedBookCover,
                            fallbackIconRes = CoreR.drawable.ic_modern_book,
                            accentColor = blueAccent,
                            width = 112.dp,
                            height = 76.dp,
                            cornerRadius = 12.dp,
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "$overlineSubj • $formatBadge",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = blueAccent,
                                letterSpacing = 0.3.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = currentBook.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                lineHeight = 19.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Halaman ${currentBook.currentPage} dari ${currentBook.totalPages}\nCapaian $pctInt%",
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = textSecondary,
                            )
                            Spacer(Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { pctFloat },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = blueAccent,
                                trackColor = trackBg,
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Lanjut membaca",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blueAccent,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = blueAccent,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }
                recommendedSibiBook != null -> {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ModuleThumbnailBox(
                            thumbnailUrl = recommendedSibiBook.coverUrl,
                            fallbackIconRes = CoreR.drawable.ic_modern_book,
                            accentColor = blueAccent,
                            width = 112.dp,
                            height = 76.dp,
                            cornerRadius = 12.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${(recommendedSibiBook.subjectName ?: "KURIKULUM MERDEKA").uppercase()} • REKOMENDASI SIBI",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = blueAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = recommendedSibiBook.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                lineHeight = 19.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${recommendedSibiBook.totalPages} Halaman tersedia",
                                fontSize = 11.5.sp,
                                color = textSecondary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Mulai membaca",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blueAccent,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = blueAccent,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }
                fallbackMat != null -> {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val isVideo = fallbackMat.materialType == MaterialType.VIDEO
                        ModuleThumbnailBox(
                            thumbnailUrl = fallbackMat.thumbnailUrl,
                            fallbackIconRes = if (isVideo) CoreR.drawable.ic_modern_video else CoreR.drawable.ic_modern_book,
                            accentColor = blueAccent,
                            width = 112.dp,
                            height = 76.dp,
                            cornerRadius = 12.dp,
                            showVideoPlayOverlay = isVideo,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${fallbackMat.subject.uppercase()} • MODUL TERBARU",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = blueAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = fallbackMat.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                lineHeight = 19.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = fallbackMat.teacherName?.let { "Guru pengampu: $it" } ?: "Modul siap dipelajari",
                                fontSize = 11.5.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Buka modul",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blueAccent,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = blueAccent,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(blueAccent.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = blueAccent,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Belum ada modul dibuka",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                            )
                            Text(
                                text = "Buka perpustakaan digital & modul pembelajaran untuk mulai belajar.",
                                fontSize = 11.5.sp,
                                color = textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentTodayScheduleSection(
    todaySessions: List<LearningSession>,
    onNavigateToSessions: () -> Unit,
    onNavigateToSessionDetail: (String) -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val dividerColor = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val blueAccent = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudentSectionHeader(
            title = "Jadwal hari ini",
            subtitle = "${todaySessions.size} sesi terjadwal hari ini",
            actionText = "Lihat semua",
            onActionClick = onNavigateToSessions,
        )

        if (todaySessions.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onNavigateToSessions),
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                shadowElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF18181B) else Color(0xFFF1F5F9)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "Tidak ada sesi kelas terjadwal hari ini.",
                        fontSize = 12.5.sp,
                        color = textSecondary,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                todaySessions.take(3).forEach { session ->
                    val title = session.subjectName?.takeIf { it.isNotBlank() }
                        ?: session.notes?.substringBefore(" • ")?.takeIf { it.isNotBlank() }
                        ?: "Mata Pelajaran"
                    val time = formatSessionTime(session.scheduledAt ?: session.startedAt)
                    val teacher = session.notes?.substringAfter(" • ")?.substringBefore(" (")?.trim().orEmpty()
                    val subText = if (teacher.isNotBlank()) "Kelas Pembelajaran • $teacher" else "Kelas Pembelajaran"

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onNavigateToSessionDetail(session.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                        shadowElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.width(44.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = time,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blueAccent,
                                )
                                Text(
                                    text = "WIB",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textSecondary,
                                )
                            }

                            Spacer(Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(dividerColor)
                            )
                            Spacer(Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = subText,
                                    fontSize = 11.5.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class StudentCenterTrackerCardItem(
    val id: String,
    val title: String,
    val subjectName: String,
    val category: String, // "MATERIAL", "ASSIGNMENT", "QUIZ"
    val thumbnailUrl: String? = null,
    val isVideo: Boolean = false,
    val teacherName: String? = null,
    val timestampDisplay: String,
    val statusBadge: String,
    val badgeBg: Color,
    val badgeTextColor: Color,
    val accentColor: Color,
    val progressPercent: Int? = null,
    val actionLabel: String,
    val rawBook: BookReadingItem? = null,
)

private fun formatStudyTrackerTimestamp(dateIso: String?, fallbackLabel: String): String {
    if (!dateIso.isNullOrBlank()) {
        val formatted = com.schoolos.android.core.common.formatPublishTimestamp(dateIso)
        if (formatted.isNotBlank()) {
            // e.g. "27 Nov 2026, 13:59 WIB" -> "Rilis • 27 Nov • 13:59 WIB"
            val prefix = when {
                fallbackLabel.startsWith("Tenggat", ignoreCase = true) -> "Tenggat"
                fallbackLabel.startsWith("Selesai", ignoreCase = true) -> "Selesai"
                fallbackLabel.startsWith("Terkirim", ignoreCase = true) -> "Terkirim"
                fallbackLabel.startsWith("Dikerjakan", ignoreCase = true) -> "Dikerjakan"
                fallbackLabel.startsWith("Jadwal", ignoreCase = true) -> "Jadwal"
                else -> "Rilis"
            }
            val cleanPart = formatted
                .replace(Regex("""\s+20\d{2},\s*"""), " • ")
                .replace(", ", " • ")
            return "$prefix • $cleanPart"
        }
    }
    return fallbackLabel.ifBlank { "Rilis terbaru" }
}

@Composable
private fun StudentStudyCenterSection(
    weeklyActivity: WeeklyActivity?,
    studentAssignments: List<Assignment>,
    studentMaterials: List<LearningMaterial>,
    activeReadingHistory: List<BookReadingItem>,
    studyTracker: com.schoolos.android.domain.model.StudyTracker?,
    onNavigateToMaterials: () -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToAssignmentDetail: (String) -> Unit,
    onNavigateToMaterialDetail: (String) -> Unit,
    onNavigateToQuizDetail: (String) -> Unit,
    onOpenBookReading: (BookReadingItem) -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val blueAccent = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)

    var activeTab by remember { mutableStateOf("missed") }
    var showAllItems by remember(activeTab) { mutableStateOf(false) }

    val materialById = remember(studentMaterials) { studentMaterials.associateBy { it.id } }
    val assignmentById = remember(studentAssignments) { studentAssignments.associateBy { it.id } }
    val bookById = remember(activeReadingHistory) { activeReadingHistory.associateBy { it.materialId ?: it.id } }

    fun StudyTrackerItem.toCardItem(tabKey: String): StudentCenterTrackerCardItem {
        val mat = materialById[id]
        val asg = assignmentById[id]
        val book = bookById[id] ?: activeReadingHistory.firstOrNull { it.id == id }
        val thumb = thumbnailUrl?.takeIf { it.isNotBlank() } ?: mat?.thumbnailUrl ?: asg?.thumbnailUrl ?: book?.coverUrl
        val isVideo = mat?.materialType == MaterialType.VIDEO || subType.equals("VIDEO", ignoreCase = true)
        val teacher = teacherName?.takeIf { it.isNotBlank() }
            ?: mat?.teacherName?.takeIf { it.isNotBlank() }
            ?: asg?.teacherName?.takeIf { it.isNotBlank() }

        val accent = when (badgeVariant.lowercase()) {
            "success" -> if (isDark) Color(0xFF34D399) else Color(0xFF16A34A)
            "danger" -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
            "info" -> blueAccent
            else -> if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
        }
        val bBg = when (badgeVariant.lowercase()) {
            "success" -> if (isDark) Color(0xFF0A2B1D) else Color(0xFFDCFCE7)
            "danger" -> if (isDark) Color(0xFF2B1215) else Color(0xFFFEE2E2)
            "info" -> if (isDark) Color(0xFF0F2540) else Color(0xFFE0F2FE)
            else -> if (isDark) Color(0xFF2B1F09) else Color(0xFFFEF3C7)
        }
        val actionLabel = when (itemType.uppercase()) {
            "MATERIAL" -> when (tabKey) {
                "history" -> "Baca Lagi"
                "in_progress" -> if ((progressPercent ?: 0) > 0) "Lanjutkan" else "Buka Materi"
                else -> "Buka Materi"
            }
            "ASSIGNMENT" -> when (tabKey) {
                "in_progress" -> if (statusBadge.contains("Perbaikan", ignoreCase = true)) "Perbaiki Tugas" else "Kirimkan"
                "missed" -> "Kirimkan"
                else -> "Lihat Tugas"
            }
            "QUIZ" -> when (tabKey) {
                "in_progress" -> if (statusBadge.contains("Berlangsung", ignoreCase = true)) "Lanjut Ujian" else "Ikuti Kuis"
                "missed" -> "Ikuti Kuis"
                else -> "Hasil Kuis"
            }
            else -> "Buka Materi"
        }
        return StudentCenterTrackerCardItem(
            id = id,
            title = title,
            subjectName = subjectName,
            category = itemType.uppercase(),
            thumbnailUrl = thumb,
            isVideo = isVideo,
            teacherName = teacher,
            timestampDisplay = formatStudyTrackerTimestamp(dateIso ?: mat?.createdAt ?: asg?.dueAt, timestampLabel),
            statusBadge = statusBadge,
            badgeBg = bBg,
            badgeTextColor = accent,
            accentColor = accent,
            progressPercent = progressPercent,
            actionLabel = actionLabel,
            rawBook = book,
        )
    }

    val todayIso = remember {
        try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            }.format(Date())
        } catch (_: Exception) { "" }
    }

    val missedItems = remember(studyTracker, studentAssignments, studentMaterials, todayIso, isDark) {
        if (studyTracker != null) {
            return@remember studyTracker.missed.items.map { it.toCardItem("missed") }
        }
        val list = mutableListOf<StudentCenterTrackerCardItem>()
        studentMaterials.filter { !it.isCompleted }.forEach { m ->
            list.add(
                StudentCenterTrackerCardItem(
                    id = m.id,
                    title = m.title,
                    subjectName = m.subject,
                    category = "MATERIAL",
                    thumbnailUrl = m.thumbnailUrl,
                    isVideo = m.materialType == MaterialType.VIDEO,
                    teacherName = m.teacherName,
                    timestampDisplay = formatStudyTrackerTimestamp(m.releaseAt ?: m.createdAt, "Rilis terbaru"),
                    statusBadge = "Belum Dibuka",
                    badgeBg = if (isDark) Color(0xFF2B1F09) else Color(0xFFFEF3C7),
                    badgeTextColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                    accentColor = blueAccent,
                    actionLabel = "Buka Materi",
                )
            )
        }
        studentAssignments.filter { a ->
            val notDone = !a.status.equals("submitted", true) && !a.status.equals("graded", true)
            val due = a.dueAt?.take(10) ?: ""
            notDone && due.isNotBlank() && due < todayIso
        }.forEach { a ->
            list.add(
                StudentCenterTrackerCardItem(
                    id = a.id,
                    title = a.title,
                    subjectName = a.subjectName ?: "Mata Pelajaran",
                    category = "ASSIGNMENT",
                    thumbnailUrl = a.thumbnailUrl,
                    teacherName = a.teacherName,
                    timestampDisplay = formatStudyTrackerTimestamp(a.dueAt, "Tenggat lewat"),
                    statusBadge = "Lewat Tenggat",
                    badgeBg = if (isDark) Color(0xFF2B1215) else Color(0xFFFEE2E2),
                    badgeTextColor = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                    accentColor = Color(0xFFDC2626),
                    actionLabel = "Kirimkan",
                )
            )
        }
        list
    }

    val inProgressItems = remember(studyTracker, activeReadingHistory, studentAssignments, todayIso, isDark) {
        if (studyTracker != null) {
            return@remember studyTracker.inProgress.items.map { it.toCardItem("in_progress") }
        }
        val list = mutableListOf<StudentCenterTrackerCardItem>()
        studentAssignments.filter { a ->
            val notDone = !a.status.equals("submitted", true) && !a.status.equals("graded", true)
            val due = a.dueAt?.take(10) ?: ""
            notDone && (due.isBlank() || due >= todayIso)
        }.forEach { a ->
            list.add(
                StudentCenterTrackerCardItem(
                    id = a.id,
                    title = a.title,
                    subjectName = a.subjectName ?: "Mata Pelajaran",
                    category = "ASSIGNMENT",
                    thumbnailUrl = a.thumbnailUrl,
                    teacherName = a.teacherName,
                    timestampDisplay = formatStudyTrackerTimestamp(a.dueAt, "Tugas Aktif"),
                    statusBadge = "Belum Dikerjakan",
                    badgeBg = if (isDark) Color(0xFF2B1F09) else Color(0xFFFEF3C7),
                    badgeTextColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                    accentColor = blueAccent,
                    actionLabel = "Kirimkan",
                )
            )
        }
        list
    }

    val historyItems = remember(studyTracker, weeklyActivity, studentAssignments, isDark) {
        if (studyTracker != null) {
            return@remember studyTracker.history.items.map { it.toCardItem("history") }
        }
        studentAssignments.filter { it.status.equals("submitted", true) || it.status.equals("graded", true) }.map { a ->
            StudentCenterTrackerCardItem(
                id = a.id,
                title = a.title,
                subjectName = a.subjectName ?: "Mata Pelajaran",
                category = "ASSIGNMENT",
                thumbnailUrl = a.thumbnailUrl,
                teacherName = a.teacherName,
                timestampDisplay = formatStudyTrackerTimestamp(a.updatedAt, "Terkirim"),
                statusBadge = if (a.status.equals("graded", true)) "Dinilai Guru" else "Sudah Dikumpulkan",
                badgeBg = if (isDark) Color(0xFF0A2B1D) else Color(0xFFDCFCE7),
                badgeTextColor = if (isDark) Color(0xFF34D399) else Color(0xFF16A34A),
                accentColor = Color(0xFF16A34A),
                actionLabel = "Lihat Tugas",
            )
        }
    }

    val missedCount = studyTracker?.missed?.totalCount ?: missedItems.size
    val inProgressCount = studyTracker?.inProgress?.totalCount ?: inProgressItems.size
    val historyCount = studyTracker?.history?.totalCount ?: historyItems.size

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudentSectionHeader(
            title = "Pusat belajar & tugas",
            subtitle = "Semua materi dan tugas dalam satu tempat.",
            actionText = null,
        )

        // 3 Summary Tiles: Terlewat | Belum selesai | Riwayat belajar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StudyCenterSummaryTile(
                count = missedCount,
                label = "Terlewat",
                selected = activeTab == "missed",
                selectedBg = if (isDark) Color(0xFF2B1215) else Color(0xFFFDECEB),
                selectedBorder = if (isDark) Color(0xFF7F1D1D) else Color(0xFFFECACA),
                selectedCountColor = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                modifier = Modifier.weight(1f),
                onClick = { activeTab = "missed" },
            )
            StudyCenterSummaryTile(
                count = inProgressCount,
                label = "Belum selesai",
                selected = activeTab == "in_progress",
                selectedBg = if (isDark) Color(0xFF2D1F08) else Color(0xFFFEF3C7),
                selectedBorder = if (isDark) Color(0xFF78350F) else Color(0xFFFDE68A),
                selectedCountColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                modifier = Modifier.weight(1f),
                onClick = { activeTab = "in_progress" },
            )
            StudyCenterSummaryTile(
                count = historyCount,
                label = "Riwayat belajar",
                selected = activeTab == "history",
                selectedBg = if (isDark) Color(0xFF0A2B1D) else Color(0xFFDCFCE7),
                selectedBorder = if (isDark) Color(0xFF14532D) else Color(0xFFBBF7D0),
                selectedCountColor = if (isDark) Color(0xFF34D399) else Color(0xFF16A34A),
                modifier = Modifier.weight(1f),
                onClick = { activeTab = "history" },
            )
        }

        val currentItems = when (activeTab) {
            "missed" -> missedItems
            "in_progress" -> inProgressItems
            else -> historyItems
        }
        val currentTotalCount = when (activeTab) {
            "missed" -> missedCount
            "in_progress" -> inProgressCount
            else -> historyCount
        }
        val sectionTitle = when (activeTab) {
            "missed" -> "Materi tertinggal"
            "in_progress" -> "Belum selesai"
            else -> "Riwayat belajar"
        }
        val sectionDesc = when (activeTab) {
            "missed" -> "Materi sebelum hari ini, tugas lewat tenggat, dan kuis yang terlewat. Materi belum pernah dibuka; klik untuk membaca modul."
            "in_progress" -> "Materi yang sedang dipelajari, tugas aktif/revisi guru, serta kuis aktif yang belum diselesaikan."
            else -> "Materi yang sudah tuntas dipelajari serta tugas dan kuis yang telah dikerjakan."
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = sectionTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
            )
            Text(
                text = sectionDesc,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = textSecondary,
            )
        }

        if (currentItems.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                shadowElevation = 0.dp,
            ) {
                Text(
                    text = when (activeTab) {
                        "missed" -> "Hebat! Tidak ada materi atau tugas yang terlewat."
                        "in_progress" -> "Semua materi dan tugas yang dimulai sudah diselesaikan."
                        else -> "Belum ada riwayat aktivitas belajar yang tercatat."
                    },
                    fontSize = 12.sp,
                    color = textSecondary,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            val visibleItems = if (showAllItems) currentItems else currentItems.take(5)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visibleItems.forEach { item ->
                    val fallbackRes = when {
                        item.isVideo -> CoreR.drawable.ic_modern_video
                        item.category == "ASSIGNMENT" -> CoreR.drawable.ic_modern_tasks
                        item.category == "QUIZ" -> CoreR.drawable.ic_modern_quiz
                        else -> CoreR.drawable.ic_modern_book
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                when (item.category) {
                                    "MATERIAL" -> {
                                        if (item.rawBook != null) onOpenBookReading(item.rawBook)
                                        else onNavigateToMaterialDetail(item.id)
                                    }
                                    "ASSIGNMENT" -> onNavigateToAssignmentDetail(item.id)
                                    "QUIZ" -> onNavigateToQuizDetail(item.id)
                                    else -> onNavigateToProgress()
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                        shadowElevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ModuleThumbnailBox(
                                    thumbnailUrl = item.thumbnailUrl,
                                    fallbackIconRes = fallbackRes,
                                    accentColor = item.accentColor,
                                    width = 112.dp,
                                    height = 76.dp,
                                    cornerRadius = 12.dp,
                                    showVideoPlayOverlay = item.isVideo,
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = item.subjectName,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = blueAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary,
                                        lineHeight = 18.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.timestampDisplay,
                                        fontSize = 11.sp,
                                        color = textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!item.teacherName.isNullOrBlank()) {
                                        Text(
                                            text = "Guru pengampu: ${item.teacherName}",
                                            fontSize = 11.sp,
                                            color = textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = item.badgeBg,
                                    shadowElevation = 0.dp,
                                ) {
                                    Text(
                                        text = item.statusBadge,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = item.badgeTextColor,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = item.actionLabel,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = blueAccent,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = blueAccent,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (currentTotalCount > 5 || currentItems.size > 5) {
                    val ctaBg = if (isDark) Color(0xFF0F2540) else Color(0xFFEEF4FF)
                    val ctaBorder = if (isDark) Color(0xFF1E3A5F) else Color(0xFFDBEAFE)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (currentItems.size > 5) {
                                    showAllItems = !showAllItems
                                } else if (activeTab == "missed" && missedItems.any { it.category == "MATERIAL" }) {
                                    onNavigateToMaterials()
                                } else {
                                    onNavigateToAssignments()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = ctaBg,
                        border = BorderStroke(1.dp, ctaBorder),
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            text = if (showAllItems) "Tampilkan Lebih Sedikit" else "Lihat Semua ($currentTotalCount)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = blueAccent,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyCenterSummaryTile(
    count: Int,
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedBorder: Color,
    selectedCountColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val defaultBg = if (isDark) Color(0xFF111113) else Color.White
    val defaultBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) selectedBg else defaultBg,
        border = BorderStroke(1.dp, if (selected) selectedBorder else defaultBorder),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "$count",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) selectedCountColor else textPrimary,
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) selectedCountColor else textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StudentAcademicPerformanceSection(
    gradeAverage: String,
    gradeStatus: String,
    gradeTrendPoints: List<Float>,
    topGradeSubjects: List<SubjectGradeSummary>,
    studentProgress: Progress?,
    progressPercentage: Float,
    onNavigateToGrades: () -> Unit,
    onNavigateToProgress: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerBg = if (isDark) Color(0xFF16171C) else Color(0xFFF8FAFC)
    val innerBorder = if (isDark) Color(0xFF24262E) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val blueAccent = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val emeraldAccent = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val amberAccent = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val trackColor = if (isDark) Color(0xFF23252E) else Color(0xFFE2E8F0)

    val avgNum = gradeAverage.toDoubleOrNull() ?: 0.0
    val hasGrade = gradeAverage != "-" && avgNum > 0.0
    val readinessPct = (progressPercentage * 100f).toInt().coerceIn(0, 100)
    val targetSweep = if (hasGrade) (avgNum / 100.0).toFloat().coerceIn(0.04f, 1f) else progressPercentage.coerceIn(0.04f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "academicSweep",
    )

    val predicateLabel = when {
        !hasGrade -> "Progres Belajar $readinessPct%"
        avgNum >= 85.0 -> "Sangat Baik"
        avgNum >= 75.0 -> "Tuntas KKTP"
        else -> "Perlu Penguatan"
    }
    val predicateColor = when {
        !hasGrade -> blueAccent
        avgNum >= 85.0 -> emeraldAccent
        avgNum >= 75.0 -> blueAccent
        else -> amberAccent
    }
    val letterPredicate = when {
        !hasGrade -> "$readinessPct%"
        avgNum >= 88.0 -> "A"
        avgNum >= 78.0 -> "B"
        avgNum >= 68.0 -> "C"
        else -> "D"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudentSectionHeader(
            title = "Performa akademik",
            subtitle = if (hasGrade) "Rata-rata rapor & ketuntasan modul" else "Ringkasan kesiapan evaluasi semester",
            actionText = "Lihat semua",
            onActionClick = onNavigateToGrades,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDark) 0.dp else 8.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = blueAccent.copy(alpha = 0.06f),
                    spotColor = blueAccent.copy(alpha = 0.12f),
                )
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onNavigateToGrades),
            shape = RoundedCornerShape(22.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Top pill strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = blueAccent.copy(alpha = if (isDark) 0.14f else 0.10f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                                contentDescription = null,
                                tint = blueAccent,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "CAPAIAN SEMESTER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = blueAccent,
                                letterSpacing = 0.4.sp,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = predicateColor.copy(alpha = if (isDark) 0.14f else 0.10f),
                        border = BorderStroke(0.6.dp, predicateColor.copy(alpha = 0.25f)),
                    ) {
                        Text(
                            text = predicateLabel,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = predicateColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }

                // Main Score + Radial Mastery Ring Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (hasGrade) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = String.format(Locale.US, "%.1f", avgNum),
                                    fontSize = 34.sp,
                                    lineHeight = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = textPrimary,
                                    letterSpacing = (-1).sp,
                                )
                                Text(
                                    text = " / 100",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textSecondary,
                                    modifier = Modifier.padding(bottom = 5.dp, start = 2.dp),
                                )
                            }
                            Text(
                                text = gradeStatus.ifBlank { "${topGradeSubjects.size} mapel terevaluasi" },
                                fontSize = 12.sp,
                                color = textSecondary,
                            )
                        } else {
                            Text(
                                text = "Menunggu Nilai Rapor",
                                fontSize = 17.5.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary,
                                letterSpacing = (-0.3).sp,
                            )
                            Text(
                                text = "Rekap nilai semester tampil otomatis setelah guru menuntaskan koreksi.",
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = textSecondary,
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Box(
                        modifier = Modifier.size(72.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 7.dp.toPx()
                            val pad = strokeW / 2f
                            val arcSize = Size(size.width - strokeW, size.height - strokeW)
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(blueAccent, predicateColor, blueAccent)
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * animatedSweep,
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = letterPredicate,
                                fontSize = if (hasGrade) 20.sp else 15.sp,
                                fontWeight = FontWeight.Black,
                                color = textPrimary,
                            )
                            Text(
                                text = if (hasGrade) "Predikat" else "Siap",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textSecondary,
                            )
                        }
                    }
                }

                // Trend Sparkline when multiple evaluations exist, else 3-tile Academic Readiness Matrix
                if (hasGrade && gradeTrendPoints.size >= 2) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = innerBg,
                        border = BorderStroke(0.8.dp, innerBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Grafik Tren Evaluasi",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                )
                                val maxScore = gradeTrendPoints.maxOrNull()?.toInt() ?: 100
                                Text(
                                    text = "Tertinggi $maxScore",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = emeraldAccent,
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                val pts = gradeTrendPoints.takeLast(8)
                                val minV = (pts.minOrNull() ?: 0f).coerceAtLeast(0f)
                                val maxV = (pts.maxOrNull() ?: 100f).coerceAtLeast(minV + 10f)
                                val stepX = if (pts.size > 1) size.width / (pts.size - 1) else size.width
                                val linePath = Path()
                                val fillPath = Path()
                                val offsets = pts.mapIndexed { idx, v ->
                                    val x = idx * stepX
                                    val norm = ((v - minV) / (maxV - minV)).coerceIn(0f, 1f)
                                    val y = size.height - 6.dp.toPx() - norm * (size.height - 12.dp.toPx())
                                    Offset(x, y)
                                }
                                offsets.forEachIndexed { idx, pt ->
                                    if (idx == 0) {
                                        linePath.moveTo(pt.x, pt.y)
                                        fillPath.moveTo(pt.x, size.height)
                                        fillPath.lineTo(pt.x, pt.y)
                                    } else {
                                        val prev = offsets[idx - 1]
                                        val midX = (prev.x + pt.x) / 2f
                                        linePath.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                                        fillPath.cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                                    }
                                }
                                offsets.lastOrNull()?.let { last ->
                                    fillPath.lineTo(last.x, size.height)
                                    fillPath.close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        listOf(blueAccent.copy(alpha = 0.24f), Color.Transparent)
                                    ),
                                )
                                drawPath(
                                    path = linePath,
                                    color = blueAccent,
                                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                                offsets.forEach { pt ->
                                    drawCircle(color = blueAccent, radius = 3.5.dp.toPx(), center = pt)
                                }
                            }
                        }
                    }
                } else {
                    val matLabel = studentProgress?.let { "${it.lessonCompleted}/${it.lessonTotal}" } ?: "Aktif"
                    val taskLabel = studentProgress?.let { "${it.assignmentCompleted}/${it.assignmentTotal}" } ?: "Aktif"
                    val quizLabel = studentProgress?.let { "${it.quizCompleted}/${it.quizTotal}" } ?: "Siap"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AcademicMiniStatTile("Materi", matLabel, blueAccent, innerBg, innerBorder, textPrimary, textSecondary, Modifier.weight(1f))
                        AcademicMiniStatTile("Tugas", taskLabel, emeraldAccent, innerBg, innerBorder, textPrimary, textSecondary, Modifier.weight(1f))
                        AcademicMiniStatTile("Kuis CBT", quizLabel, amberAccent, innerBg, innerBorder, textPrimary, textSecondary, Modifier.weight(1f))
                    }
                }

                // Top subject bars when available
                if (topGradeSubjects.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Mata Pelajaran Teratas",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textSecondary,
                        )
                        topGradeSubjects.take(3).forEach { subj ->
                            val scoreInt = subj.finalScore.toInt()
                            val subjBarFrac = (subj.finalScore / 100.0).toFloat().coerceIn(0.05f, 1f)
                            val barCol = if (scoreInt >= 80) emeraldAccent else blueAccent
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = innerBg,
                                border = BorderStroke(0.8.dp, innerBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(
                                            text = subj.subjectName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(trackColor),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(subjBarFrac)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(barCol),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$scoreInt",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = barCol,
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = innerBorder, thickness = 0.8.dp)

                // Footer Navigation Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (hasGrade) "Ketuk untuk transkrip lengkap" else "Lihat perkembangan belajar",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary,
                    )
                    Surface(
                        onClick = if (hasGrade) onNavigateToGrades else onNavigateToProgress,
                        shape = RoundedCornerShape(10.dp),
                        color = blueAccent.copy(alpha = if (isDark) 0.16f else 0.10f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (hasGrade) "Buka Rapor" else "Detail Progres",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = blueAccent,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = blueAccent,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademicMiniStatTile(
    label: String,
    value: String,
    dotColor: Color,
    bg: Color,
    border: Color,
    textPrimary: Color,
    textSecondary: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(13.dp),
        color = bg,
        border = BorderStroke(0.8.dp, border),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
                Text(
                    text = label,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textSecondary,
                    maxLines = 1,
                )
            }
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StudentWeeklyActivitySection(
    weeklyActivity: WeeklyActivity?,
    onNavigateToMaterials: () -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToProgress: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerBg = if (isDark) Color(0xFF16171C) else Color(0xFFF8FAFC)
    val innerBorder = if (isDark) Color(0xFF24262E) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val blueAccent = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val emeraldAccent = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val violetAccent = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
    val barTrack = if (isDark) Color(0xFF23252E) else Color(0xFFE2E8F0)

    val days = remember(weeklyActivity) {
        val loaded = weeklyActivity?.days.orEmpty()
        if (loaded.isNotEmpty()) {
            loaded.take(6)
        } else {
            val todayDow = try {
                java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta")).dayOfWeek.value
            } catch (_: Throwable) { 5 }
            listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu").mapIndexed { idx, name ->
                DailyActivityStat(
                    date = "",
                    dayName = name,
                    dayShort = name.take(3),
                    dayNumber = idx + 1,
                    isToday = (idx + 1) == todayDow,
                    materialsCount = 0,
                    assignmentsCount = 0,
                    quizzesCount = 0,
                    totalCount = 0,
                    activities = emptyList(),
                )
            }
        }
    }

    val totalWeekActivities = remember(days, weeklyActivity) {
        weeklyActivity?.totalActivities ?: days.sumOf { it.totalCount }
    }
    val activeDaysCount = remember(days) { days.count { it.totalCount > 0 } }
    val totalMaterials = remember(days) { days.sumOf { it.materialsCount } }
    val totalAssignments = remember(days) { days.sumOf { it.assignmentsCount } }
    val totalQuizzes = remember(days) { days.sumOf { it.quizzesCount } }
    val maxDayCount = remember(days) { (days.maxOfOrNull { it.totalCount } ?: 0).coerceAtLeast(1) }

    val defaultIdx = remember(days) {
        days.indexOfFirst { it.isToday }.coerceAtLeast(0)
    }
    var selectedDayIndex by remember(days) { mutableIntStateOf(defaultIdx) }
    val currentDay = days.getOrNull(selectedDayIndex) ?: days.first()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudentSectionHeader(
            title = "Aktivitas belajar",
            subtitle = "Log interaktif keterlibatan belajar mingguan",
            actionText = "Lihat semua",
            onActionClick = onNavigateToProgress,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDark) 0.dp else 8.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = blueAccent.copy(alpha = 0.06f),
                    spotColor = blueAccent.copy(alpha = 0.12f),
                ),
            shape = RoundedCornerShape(22.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Weekly Analytics Summary Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "LOG PEKAN BERJALAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = blueAccent,
                            letterSpacing = 0.4.sp,
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$totalWeekActivities",
                                fontSize = 26.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = textPrimary,
                            )
                            Text(
                                text = " aktivitas",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textSecondary,
                                modifier = Modifier.padding(bottom = 3.dp),
                            )
                        }
                        Text(
                            text = if (activeDaysCount > 0) "$activeDaysCount hari aktif minggu ini" else "Belum ada aktivitas tercatat minggu ini",
                            fontSize = 11.sp,
                            color = textSecondary,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityBreakdownPill("M", totalMaterials, violetAccent, innerBg, innerBorder)
                        ActivityBreakdownPill("T", totalAssignments, blueAccent, innerBg, innerBorder)
                        ActivityBreakdownPill("K", totalQuizzes, emeraldAccent, innerBg, innerBorder)
                    }
                }

                // 6-Day Proportional Interactive Bar Selector
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = innerBg,
                    border = BorderStroke(0.8.dp, innerBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        days.forEachIndexed { index, day ->
                            val isSelected = index == selectedDayIndex
                            val dayShort = when (day.dayName.lowercase()) {
                                "senin" -> "Sen"
                                "selasa" -> "Sel"
                                "rabu" -> "Rab"
                                "kamis" -> "Kam"
                                "jumat" -> "Jum"
                                "sabtu" -> "Sab"
                                else -> day.dayName.take(3)
                            }
                            val fillFrac = if (day.totalCount > 0) {
                                (day.totalCount.toFloat() / maxDayCount.toFloat()).coerceIn(0.24f, 1f)
                            } else {
                                0.08f
                            }
                            val animatedFill by animateFloatAsState(
                                targetValue = fillFrac,
                                animationSpec = tween(durationMillis = 450),
                                label = "dayBar$index",
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) blueAccent.copy(alpha = if (isDark) 0.16f else 0.10f) else Color.Transparent)
                                    .border(
                                        width = if (isSelected) 1.dp else 0.dp,
                                        color = if (isSelected) blueAccent.copy(alpha = 0.45f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { selectedDayIndex = index }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "${day.totalCount}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isSelected -> blueAccent
                                        day.totalCount > 0 -> textPrimary
                                        else -> textSecondary
                                    },
                                )

                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(barTrack),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(animatedFill)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when {
                                                    day.totalCount == 0 -> textSecondary.copy(alpha = 0.25f)
                                                    isSelected -> blueAccent
                                                    else -> blueAccent.copy(alpha = 0.58f)
                                                }
                                            ),
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayShort,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected || day.isToday) blueAccent else textSecondary,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(if (day.isToday) blueAccent else Color.Transparent),
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = innerBorder, thickness = 0.8.dp)

                // Selected Day Detail Header & Feed
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Aktivitas ${currentDay.dayName}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                        )
                        if (currentDay.isToday) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = blueAccent.copy(alpha = if (isDark) 0.16f else 0.10f),
                            ) {
                                Text(
                                    text = "Hari Ini",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blueAccent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = "${currentDay.activities.size} tercatat",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary,
                    )
                }

                if (currentDay.activities.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        currentDay.activities.forEach { act ->
                            val (catColor, catIcon) = when (act.category) {
                                "MATERIAL" -> violetAccent to Icons.AutoMirrored.Outlined.MenuBook
                                "ASSIGNMENT" -> blueAccent to Icons.AutoMirrored.Outlined.Assignment
                                "QUIZ" -> emeraldAccent to Icons.Outlined.AccessTime
                                else -> Color(0xFFD97706) to Icons.Outlined.StarOutline
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        when (act.category) {
                                            "MATERIAL" -> onNavigateToMaterials()
                                            "ASSIGNMENT" -> onNavigateToAssignments()
                                            "QUIZ" -> onNavigateToQuizzes()
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = innerBg,
                                border = BorderStroke(0.8.dp, innerBorder),
                                shadowElevation = 0.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(catColor.copy(alpha = if (isDark) 0.16f else 0.12f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = catIcon,
                                            contentDescription = null,
                                            tint = catColor,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = act.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${act.subjectName ?: "Pembelajaran"} • ${act.categoryLabel}",
                                            fontSize = 11.sp,
                                            color = textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    if (act.time.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = cardBg,
                                            border = BorderStroke(0.6.dp, innerBorder),
                                        ) {
                                            Text(
                                                text = "${act.time} WIB",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = textSecondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateToMaterials),
                        shape = RoundedCornerShape(14.dp),
                        color = innerBg,
                        border = BorderStroke(0.8.dp, innerBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(blueAccent.copy(alpha = if (isDark) 0.15f else 0.10f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = blueAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                Text(
                                    text = "Belum ada aktivitas pada hari ${currentDay.dayName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                )
                                Text(
                                    text = "Buka modul untuk mulai mencatat aktivitas belajar.",
                                    fontSize = 11.sp,
                                    color = textSecondary,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = blueAccent,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityBreakdownPill(
    shortTag: String,
    count: Int,
    accent: Color,
    bg: Color,
    border: Color,
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = bg,
        border = BorderStroke(0.8.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = shortTag,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = "$count",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (LocalIsDarkTheme.current) Color(0xFFF8FAFC) else Color(0xFF0F172A),
            )
        }
    }
}

// ── 0.5. MISI HARIAN DINAMIS (GAME QUEST ARENA BANNER) ───────────────────────

@Composable
internal fun HomeDailyQuestGameCard(
    dailyQuest: DailyQuest?,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val accentTint = Color(0xFF0EA5E9)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val xpTextColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val xpBgColor = if (isDark) Color(0xFFF59E0B).copy(alpha = 0.16f) else Color(0xFFFEF3C7)
    val doneBgColor = if (isDark) Color(0xFF10B981).copy(alpha = 0.18f) else Color(0xFFD1FAE5)
    val doneTextColor = if (isDark) Color(0xFF34D399) else Color(0xFF047857)

    val completedCount = dailyQuest?.availableModes?.count { it.completedToday } ?: 0
    val totalGames = (dailyQuest?.availableModes?.size ?: 7).coerceAtLeast(7)
    val xpReward = dailyQuest?.xpReward ?: 80

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = RoundedCornerShape(6.dp), color = accentTint) {
                        Text(
                            text = "ZONA GAME",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    if (completedCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = doneBgColor,
                        ) {
                            Text(
                                text = "$completedCount/$totalGames TUNTAS",
                                color = doneTextColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = xpBgColor,
                        ) {
                            Text(
                                text = "+$xpReward XP",
                                color = xpTextColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Text(
                    text = "Zona Game Edukasi",
                    color = textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "TTS • Puzzle • Block • Kahoot • Kata • Kognitif",
                    color = textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentTint,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "MAIN",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

// ── 0. KARTU SAPAAN PERSONAL (GREETING HERO CARD) ────────────────────────────

@Composable
internal fun StudentGreetingHeroCard(
    studentName: String,
    studentClass: String,
    studentNisn: String,
    streakDays: Int,
    subtitle: String = "Siap melanjutkan pembelajaran hari ini? Cek tugas dan jadwal di bawah.",
    showStreak: Boolean = true,
) {
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    // Dynamic greeting based on current local hour
    val hour = remember {
        try { LocalTime.now().hour } catch (_: Throwable) { 12 }
    }
    val greeting = when (hour) {
        in 4..10 -> "Selamat Pagi"
        in 11..14 -> "Selamat Siang"
        in 15..18 -> "Selamat Sore"
        else -> "Selamat Malam"
    }

    // Extract first name for highlighted display
    val rawName = studentName.trim().ifBlank { "Siswa" }
    val firstName = rawName.substringBefore(" ").uppercase()

    // Format Class and NISN with real user data
    val isUuidLike = studentClass.contains("-") && studentClass.length >= 32
    val effectiveClass = if (studentClass.isNotBlank() && !isUuidLike) studentClass.uppercase() else "WARGA BELAJAR"
    val effectiveNisn = if (studentNisn.isNotBlank()) {
        if (studentNisn.startsWith("NISN:", ignoreCase = true) || studentNisn.contains(" ") || studentNisn.any { it.isLetter() }) {
            studentNisn
        } else {
            "NISN: $studentNisn"
        }
    } else null
    val effectiveStreak = streakDays

    ExecutiveHeroSurface(
        modifier = Modifier.fillMaxWidth(),
        accentColor = StudentNeon,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Top Pills: [KELAS] [NISN]
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val classBadgeBg = if (isDark) Color(0xFF1B1D24) else Color.White
                val classBadgeBorder = if (isDark) Color(0xFF2A2D37) else Color(0xFFDCE8FF)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = classBadgeBg,
                    border = BorderStroke(0.8.dp, classBadgeBorder)
                ) {
                    Text(
                        text = effectiveClass,
                        color = StudentNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                if (effectiveNisn != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDark) Color(0xFF1B1D24) else Color.White,
                        border = BorderStroke(0.6.dp, if (isDark) Color(0xFF2A2D37) else Color(0xFFE2E8F0))
                    ) {
                        Text(
                            text = effectiveNisn,
                            color = textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Greeting: Selamat Siang, [NAMA] 👋 & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = buildAnnotatedString {
                        append("$greeting, ")
                        withStyle(SpanStyle(color = StudentNeon)) {
                            append(firstName)
                        }
                        append(" 👋")
                    },
                    fontSize = 15.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    letterSpacing = (-0.2).sp
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = textSecondary,
                    lineHeight = 15.sp
                )
            }

            // Streak Pill: 🔥 Streak: 5 Hari
            val streakBadgeBg = if (isDark) Color(0xFF1D1912) else Color.White
            val streakBadgeBorder = if (isDark) Color(0xFFFBBF24).copy(alpha = 0.24f) else Color(0xFFFDE68A)
            val streakBadgeText = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)

            if (showStreak) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = streakBadgeBg,
                    border = BorderStroke(0.8.dp, streakBadgeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✦ Streak $effectiveStreak hari",
                            color = streakBadgeText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ── HEADER AKSES UTAMA ────────────────────────────────────────────────────────

@Composable
internal fun HomeAksesUtamaSectionHeader() {
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "AKSES UTAMA",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            color = if (isDark) TextTertiary else Color(0xFF64748B)
        )
    }
}

// ── 1. AKSES UTAMA (2x2 GRID MODERN ROUNDED) ──────────────────────────────────

@Composable
private fun HomeAksesUtamaGrid(
    assignmentsCount: String,
    materialsCount: String = "0",
    gradeAverage: String,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToGrades: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val assBadge = if (assignmentsCount.isNotBlank() && assignmentsCount != "0") "$assignmentsCount Tugas" else "Aktif"
    val materiBadge = if (materialsCount.isNotBlank() && materialsCount != "0") "$materialsCount Modul" else "Modul"
    val gradeBadge = if (gradeAverage.isNotBlank() && gradeAverage != "-") "Rata-rata $gradeAverage" else "Transkrip"

    // Theme-adaptive badge and icon backgrounds (dark translucent in dark mode, gentle pastel in light mode)
    val tugasBadgeBg = if (isDark) Color(0xFF0C243B) else Color(0xFFE0F2FE)
    val tugasColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)

    val kuisBadgeBg = if (isDark) Color(0xFF0A2B1D) else Color(0xFFDCFCE7)
    val kuisColor = if (isDark) Color(0xFF34D399) else Color(0xFF16A34A)

    val materiBadgeBg = if (isDark) Color(0xFF261447) else Color(0xFFF3E8FF)
    val materiColor = if (isDark) Color(0xFFA78BFA) else Color(0xFF9333EA)

    val raporBadgeBg = if (isDark) Color(0xFF31220A) else Color(0xFFFEF3C7)
    val raporColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Row 1: Tugas Sekolah & Kuis Ujian
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeMenuGridCard(
                modifier = Modifier.weight(1f),
                title = "Tugas Sekolah",
                subtitle = "Cek tenggat PR & lembar kerja mandiri",
                badgeText = assBadge,
                badgeBg = tugasBadgeBg,
                badgeColor = tugasColor,
                icon = Icons.AutoMirrored.Filled.Assignment,
                iconCircleBg = tugasBadgeBg,
                iconTint = tugasColor,
                actionText = "Buka Tugas",
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                onClick = onNavigateToAssignments,
            )

            HomeMenuGridCard(
                modifier = Modifier.weight(1f),
                title = "Kuis & Ujian",
                subtitle = "Simulasi CBT online, token & latihan",
                badgeText = "CBT Online",
                badgeBg = kuisBadgeBg,
                badgeColor = kuisColor,
                icon = Icons.Default.AccessTime,
                iconCircleBg = kuisBadgeBg,
                iconTint = kuisColor,
                actionText = "Masuk Ujian",
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                onClick = onNavigateToQuizzes,
            )
        }

        // Row 2: Materi Belajar & Rapor Nilai
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeMenuGridCard(
                modifier = Modifier.weight(1f),
                title = "Materi Belajar",
                subtitle = "Buku teks resmi SIBI, modul & video",
                badgeText = materiBadge,
                badgeBg = materiBadgeBg,
                badgeColor = materiColor,
                icon = Icons.AutoMirrored.Filled.MenuBook,
                iconCircleBg = materiBadgeBg,
                iconTint = materiColor,
                actionText = "Baca Materi",
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                onClick = onNavigateToLearning,
            )

            HomeMenuGridCard(
                modifier = Modifier.weight(1f),
                title = "Rapor & Nilai",
                subtitle = "Transkrip capaian kompetensi TP & nilai",
                badgeText = gradeBadge,
                badgeBg = raporBadgeBg,
                badgeColor = raporColor,
                icon = Icons.Default.EmojiEvents,
                iconCircleBg = raporBadgeBg,
                iconTint = raporColor,
                actionText = "Lihat Rapor",
                cardBg = cardBg,
                cardBorder = cardBorder,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                onClick = onNavigateToGrades,
            )
        }
    }
}

@Composable
internal fun HomeMenuGridCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    icon: ImageVector,
    iconCircleBg: Color,
    iconTint: Color,
    actionText: String,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textSecondary: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconCircleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeText,
                        color = badgeColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = textSecondary,
                minLines = 2,
                maxLines = 2,
                lineHeight = 15.sp,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = actionText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iconTint
                )
                Spacer(Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

// ── 2. JADWAL PELAJARAN HARI INI (UNIFIED ACROSS STUDENT, TEACHER & PRINCIPAL) ──

@Composable
internal fun HomeTodayScheduleCard(
    todaySessions: List<LearningSession>,
    onNavigateToSessions: () -> Unit,
    onNavigateToSessionDetail: (String) -> Unit,
    cardTitle: String = "Jadwal Pelajaran Hari Ini",
    subtitleBuilder: ((LearningSession) -> String)? = null,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0284C7).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = cardTitle,
                            fontSize = 14.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "${todaySessions.size} Sesi terjadwal hari ini",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = textSecondary
                        )
                    }
                }

                Text(
                    text = "Lihat Semua ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0284C7),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onNavigateToSessions)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            if (todaySessions.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF94A3B8))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Tidak ada jadwal tatap muka atau kelas online hari ini.",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todaySessions.take(3).forEach { session ->
                        val title = session.subjectName?.takeIf { it.isNotBlank() }
                            ?: session.notes?.substringBefore(" • ")?.takeIf { it.isNotBlank() }
                            ?: "Mata Pelajaran"
                        val time = formatSessionTime(session.scheduledAt ?: session.startedAt)
                        val subText = if (subtitleBuilder != null) {
                            subtitleBuilder(session)
                        } else {
                            val teacher = session.notes?.substringAfter(" • ")?.substringBefore(" (")?.trim().orEmpty()
                            if (teacher.isNotBlank()) "Kelas Online • $teacher" else "Kelas Pembelajaran"
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onNavigateToSessionDetail(session.id) },
                            color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = time,
                                            fontSize = 12.sp,
                                            lineHeight = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 3.dp)
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (session.status.equals("active", ignoreCase = true)) Color(0xFF10B981) else Color(0xFF94A3B8))
                                        )
                                    }

                                    Spacer(Modifier.width(14.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            text = title,
                                            fontSize = 13.5.sp,
                                            lineHeight = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = subText,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            color = textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── 3. PERFORMA AKADEMIK & NILAI ──────────────────────────────────────────────

@Composable
private fun HomeAcademicPerformanceCard(
    gradeAverage: String,
    gradeStatus: String,
    gradeTrendPoints: List<Float>,
    topGradeSubjects: List<SubjectGradeSummary>,
    onNavigateToGrades: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val avgNum = gradeAverage.toDoubleOrNull() ?: 0.0
    val hasGrade = gradeAverage != "-" && avgNum > 0.0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onNavigateToGrades),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD97706).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Performa Akademik & Nilai",
                            fontSize = 14.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Indeks capaian belajar semester berjalan",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = textSecondary
                        )
                    }
                }

                Text(
                    text = "Lihat Semua ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0284C7)
                )
            }

            // Skor Rata-rata dan Progress Circular
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (hasGrade) String.format(Locale.US, "%.1f", avgNum) else gradeAverage,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = textPrimary,
                            letterSpacing = (-1).sp
                        )
                        if (hasGrade) {
                            Text(
                                text = " / 100",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = if (hasGrade) gradeStatus else "Belum ada nilai yang diinput guru",
                        fontSize = 11.5.sp,
                        color = textSecondary
                    )
                }

                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val progress = if (hasGrade) (avgNum / 100.0).toFloat().coerceIn(0f, 1f) else 0f
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxSize(),
                        color = if (hasGrade) Color(0xFF10B981) else Color(0xFF27272A),
                        trackColor = if (isDark) Color(0xFF1F1F23) else Color(0xFFF1F5F9),
                        strokeWidth = 5.dp
                    )
                    Icon(
                        imageVector = if (hasGrade) Icons.Default.CheckCircle else Icons.Default.School,
                        contentDescription = null,
                        tint = if (hasGrade) Color(0xFF10B981) else textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Line Trend Chart (Jika ada data tren)
            if (gradeTrendPoints.size >= 2) {
                LineTrendChart(
                    dataPoints = gradeTrendPoints,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            }

            // Top Subjects Preview
            if (topGradeSubjects.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    topGradeSubjects.take(2).forEach { subj ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = subj.subjectName,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Nilai: ${subj.finalScore.toInt()}",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF10B981),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── 4. BUKU & MODUL SIBI KEMDIKDASMEN / LANJUTKAN MEMBACA ───────────────────────

@Composable
private fun HomeSibiReadingCard(
    activeReadingHistory: List<BookReadingItem>,
    recommendedSibiBook: LibraryBook?,
    onOpenBookReading: (BookReadingItem) -> Unit,
    onStartReadingSibi: (LibraryBook) -> Unit,
    onNavigateToLearning: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF9333EA).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = Color(0xFF9333EA),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = if (activeReadingHistory.isNotEmpty()) "Lanjutkan Membaca" else "Rekomendasi Buku SIBI",
                            fontSize = 14.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Buku teks resmi Kemendikdasmen RI",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = textSecondary
                        )
                    }
                }

                Text(
                    text = "Lihat Semua ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF9333EA),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onNavigateToLearning)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            if (activeReadingHistory.isNotEmpty()) {
                val currentBook = activeReadingHistory.first()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenBookReading(currentBook) },
                    color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF9333EA).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Book,
                                contentDescription = null,
                                tint = Color(0xFF9333EA),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentBook.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val percent = (currentBook.progressPercentage * 100).toInt()
                            Text(
                                text = "Halaman ${currentBook.currentPage} dari ${currentBook.totalPages} • Capaian $percent%",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF9333EA),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            } else if (recommendedSibiBook != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onStartReadingSibi(recommendedSibiBook) },
                    color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF9333EA).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Book,
                                contentDescription = null,
                                tint = Color(0xFF9333EA),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recommendedSibiBook.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${recommendedSibiBook.subjectName ?: "Kurikulum Merdeka"} • ${recommendedSibiBook.totalPages} Halaman",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF9333EA),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = "Buku teks digital resmi Kemendikdasmen siap dibaca di perpustakaan digital.",
                    fontSize = 12.sp,
                    color = textSecondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

// ── 5. AKTIVITAS BELAJAR MINGGU INI ───────────────────────────────────────────

@Composable
private fun HomeWeeklyActivityCard(
    weeklyActivity: WeeklyActivity?,
    onNavigateToMaterials: () -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToProgress: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val days = weeklyActivity?.days ?: emptyList()
    val todayIdx = days.indexOfFirst { it.isToday }.coerceAtLeast(0)
    var selectedDayIndex by remember(days) { mutableIntStateOf(todayIdx) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Aktivitas Belajar Minggu Ini",
                            fontSize = 14.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Senin s/d Sabtu • Real-time progres harian",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = textSecondary
                        )
                    }
                }

                Text(
                    text = "Lihat Semua ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0284C7),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onNavigateToProgress)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            if (days.isNotEmpty()) {
                // Baris Pemilih Hari (Senin s/d Sabtu)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    days.take(6).forEachIndexed { index, day ->
                        val isSelected = index == selectedDayIndex
                        val dayShort = when (day.dayName.lowercase()) {
                            "senin" -> "Sen"
                            "selasa" -> "Sel"
                            "rabu" -> "Rab"
                            "kamis" -> "Kam"
                            "jumat" -> "Jum"
                            "sabtu" -> "Sab"
                            else -> day.dayName.take(3)
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedDayIndex = index },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFF2563EB) else if (isDark) Color(0xFF161618) else Color(0xFFF1F5F9),
                            border = if (isSelected) null else BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dayShort,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else textSecondary
                                )
                                Text(
                                    text = "${day.totalCount}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else if (day.totalCount > 0) Color(0xFF10B981) else textSecondary
                                )
                            }
                        }
                    }
                }

                // Konten Aktivitas Hari Terpilih
                val currentDay = days.getOrNull(selectedDayIndex) ?: days.first()
                if (currentDay.activities.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        currentDay.activities.forEach { act ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        when (act.category) {
                                            "MATERIAL" -> onNavigateToMaterials()
                                            "ASSIGNMENT" -> onNavigateToAssignments()
                                            "QUIZ" -> onNavigateToQuizzes()
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val (catColor, catIcon) = when (act.category) {
                                        "MATERIAL" -> Pair(Color(0xFF9333EA), Icons.Default.Book)
                                        "ASSIGNMENT" -> Pair(Color(0xFF0284C7), Icons.AutoMirrored.Filled.Assignment)
                                        "QUIZ" -> Pair(Color(0xFF16A34A), Icons.Default.AccessTime)
                                        else -> Pair(Color(0xFFD97706), Icons.Default.Assessment)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(catColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = catIcon,
                                            contentDescription = null,
                                            tint = catColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = act.title,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${act.subjectName ?: "Pembelajaran"} • ${act.categoryLabel}",
                                            fontSize = 10.5.sp,
                                            color = textSecondary
                                        )
                                    }

                                    if (act.time.isNotBlank()) {
                                        Text(
                                            text = "${act.time} WIB",
                                            fontSize = 10.5.sp,
                                            color = textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF94A3B8))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Belum ada aktivitas belajar pada hari ${currentDay.dayName}.",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                }
            } else {
                Text(
                    text = "Aktivitas belajar mingguan Anda akan tercatat secara otomatis di sini.",
                    fontSize = 12.sp,
                    color = textSecondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

// ── BANTUAN WAKTU ─────────────────────────────────────────────────────────────

private fun formatSessionTime(rawTime: String?): String {
    if (rawTime.isNullOrBlank()) return "08.00"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val out = SimpleDateFormat("HH.mm", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        out.format(parser.parse(rawTime.substringBefore(".")) ?: Date())
    } catch (_: Exception) {
        "08.00"
    }
}

// ── 6. WIDGET SHORTCUT CAPAIAN & STATUS BELAJAR ───────────────────────────────

private data class AndroidTrackerItem(
    val id: String,
    val title: String,
    val subjectName: String,
    val category: String, // "MATERIAL", "ASSIGNMENT", "QUIZ", "SESSION"
    val subType: String = "",
    val statusBadge: String,
    val badgeColor: Color,
    val progressPercent: Int? = null,
    val score: Double? = null,
    val maxScore: Double? = null,
    val timestampLabel: String,
    val reasonNote: String? = null,
    val actionLabel: String,
    val rawBook: BookReadingItem? = null,
)

private fun com.schoolos.android.domain.model.StudyTrackerItem.toAndroidTrackerItem(
    tabKey: String,
    activeReadingHistory: List<BookReadingItem>,
): AndroidTrackerItem {
    val badgeColor = when (badgeVariant.lowercase()) {
        "success" -> Color(0xFF10B981)
        "danger" -> Color(0xFFEF4444)
        "info" -> Color(0xFF0284C7)
        else -> Color(0xFFF59E0B)
    }
    val actionLabel = when (itemType.uppercase()) {
        "MATERIAL" -> when (tabKey) {
            "history" -> "Baca Lagi"
            "in_progress" -> if ((progressPercent ?: 0) > 0) "Lanjutkan" else "Buka Materi"
            else -> "Buka Materi"
        }
        "ASSIGNMENT" -> when (tabKey) {
            "in_progress" -> if (statusBadge.contains("Perbaikan", ignoreCase = true)) "Perbaiki Tugas" else "Kirimkan"
            "missed" -> "Kirimkan"
            else -> "Lihat Tugas"
        }
        "QUIZ" -> when (tabKey) {
            "in_progress" -> if (statusBadge.contains("Berlangsung", ignoreCase = true)) "Lanjut Ujian" else "Ikuti Kuis"
            "missed" -> "Ikuti Kuis"
            else -> "Hasil Kuis"
        }
        else -> "Pelajari Materi"
    }
    val matchingBook = if (itemType.equals("MATERIAL", ignoreCase = true)) {
        activeReadingHistory.firstOrNull { it.materialId == id || it.id == id }
    } else null

    return AndroidTrackerItem(
        id = id,
        title = title,
        subjectName = subjectName,
        category = itemType.uppercase(),
        subType = subType.orEmpty(),
        statusBadge = statusBadge,
        badgeColor = badgeColor,
        progressPercent = progressPercent,
        score = score,
        maxScore = maxScore,
        timestampLabel = timestampLabel,
        reasonNote = reasonNote,
        actionLabel = actionLabel,
        rawBook = matchingBook,
    )
}

@Composable
internal fun HomeStudentStudyTrackerWidget(
    weeklyActivity: WeeklyActivity?,
    studentAssignments: List<Assignment>,
    activeReadingHistory: List<BookReadingItem>,
    studyTracker: com.schoolos.android.domain.model.StudyTracker? = null,
    onNavigateToMaterials: () -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToAssignmentDetail: ((String) -> Unit)? = null,
    onNavigateToMaterialDetail: ((String) -> Unit)? = null,
    onNavigateToQuizDetail: ((String) -> Unit)? = null,
    onOpenBookReading: ((BookReadingItem) -> Unit)? = null,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    var activeTab by remember { mutableStateOf("missed") } // "missed", "in_progress", "history"
    var showAllItems by remember(activeTab) { mutableStateOf(false) }

    val todayIso = remember {
        try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            }.format(Date())
        } catch (_: Exception) { "" }
    }

    // 1. Riwayat Belajar (Backend SSOT when available, fallback local weekly + submitted)
    val historyItems = remember(studyTracker, weeklyActivity, studentAssignments, activeReadingHistory) {
        if (studyTracker != null) {
            return@remember studyTracker.history.items.map { it.toAndroidTrackerItem("history", activeReadingHistory) }
        }
        val list = mutableListOf<AndroidTrackerItem>()

        weeklyActivity?.days?.forEach { day ->
            day.activities.forEach { act ->
                val badge = when (act.category) {
                    "MATERIAL" -> "Tuntas 100%"
                    "ASSIGNMENT" -> "Sudah Dikumpulkan"
                    "QUIZ" -> "Kuis Selesai"
                    else -> "Selesai"
                }
                list.add(
                    AndroidTrackerItem(
                        id = act.id,
                        title = act.title,
                        subjectName = act.subjectName ?: "Mata Pelajaran",
                        category = act.category,
                        subType = act.subType,
                        statusBadge = badge,
                        badgeColor = Color(0xFF10B981),
                        progressPercent = 100,
                        timestampLabel = "${day.dayName} • ${act.time}",
                        reasonNote = "Aktivitas belajar ini telah kamu selesaikan.",
                        actionLabel = if (act.category == "MATERIAL") "Baca Lagi" else "Lihat Detail"
                    )
                )
            }
        }

        studentAssignments.filter { it.status.equals("submitted", true) || it.status.equals("graded", true) }.forEach { a ->
            if (list.none { it.id == a.id }) {
                list.add(
                    AndroidTrackerItem(
                        id = a.id,
                        title = a.title,
                        subjectName = a.subjectName ?: "Mata Pelajaran",
                        category = "ASSIGNMENT",
                        subType = a.assignmentType,
                        statusBadge = if (a.status.equals("graded", true)) "Dinilai Guru" else "Sudah Dikumpulkan",
                        badgeColor = Color(0xFF10B981),
                        progressPercent = 100,
                        timestampLabel = a.updatedAt.take(10),
                        reasonNote = "Lembar tugas sudah diserahkan kepada guru pengampu.",
                        actionLabel = "Lihat Tugas"
                    )
                )
            }
        }

        list
    }

    // 2. Terlewat (Backend SSOT when available, fallback strictly past-due assignments)
    val missedItems = remember(studyTracker, studentAssignments, activeReadingHistory, todayIso) {
        if (studyTracker != null) {
            return@remember studyTracker.missed.items.map { it.toAndroidTrackerItem("missed", activeReadingHistory) }
        }
        val list = mutableListOf<AndroidTrackerItem>()

        studentAssignments.filter { a ->
            val notCompleted = !a.status.equals("submitted", true) && !a.status.equals("graded", true) && !a.status.equals("returned", true)
            val dueIso = a.dueAt?.take(10) ?: ""
            val isPastDue = dueIso.isNotBlank() && dueIso < todayIso
            notCompleted && isPastDue
        }.forEach { a ->
            val dueIso = a.dueAt?.take(10) ?: ""
            list.add(
                AndroidTrackerItem(
                    id = a.id,
                    title = a.title,
                    subjectName = a.subjectName ?: "Mata Pelajaran",
                    category = "ASSIGNMENT",
                    subType = a.assignmentType,
                    statusBadge = "Lewat Tenggat",
                    badgeColor = Color(0xFFEF4444),
                    timestampLabel = if (dueIso.isNotBlank()) "Tenggat: $dueIso" else "Lewat Tenggat",
                    reasonNote = "Tenggat waktu pengumpulan telah lewat. Segera kerjakan dan serahkan kepada guru.",
                    actionLabel = "Kirimkan"
                )
            )
        }

        list
    }

    // 3. Belum Selesai (Backend SSOT when available, fallback partial reads + returned + active unexpired assignments)
    val inProgressItems = remember(studyTracker, activeReadingHistory, studentAssignments, todayIso) {
        if (studyTracker != null) {
            return@remember studyTracker.inProgress.items.map { it.toAndroidTrackerItem("in_progress", activeReadingHistory) }
        }
        val list = mutableListOf<AndroidTrackerItem>()

        activeReadingHistory.filter { !it.isCompleted && it.currentPage > 1 }.forEach { b ->
            val pct = if (b.totalPages > 0) ((b.currentPage.toFloat() / b.totalPages.toFloat()) * 100f).toInt().coerceIn(10, 95) else 45
            list.add(
                AndroidTrackerItem(
                    id = b.materialId ?: b.id,
                    title = b.title,
                    subjectName = b.subjectName ?: "Materi Bacaan",
                    category = "MATERIAL",
                    statusBadge = "Dibaca $pct%",
                    badgeColor = Color(0xFF0284C7),
                    progressPercent = pct,
                    timestampLabel = "Halaman ${b.currentPage} dari ${b.totalPages}",
                    reasonNote = "Materi baru kamu baca sebagian. Klik untuk melanjutkan membaca.",
                    actionLabel = "Lanjutkan",
                    rawBook = b,
                )
            )
        }

        studentAssignments.filter { it.status.equals("returned", true) }.forEach { a ->
            list.add(
                AndroidTrackerItem(
                    id = a.id,
                    title = a.title,
                    subjectName = a.subjectName ?: "Mata Pelajaran",
                    category = "ASSIGNMENT",
                    subType = a.assignmentType,
                    statusBadge = "Perlu Perbaikan",
                    badgeColor = Color(0xFFEF4444),
                    timestampLabel = "Dikembalikan Guru",
                    reasonNote = "Guru pengampu meminta kamu memperbaiki lembar tugas ini dan mengirimkannya kembali.",
                    actionLabel = "Perbaiki Tugas"
                )
            )
        }

        studentAssignments.filter { a ->
            val notCompleted = !a.status.equals("submitted", true) && !a.status.equals("graded", true) && !a.status.equals("returned", true)
            val dueIso = a.dueAt?.take(10) ?: ""
            val isPastDue = dueIso.isNotBlank() && dueIso < todayIso
            notCompleted && !isPastDue
        }.forEach { a ->
            val dueIso = a.dueAt?.take(10) ?: ""
            list.add(
                AndroidTrackerItem(
                    id = a.id,
                    title = a.title,
                    subjectName = a.subjectName ?: "Mata Pelajaran",
                    category = "ASSIGNMENT",
                    subType = a.assignmentType,
                    statusBadge = "Belum Dikerjakan",
                    badgeColor = Color(0xFFF59E0B),
                    timestampLabel = if (dueIso.isNotBlank()) "Tenggat: $dueIso" else "Tugas Aktif",
                    reasonNote = "Tugas aktif belum kamu kumpulkan. Buka untuk melihat petunjuk dan soal.",
                    actionLabel = "Kirimkan"
                )
            )
        }

        list
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6366F1).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF6366F1),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Pusat Belajar & Status Tugas",
                            fontSize = 14.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "Semua materi & tugas dari yang lalu hingga sekarang",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = textSecondary
                        )
                    }
                }
            }

            // 3 Shortcut Tabs: Terlewat (Kiri), Belum Selesai (Tengah), Riwayat Belajar (Kanan)
            val missedCount = studyTracker?.missed?.totalCount ?: missedItems.size
            val inProgressCount = studyTracker?.inProgress?.totalCount ?: inProgressItems.size
            val historyCount = studyTracker?.history?.totalCount ?: historyItems.size

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Shortcut 1: Terlewat (KIRI)
                TrackerShortcutTab(
                    title = "Terlewat",
                    subtitle = "Perlu dikejar",
                    count = missedCount,
                    isSelected = activeTab == "missed",
                    accentColor = Color(0xFFEF4444),
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = "missed" }
                )

                // Shortcut 2: Belum Selesai (TENGAH)
                TrackerShortcutTab(
                    title = "Belum Selesai",
                    subtitle = "Lanjut belajar",
                    count = inProgressCount,
                    isSelected = activeTab == "in_progress",
                    accentColor = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = "in_progress" }
                )

                // Shortcut 3: Riwayat Belajar (KANAN)
                TrackerShortcutTab(
                    title = "Riwayat Belajar",
                    subtitle = "Sudah tuntas",
                    count = historyCount,
                    isSelected = activeTab == "history",
                    accentColor = Color(0xFF10B981),
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = "history" }
                )
            }

            // Tab Header Description + Content List
            val currentItems = when (activeTab) {
                "missed" -> missedItems
                "in_progress" -> inProgressItems
                else -> historyItems
            }
            val currentTabTitle = when (activeTab) {
                "missed" -> "${studyTracker?.missed?.title ?: "Terlewat"} ($missedCount)"
                "in_progress" -> "${studyTracker?.inProgress?.title ?: "Belum Selesai"} ($inProgressCount)"
                else -> "${studyTracker?.history?.title ?: "Riwayat Belajar"} ($historyCount)"
            }
            val currentTabDesc = when (activeTab) {
                "missed" -> studyTracker?.missed?.description ?: "Materi sebelum hari ini, tugas lewat tenggat, dan kuis/sesi yang terlewat."
                "in_progress" -> studyTracker?.inProgress?.description ?: "Materi hari ini atau sedang dibaca, tugas aktif/revisi guru, & kuis aktif."
                else -> studyTracker?.history?.description ?: "Materi yang sudah tuntas kamu pelajari serta tugas dan kuis yang selesai."
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = currentTabTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                )
                Text(
                    text = currentTabDesc,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    color = textSecondary,
                )
            }

            val emptyMessage = when (activeTab) {
                "missed" -> "Hebat! Tidak ada materi atau tugas yang terlewat. Pertahankan kedisiplinan belajarmu! 🎉"
                "in_progress" -> "Bagus sekali! Semua materi dan tugas yang kamu mulai sudah selesai. ✨"
                else -> "Belum ada riwayat aktivitas belajar yang tercatat. Yuk mulai baca materi pertamamu!"
            }

            if (currentItems.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = emptyMessage,
                            fontSize = 12.sp,
                            color = textSecondary,
                            lineHeight = 16.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                val visibleItems = if (showAllItems) currentItems else currentItems.take(5)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleItems.forEach { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    when (item.category) {
                                        "MATERIAL" -> {
                                            if (item.rawBook != null && onOpenBookReading != null) {
                                                onOpenBookReading(item.rawBook)
                                            } else if (onNavigateToMaterialDetail != null) {
                                                onNavigateToMaterialDetail(item.id)
                                            } else {
                                                onNavigateToMaterials()
                                            }
                                        }
                                        "ASSIGNMENT" -> {
                                            if (onNavigateToAssignmentDetail != null) {
                                                onNavigateToAssignmentDetail(item.id)
                                            } else {
                                                onNavigateToAssignments()
                                            }
                                        }
                                        "QUIZ" -> {
                                            if (onNavigateToQuizDetail != null) {
                                                onNavigateToQuizDetail(item.id)
                                            } else {
                                                onNavigateToQuizzes()
                                            }
                                        }
                                        else -> onNavigateToProgress()
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isDark) Color(0xFF222226) else Color(0xFFE2E8F0),
                                            modifier = Modifier.weight(1f, fill = false)
                                        ) {
                                            Text(
                                                text = item.subjectName,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = textPrimary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                softWrap = false
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = item.badgeColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = item.statusBadge,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = item.badgeColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = item.badgeColor.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = item.actionLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = item.badgeColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Text(
                                    text = item.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 16.sp
                                )

                                if (item.progressPercent != null && item.progressPercent > 0 && item.progressPercent < 100) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        LinearProgressIndicator(
                                            progress = { item.progressPercent / 100f },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp)),
                                            color = Color(0xFF0284C7),
                                            trackColor = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
                                        )
                                    }
                                }

                                if (!item.reasonNote.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isDark) Color(0xFF1E1E22) else Color(0xFFF1F5F9),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(text = "💡", fontSize = 10.sp)
                                            Text(
                                                text = item.reasonNote,
                                                fontSize = 10.5.sp,
                                                color = textSecondary,
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.timestampLabel,
                                        fontSize = 10.sp,
                                        color = textSecondary
                                    )
                                    if (item.score != null) {
                                        val scoreText = if (item.maxScore != null && item.maxScore > 0) {
                                            "Nilai: ${item.score.toInt()}/${item.maxScore.toInt()}"
                                        } else {
                                            "Nilai: ${item.score.toInt()}"
                                        }
                                        Text(
                                            text = scoreText,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF10B981)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (currentItems.size > 5) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showAllItems = !showAllItems },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF27272A) else cardBorder)
                        ) {
                            Text(
                                text = if (showAllItems) "Tampilkan Lebih Sedikit" else "Lihat Semua (${currentItems.size})",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF6366F1),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackerShortcutTab(
    title: String,
    subtitle: String,
    count: Int,
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.12f) else if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC),
        border = BorderStroke(
            1.dp,
            if (isSelected) accentColor else if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) accentColor else accentColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "$count",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isSelected) Color.White else accentColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }

            Text(
                text = title,
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                color = textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
