package com.schoolos.android.feature.quizzes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.auth.isPrincipalRole
import com.schoolos.android.core.auth.isTeacherRole
import com.schoolos.android.core.auth.resolveRoleDisplay
import com.schoolos.android.core.designsystem.CosmicBlack
import com.schoolos.android.core.designsystem.ErrorState
import com.schoolos.android.core.designsystem.ExecutiveHeroSurface
import com.schoolos.android.core.designsystem.ExecutiveTopBar
import com.schoolos.android.core.designsystem.LoadingState
import com.schoolos.android.core.designsystem.LocalIsDarkTheme
import com.schoolos.android.core.designsystem.NeonBlue
import com.schoolos.android.core.designsystem.NeonError
import com.schoolos.android.core.designsystem.NeonSuccess
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.core.designsystem.PullRefreshContainer
import com.schoolos.android.core.designsystem.SessionDateFilterBadge
import com.schoolos.android.core.designsystem.StudentNeon
import com.schoolos.android.core.designsystem.SubjectFilterChip
import com.schoolos.android.core.designsystem.TeacherNeon
import com.schoolos.android.domain.model.Quiz
import com.schoolos.android.domain.model.QuizProctorScheduleDashboard

enum class StudentQuizPortalMode {
    STANDARD,
    ACTIVE_TODAY,
    UPCOMING_ONLY,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizListScreen(
    onBack: () -> Unit = {},
    onQuizClick: (String) -> Unit = {},
    onCreateQuiz: () -> Unit = {},
    subjectId: String = "",
    className: String? = null,
    studentMode: StudentQuizPortalMode = StudentQuizPortalMode.STANDARD,
    onNavigateToUpcomingQuizzes: () -> Unit = {},
    onNavigateToActiveQuizzesToday: () -> Unit = {},
    viewModel: QuizListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val isPrincipal = isPrincipalRole(state.userRole)
    val isTeacher = isTeacherRole(state.userRole) || isPrincipal
    var isSpeedDialOpen by remember { mutableStateOf(false) }

    var staffMainTab by rememberSaveable { mutableIntStateOf(0) } // 0: Daftar & Token, 1: Jadwal & Pantau
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("ALL") }

    val nowMs = rememberTickerMillis(1000L)

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var hasLeftForeground by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE,
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> hasLeftForeground = true
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    if (hasLeftForeground) {
                        hasLeftForeground = false
                        viewModel.refreshSilently()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val queryLower = searchQuery.trim().lowercase()
    val searchMatchedQuizzes = remember(state.quizzes, queryLower) {
        if (queryLower.isEmpty()) {
            state.quizzes
        } else {
            state.quizzes.filter { q ->
                q.title.lowercase().contains(queryLower) ||
                    (q.subjectName?.lowercase()?.contains(queryLower) == true) ||
                    (q.effectiveDisplayClass?.lowercase()?.contains(queryLower) == true) ||
                    (q.teacherName?.lowercase()?.contains(queryLower) == true) ||
                    (q.examToken?.lowercase()?.contains(queryLower) == true)
            }
        }
    }

    val isStudentDone: (Quiz) -> Boolean = { q -> q.isStudentDone() }

    val statusMatchedQuizzes = remember(searchMatchedQuizzes, statusFilter, isTeacher, nowMs, studentMode) {
        when {
            !isTeacher && studentMode == StudentQuizPortalMode.ACTIVE_TODAY -> {
                searchMatchedQuizzes.filter { q ->
                    q.isActiveTodayForStudent(nowMs)
                }
            }
            !isTeacher && studentMode == StudentQuizPortalMode.UPCOMING_ONLY -> {
                searchMatchedQuizzes.filter { q ->
                    !isStudentDone(q) && q.phaseAt(nowMs) == "UPCOMING"
                }
            }
            statusFilter == "LIVE" -> searchMatchedQuizzes.filter { q ->
                if (!isTeacher) !isStudentDone(q) && q.phaseAt(nowMs) == "LIVE"
                else q.effectivePhase == "LIVE"
            }
            statusFilter == "UPCOMING" -> searchMatchedQuizzes.filter { q ->
                if (!isTeacher) !isStudentDone(q) && q.phaseAt(nowMs) == "UPCOMING"
                else q.effectivePhase == "UPCOMING"
            }
            statusFilter == "DRAFT" -> searchMatchedQuizzes.filter { it.effectivePhase == "DRAFT" }
            statusFilter == "ENDED" -> searchMatchedQuizzes.filter { q ->
                if (!isTeacher) q.phaseAt(nowMs) == "ENDED" || isStudentDone(q)
                else q.effectivePhase == "ENDED"
            }
            !isTeacher -> searchMatchedQuizzes.filter { q ->
                // Standard student portal keeps upcoming exams out on a dedicated separate page
                q.phaseAt(nowMs) != "UPCOMING" || isStudentDone(q)
            }
            else -> searchMatchedQuizzes
        }
    }

    val liveStaffQuizzes = statusMatchedQuizzes.filter { it.effectivePhase == "LIVE" }
    val upcomingStaffQuizzes = statusMatchedQuizzes.filter { it.effectivePhase == "UPCOMING" }
    val draftStaffQuizzes = statusMatchedQuizzes.filter { it.effectivePhase == "DRAFT" }
    val endedStaffQuizzes = statusMatchedQuizzes.filter { it.effectivePhase == "ENDED" }

    val doneStudentQuizzes = if (!isTeacher && studentMode == StudentQuizPortalMode.STANDARD && statusFilter in listOf("ALL", "ENDED")) {
        statusMatchedQuizzes.filter { it.phaseAt(nowMs) == "ENDED" || isStudentDone(it) }
    } else {
        emptyList()
    }
    val upcomingStudentQuizzes = if (!isTeacher && studentMode == StudentQuizPortalMode.UPCOMING_ONLY) {
        statusMatchedQuizzes
            .filter { !isStudentDone(it) && it.phaseAt(nowMs) == "UPCOMING" }
            .sortedBy { Quiz.parseIsoInstantOrNull(it.releaseAt ?: it.startAt)?.toEpochMilli() ?: Long.MAX_VALUE }
    } else {
        emptyList()
    }
    val activeStudentQuizzes = if (!isTeacher && studentMode != StudentQuizPortalMode.UPCOMING_ONLY && statusFilter in listOf("ALL", "LIVE")) {
        statusMatchedQuizzes
            .filter { q ->
                !isStudentDone(q) &&
                    q.phaseAt(nowMs) != "UPCOMING" &&
                    q.phaseAt(nowMs) != "ENDED" &&
                    (studentMode != StudentQuizPortalMode.ACTIVE_TODAY || q.isActiveTodayForStudent(nowMs)) &&
                    q.phaseAt(nowMs) == "LIVE"
            }
            .sortedWith(
                compareByDescending<Quiz> { it.studentAttemptStatus.equals("in_progress", ignoreCase = true) }
                    .thenBy { Quiz.parseIsoInstantOrNull(it.endAt)?.toEpochMilli() ?: Long.MAX_VALUE }
                    .thenBy { Quiz.parseIsoInstantOrNull(it.releaseAt ?: it.startAt)?.toEpochMilli() ?: Long.MAX_VALUE }
            )
    } else {
        emptyList()
    }
    val allUpcomingCountForStudent = remember(state.quizzes, nowMs) {
        state.quizzes.count { !isStudentDone(it) && it.phaseAt(nowMs) == "UPCOMING" }
    }
    val allActiveTodayCountForStudent = remember(state.quizzes, nowMs) {
        state.quizzes.count { it.isActiveTodayForStudent(nowMs) }
    }
    val nextUpcomingForStudent = remember(state.quizzes, nowMs) {
        state.quizzes
            .filter { !isStudentDone(it) && it.phaseAt(nowMs) == "UPCOMING" }
            .minByOrNull { Quiz.parseIsoInstantOrNull(it.releaseAt ?: it.startAt)?.toEpochMilli() ?: Long.MAX_VALUE }
    }

    val sessionsById = remember(state.proctorSchedule) {
        state.proctorSchedule?.sessions?.associateBy { it.id }.orEmpty()
    }

    // Unified schedule sessions: merge backend proctor sessions with state.quizzes so
    // Jadwal & Pantau, Hero Card, and horizontal filter pills ALWAYS stay 100% consistent
    // even when /proctoring/schedule lags or scopes differently from subject-assigned quizzes.
    val effectiveScheduleSessions = remember(state.quizzes, sessionsById) {
        state.quizzes.map { q ->
            val backendSess = sessionsById[q.id]
            val normalizedPhase = backendSess?.examPhase
                ?.trim()
                ?.uppercase()
                ?.takeIf { it in listOf("LIVE", "UPCOMING", "DRAFT", "ENDED") }
                ?: q.effectivePhase
            if (backendSess != null) {
                backendSess.copy(examPhase = normalizedPhase)
            } else {
                com.schoolos.android.domain.model.QuizProctorSessionOverview(
                    id = q.id,
                    title = q.title,
                    subjectName = q.subjectName,
                    classId = q.classId,
                    className = q.effectiveDisplayClass ?: q.className,
                    teacherId = q.teacherId,
                    teacherName = q.teacherName,
                    examMode = q.examMode,
                    assessmentCategory = q.assessmentCategory ?: "FORMATIVE",
                    status = q.status,
                    examPhase = normalizedPhase,
                    durationMinutes = q.timeLimitMinutes ?: 30,
                    questionsCount = q.questionsCount,
                    passingScore = q.passingScore,
                    examToken = q.examToken,
                    requiresToken = q.requiresToken || !q.examToken.isNullOrBlank(),
                    tokenExpiresAt = q.tokenExpiresAt,
                    startAt = q.startAt,
                    endAt = q.endAt,
                    releaseAt = q.releaseAt,
                    secondsUntilStart = q.secondsUntilStart,
                    secondsRemaining = q.secondsRemaining,
                )
            }
        }
    }

    val searchMatchedScheduleSessions = remember(effectiveScheduleSessions, queryLower) {
        if (queryLower.isEmpty()) {
            effectiveScheduleSessions
        } else {
            effectiveScheduleSessions.filter { s ->
                s.title.lowercase().contains(queryLower) ||
                    (s.subjectName?.lowercase()?.contains(queryLower) == true) ||
                    (s.className?.lowercase()?.contains(queryLower) == true) ||
                    (s.teacherName?.lowercase()?.contains(queryLower) == true) ||
                    (s.examToken?.lowercase()?.contains(queryLower) == true)
            }
        }
    }

    val filteredScheduleSessions = remember(searchMatchedScheduleSessions, statusFilter) {
        if (statusFilter == "ALL") {
            searchMatchedScheduleSessions
        } else {
            searchMatchedScheduleSessions.filter { s ->
                s.examPhase.equals(statusFilter, ignoreCase = true)
            }
        }
    }

    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val primaryAccent = if (isTeacher) TeacherNeon else StudentNeon

    Scaffold(
        containerColor = CosmicBlack,
        topBar = {
            ExecutiveTopBar(
                title = when {
                    isPrincipal -> "Supervisi Ujian & CBT"
                    isTeacher -> "Kendali Kuis & Ujian CBT"
                    studentMode == StudentQuizPortalMode.ACTIVE_TODAY -> "Ujian Aktif Hari Ini"
                    studentMode == StudentQuizPortalMode.UPCOMING_ONLY -> "Jadwal Ujian Mendatang"
                    else -> "Portal Ujian & CBT Siswa"
                },
                subtitle = when {
                    isPrincipal -> "Token, jadwal & pantauan room proktor seluruh rombel"
                    isTeacher -> "Kelola jadwal, bagikan token & pantau peserta realtime"
                    studentMode == StudentQuizPortalMode.ACTIVE_TODAY -> "Hanya ujian yang sedang dibuka untuk Anda kerjakan hari ini"
                    studentMode == StudentQuizPortalMode.UPCOMING_ONLY -> "Daftar ujian terjadwal berikutnya (belum dibuka)"
                    else -> "Fokus ujian aktif siap dikerjakan & riwayat selesai"
                },
                onBack = onBack,
                actions = {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(primaryAccent.copy(alpha = 0.12f))
                            .border(0.5.dp, primaryAccent.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = resolveRoleDisplay(
                                if (isPrincipal) "principal" else if (isTeacher) "teacher" else "student",
                                isFormalUpper = true,
                            ),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryAccent,
                            letterSpacing = 0.5.sp,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            if (isTeacher) {
                val speedDialCardBg = if (isDark) Color(0xFF141416) else Color.White
                val speedDialBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
                val primaryColor = if (isDark) Color(0xFF059669) else Color(0xFF10B981)
                val primaryBorder = if (isDark) Color(0xFF34D399).copy(alpha = 0.35f) else Color(0xFF059669).copy(alpha = 0.20f)
                val rotation by animateFloatAsState(
                    targetValue = if (isSpeedDialOpen) 135f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "fabRotation",
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.navigationBarsPadding().padding(bottom = 8.dp),
                ) {
                    AnimatedVisibility(
                        visible = isSpeedDialOpen,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 2 },
                        exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 2 },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    isSpeedDialOpen = false
                                    onCreateQuiz()
                                },
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = speedDialCardBg,
                                border = BorderStroke(1.dp, speedDialBorder),
                                shadowElevation = 0.dp,
                            ) {
                                Text(
                                    text = "Buat Kuis / Ujian",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF34D399) else Color(0xFF047857),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = primaryColor,
                                border = BorderStroke(1.dp, primaryBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, contentDescription = "Buat Kuis", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = { isSpeedDialOpen = !isSpeedDialOpen },
                        shape = CircleShape,
                        color = if (isSpeedDialOpen) (if (isDark) Color(0xFF27272A) else Color(0xFFF1F5F9)) else primaryColor,
                        border = BorderStroke(1.dp, if (isSpeedDialOpen) speedDialBorder else primaryBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(52.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSpeedDialOpen) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = if (isSpeedDialOpen) "Tutup Menu" else "Buat Kuis",
                                tint = if (isSpeedDialOpen) (if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)) else Color.White,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { rotationZ = rotation },
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            PullRefreshContainer(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh(isPullRefresh = true) },
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.isLoading -> LoadingState()
                    state.error != null -> ErrorState(message = state.error!!, onRetry = viewModel::forceRefresh)
                    else -> {
                        AdaptiveQuizWidthContainer(maxWidth = 1160.dp) { widthClass ->
                            val columns = if (widthClass == QuizWindowWidthClass.COMPACT) 1 else 2
                            val hPadding = widthClass.contentHorizontalPadding()

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = hPadding,
                                    end = hPadding,
                                    top = 12.dp,
                                    bottom = 90.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                // Active route filters
                                if (state.subjectFilter != null || state.classFilter != null || state.dateFilter != null) {
                                    item(key = "nav-filters") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (state.subjectFilter != null || state.classFilter != null) {
                                                SubjectFilterChip(
                                                    subject = state.subjectFilter.orEmpty(),
                                                    className = state.classFilter,
                                                    canClear = false,
                                                )
                                            }
                                            if (state.dateFilter != null) {
                                                SessionDateFilterBadge(
                                                    dateStr = state.dateFilter!!,
                                                    onShowAllArchive = { viewModel.clearDateFilter() },
                                                )
                                            }
                                        }
                                    }
                                }

                                // Hero / Spotlight Banner
                                item(key = "hero-banner") {
                                    if (isTeacher) {
                                        TeacherProctorHeroBanner(
                                            isPrincipal = isPrincipal,
                                            quizzes = state.quizzes,
                                            effectiveSessions = effectiveScheduleSessions,
                                            schedule = state.proctorSchedule,
                                            widthClass = widthClass,
                                        )
                                    } else {
                                        val spotlightQuiz = when (studentMode) {
                                            StudentQuizPortalMode.ACTIVE_TODAY -> state.quizzes.firstOrNull { q ->
                                                q.isActiveTodayForStudent(nowMs)
                                            }
                                            StudentQuizPortalMode.UPCOMING_ONLY -> nextUpcomingForStudent
                                            StudentQuizPortalMode.STANDARD -> state.quizzes.firstOrNull { q ->
                                                !isStudentDone(q) && q.phaseAt(nowMs) == "LIVE"
                                            } ?: nextUpcomingForStudent
                                        }
                                        StudentQuizHeroBanner(
                                            activeCount = state.quizzes.count { !isStudentDone(it) && it.phaseAt(nowMs) == "LIVE" },
                                            upcomingCount = allUpcomingCountForStudent,
                                            doneCount = state.quizzes.count { isStudentDone(it) || it.phaseAt(nowMs) == "ENDED" },
                                            totalCount = state.quizzes.size,
                                            spotlightQuiz = spotlightQuiz,
                                            studentMode = studentMode,
                                            nowMs = nowMs,
                                            onOpenSpotlight = { qId ->
                                                val isUpcomingSpotlight = spotlightQuiz?.id == qId && spotlightQuiz.phaseAt(nowMs) == "UPCOMING"
                                                if (studentMode == StudentQuizPortalMode.STANDARD && isUpcomingSpotlight) {
                                                    onNavigateToUpcomingQuizzes()
                                                } else {
                                                    onQuizClick(qId)
                                                }
                                            },
                                            onOpenUpcomingPage = {
                                                if (studentMode != StudentQuizPortalMode.UPCOMING_ONLY) {
                                                    onNavigateToUpcomingQuizzes()
                                                }
                                            },
                                            onOpenActivePage = {
                                                if (studentMode == StudentQuizPortalMode.UPCOMING_ONLY) {
                                                    onNavigateToActiveQuizzesToday()
                                                }
                                            },
                                        )
                                    }
                                }

                                // Separate Schedule Shortcut / Mode Notice for Students
                                if (!isTeacher) {
                                    if (studentMode == StudentQuizPortalMode.UPCOMING_ONLY) {
                                        item(key = "upcoming-mode-notice") {
                                            StudentScheduleModeNoticeCard(
                                                title = "Halaman Khusus Jadwal Ujian Mendatang",
                                                subtitle = "Daftar ini hanya menampilkan ujian yang belum dibuka agar Anda tidak bingung saat hari ujian berlangsung.",
                                                actionLabel = if (allActiveTodayCountForStudent > 0) {
                                                    "Buka $allActiveTodayCountForStudent Ujian Aktif Hari Ini"
                                                } else null,
                                                onAction = onNavigateToActiveQuizzesToday,
                                            )
                                        }
                                    } else if (allUpcomingCountForStudent > 0) {
                                        item(key = "upcoming-shortcut") {
                                            UpcomingScheduleShortcutCard(
                                                upcomingCount = allUpcomingCountForStudent,
                                                nextExam = nextUpcomingForStudent,
                                                onClick = onNavigateToUpcomingQuizzes,
                                            )
                                        }
                                    }
                                }

                                // Staff Primary Mode Tabs: Daftar & Token vs Jadwal & Pantau
                                if (isTeacher) {
                                    item(key = "staff-mode-tabs") {
                                        StaffHubModeTabs(
                                            selectedTab = staffMainTab,
                                            onSelectTab = { staffMainTab = it },
                                            scheduleCount = effectiveScheduleSessions.size,
                                            conflictCount = state.proctorSchedule?.summary?.conflictCount ?: 0,
                                        )
                                    }
                                }

                                // Search + Status Filter Chips
                                item(key = "search-and-filter") {
                                    val chipCounts = if (isTeacher && staffMainTab == 1) {
                                        QuizFilterChipCounts(
                                            all = searchMatchedScheduleSessions.size,
                                            live = searchMatchedScheduleSessions.count { it.examPhase.equals("LIVE", ignoreCase = true) },
                                            upcoming = searchMatchedScheduleSessions.count { it.examPhase.equals("UPCOMING", ignoreCase = true) },
                                            draft = searchMatchedScheduleSessions.count { it.examPhase.equals("DRAFT", ignoreCase = true) },
                                            ended = searchMatchedScheduleSessions.count { it.examPhase.equals("ENDED", ignoreCase = true) },
                                        )
                                    } else if (isTeacher) {
                                        QuizFilterChipCounts(
                                            all = searchMatchedQuizzes.size,
                                            live = searchMatchedQuizzes.count { it.effectivePhase == "LIVE" },
                                            upcoming = searchMatchedQuizzes.count { it.effectivePhase == "UPCOMING" },
                                            draft = searchMatchedQuizzes.count { it.effectivePhase == "DRAFT" },
                                            ended = searchMatchedQuizzes.count { it.effectivePhase == "ENDED" },
                                        )
                                    } else {
                                        val stuLive = searchMatchedQuizzes.count { !isStudentDone(it) && it.phaseAt(nowMs) == "LIVE" }
                                        val stuDone = searchMatchedQuizzes.count { it.phaseAt(nowMs) == "ENDED" || isStudentDone(it) }
                                        QuizFilterChipCounts(
                                            all = stuLive + stuDone,
                                            live = stuLive,
                                            upcoming = allUpcomingCountForStudent,
                                            draft = 0,
                                            ended = stuDone,
                                        )
                                    }
                                    QuizSearchAndFilterBar(
                                        query = searchQuery,
                                        onQueryChange = { searchQuery = it },
                                        selectedStatus = statusFilter,
                                        onSelectStatus = { statusFilter = it },
                                        isTeacher = isTeacher,
                                        showStatusChips = isTeacher || studentMode == StudentQuizPortalMode.STANDARD,
                                        counts = chipCounts,
                                    )
                                }

                                val studentDisplayEmpty = !isTeacher &&
                                    activeStudentQuizzes.isEmpty() &&
                                    upcomingStudentQuizzes.isEmpty() &&
                                    doneStudentQuizzes.isEmpty()

                                if (isTeacher && staffMainTab == 1) {
                                    if (filteredScheduleSessions.isEmpty()) {
                                        item(key = "empty-schedule") {
                                            EmptyQuizStateCard(
                                                title = "Belum Ada Jadwal Ujian",
                                                subtitle = "Tidak ada sesi ujian CBT yang cocok dengan filter pencarian Anda.",
                                                cardBg = cardBg,
                                                cardBorder = cardBorder,
                                                innerCardBg = innerCardBg,
                                                innerCardBorder = innerCardBorder,
                                                textPrimary = textPrimary,
                                                textSecondary = textSecondary,
                                                textTertiary = textTertiary,
                                            )
                                        }
                                    } else {
                                        proctorScheduleTabContent(
                                            dashboard = state.proctorSchedule,
                                            filteredSessions = filteredScheduleSessions,
                                            columns = columns,
                                            nowMs = nowMs,
                                            onQuizClick = onQuizClick,
                                        )
                                    }
                                } else if ((isTeacher && statusMatchedQuizzes.isEmpty()) || studentDisplayEmpty) {
                                    item(key = "empty-quizzes") {
                                        val (emptyTitle, emptySub, emptyActionLabel, emptyAction) = when {
                                            isTeacher && state.quizzes.isEmpty() -> listOf(
                                                "Belum Ada Paket Ujian",
                                                "Buat paket kuis atau ujian baru melalui tombol + di pojok kanan bawah",
                                                null,
                                                null,
                                            )
                                            isTeacher -> listOf(
                                                "Tidak Ditemukan",
                                                "Ubah kata kunci pencarian atau pilih filter status lainnya.",
                                                null,
                                                null,
                                            )
                                            queryLower.isNotEmpty() -> listOf(
                                                "Tidak Ditemukan",
                                                "Ubah kata kunci pencarian Anda.",
                                                null,
                                                null,
                                            )
                                            studentMode == StudentQuizPortalMode.UPCOMING_ONLY -> listOf(
                                                "Belum Ada Jadwal Ujian Mendatang",
                                                "Saat ini tidak ada ujian terjadwal berikutnya untuk kelas Anda.",
                                                if (allActiveTodayCountForStudent > 0) "Lihat Ujian Aktif Hari Ini" else null,
                                                if (allActiveTodayCountForStudent > 0) onNavigateToActiveQuizzesToday else null,
                                            )
                                            studentMode == StudentQuizPortalMode.ACTIVE_TODAY -> listOf(
                                                "Belum Ada Ujian Aktif Hari Ini",
                                                if (allUpcomingCountForStudent > 0) {
                                                    "Saat ini belum ada ujian yang dibuka hari ini. Terdapat $allUpcomingCountForStudent ujian terjadwal pada halaman Jadwal Mendatang."
                                                } else {
                                                    "Belum ada sesi ujian yang dibuka untuk dikerjakan hari ini."
                                                },
                                                if (allUpcomingCountForStudent > 0) "Lihat Jadwal Mendatang ($allUpcomingCountForStudent)" else null,
                                                if (allUpcomingCountForStudent > 0) onNavigateToUpcomingQuizzes else null,
                                            )
                                            allUpcomingCountForStudent > 0 && statusFilter != "ENDED" -> listOf(
                                                "Belum Ada Ujian Aktif Saat Ini",
                                                "Semua ujian yang masih terjadwal ($allUpcomingCountForStudent Ujian) dipisahkan ke halaman Jadwal Mendatang agar fokus ke ujian hari ini.",
                                                "Buka Jadwal Mendatang ($allUpcomingCountForStudent)",
                                                onNavigateToUpcomingQuizzes,
                                            )
                                            statusFilter == "ENDED" -> listOf(
                                                "Belum Ada Ujian Selesai",
                                                "Ujian yang telah Anda selesaikan akan muncul di tab ini.",
                                                null,
                                                null,
                                            )
                                            else -> listOf(
                                                "Belum Ada Paket Ujian",
                                                "Guru belum menerbitkan jadwal kuis atau ujian CBT untuk kelas Anda.",
                                                null,
                                                null,
                                            )
                                        }
                                        @Suppress("UNCHECKED_CAST")
                                        EmptyQuizStateCard(
                                            title = emptyTitle as String,
                                            subtitle = emptySub as String,
                                            cardBg = cardBg,
                                            cardBorder = cardBorder,
                                            innerCardBg = innerCardBg,
                                            innerCardBorder = innerCardBorder,
                                            textPrimary = textPrimary,
                                            textSecondary = textSecondary,
                                            textTertiary = textTertiary,
                                            actionLabel = emptyActionLabel as String?,
                                            onAction = emptyAction as (() -> Unit)?,
                                        )
                                    }
                                } else if (isTeacher) {
                                    teacherQuizListContent(
                                        liveQuizzes = liveStaffQuizzes,
                                        upcomingQuizzes = upcomingStaffQuizzes,
                                        draftQuizzes = draftStaffQuizzes,
                                        endedQuizzes = endedStaffQuizzes,
                                        sessionsById = sessionsById,
                                        columns = columns,
                                        nowMs = nowMs,
                                        onQuizClick = onQuizClick,
                                    )
                                } else {
                                    studentQuizListContent(
                                        activeQuizzes = activeStudentQuizzes,
                                        upcomingQuizzes = upcomingStudentQuizzes,
                                        doneQuizzes = doneStudentQuizzes,
                                        columns = columns,
                                        nowMs = nowMs,
                                        onQuizClick = onQuizClick,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffHubModeTabs(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    scheduleCount: Int,
    conflictCount: Int,
) {
    val isDark = LocalIsDarkTheme.current
    val trackBg = if (isDark) Color(0xFF141416) else Color(0xFFF1F5F9)
    val trackBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val activeBg = if (isDark) Color(0xFF064E3B) else Color.White
    val activeText = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val inactiveText = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = trackBg,
        border = BorderStroke(1.dp, trackBorder),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                Triple(0, Icons.Rounded.Key, "Daftar & Token"),
                Triple(1, Icons.Rounded.CalendarMonth, "Jadwal & Pantau ($scheduleCount)"),
            ).forEach { (idx, icon, label) ->
                val isSelected = selectedTab == idx
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(idx) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) activeBg else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, activeText.copy(alpha = 0.35f)) else null,
                    shadowElevation = if (isSelected && !isDark) 1.dp else 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) activeText else inactiveText,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) activeText else inactiveText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (idx == 1 && conflictCount > 0) {
                            Spacer(Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(NeonError)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuizFilterChipCounts(
    val all: Int,
    val live: Int,
    val upcoming: Int,
    val draft: Int,
    val ended: Int,
)

@Composable
private fun QuizSearchAndFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedStatus: String,
    onSelectStatus: (String) -> Unit,
    isTeacher: Boolean,
    showStatusChips: Boolean = true,
    counts: QuizFilterChipCounts,
) {
    val isDark = LocalIsDarkTheme.current
    val inputBg = if (isDark) Color(0xFF111113) else Color.White
    val inputBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val accent = if (isTeacher) TeacherNeon else StudentNeon

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = if (isTeacher) {
                        "Cari judul ujian, mapel, kelas (PAKET A), guru, atau token..."
                    } else {
                        "Cari ujian atau mata pelajaran..."
                    },
                    fontSize = 12.5.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = textSecondary, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Hapus Pencarian", tint = textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = inputBg,
                unfocusedContainerColor = inputBg,
                focusedBorderColor = accent,
                unfocusedBorderColor = inputBorder,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        if (showStatusChips) {
            val chips = if (isTeacher) {
                listOf(
                    "ALL" to "Semua (${counts.all})",
                    "LIVE" to "Live (${counts.live})",
                    "UPCOMING" to "Terjadwal (${counts.upcoming})",
                    "DRAFT" to "Draf (${counts.draft})",
                    "ENDED" to "Berakhir (${counts.ended})",
                )
            } else {
                listOf(
                    "ALL" to "Semua (${counts.all})",
                    "LIVE" to "Dibuka (${counts.live})",
                    "ENDED" to "Selesai (${counts.ended})",
                )
            }

            val chipRowState = rememberLazyListState()
            val selectedIndex = chips.indexOfFirst { it.first == selectedStatus }.coerceAtLeast(0)
            LaunchedEffect(selectedIndex) {
                chipRowState.animateScrollToItem(selectedIndex)
            }

            LazyRow(
                state = chipRowState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp),
            ) {
                itemsIndexed(chips, key = { _, item -> item.first }) { _, (key, label) ->
                    val isSelected = selectedStatus == key
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectStatus(key) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) accent else inputBg,
                        border = BorderStroke(1.dp, if (isSelected) accent else inputBorder),
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else textSecondary,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingScheduleShortcutCard(
    upcomingCount: Int,
    nextExam: Quiz?,
    onClick: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF1A1610) else Color(0xFFFFFBEB)
    val cardBorder = NeonWarning.copy(alpha = if (isDark) 0.35f else 0.45f)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val nextSummary = nextExam?.let {
        val window = formatExamWindowWib(it.startAt, it.endAt, it.releaseAt).combinedLabel
        listOfNotNull(it.subjectName ?: it.title, window).joinToString(" • ")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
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
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(NeonWarning.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = NeonWarning,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Jadwal Ujian Mendatang ($upcomingCount Ujian)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = nextSummary?.let { "Terpisah dari ujian aktif • Berikutnya: $it" }
                        ?: "Buka halaman khusus ujian terjadwal yang belum dimulai",
                    fontSize = 11.sp,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Lihat",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonWarning,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = NeonWarning,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun StudentScheduleModeNoticeCard(
    title: String,
    subtitle: String,
    actionLabel: String?,
    onAction: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF14151A) else Color(0xFFF8FAFC)
    val cardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = textSecondary,
                lineHeight = 16.sp,
            )
            if (actionLabel != null) {
                Button(
                    onClick = onAction,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudentNeon,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.height(34.dp),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(actionLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StudentQuizHeroBanner(
    activeCount: Int,
    upcomingCount: Int,
    doneCount: Int,
    totalCount: Int,
    spotlightQuiz: Quiz?,
    studentMode: StudentQuizPortalMode = StudentQuizPortalMode.STANDARD,
    nowMs: Long,
    onOpenSpotlight: (String) -> Unit,
    onOpenUpcomingPage: () -> Unit = {},
    onOpenActivePage: () -> Unit = {},
) {
    val isDark = LocalIsDarkTheme.current
    val innerCardBg = if (isDark) Color(0xFF16171C) else Color.White
    val innerCardBorder = if (isDark) Color(0xFF262830) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val studentAccent = StudentNeon

    val progressFraction = if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "quizProgress")
    val completionPercent = (progressFraction * 100).toInt()
    val allDone = activeCount == 0 && upcomingCount == 0 && totalCount > 0

    ExecutiveHeroSurface(
        modifier = Modifier.fillMaxWidth(),
        accentColor = studentAccent,
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF1B1D24) else Color.White,
                    border = BorderStroke(0.8.dp, if (isDark) Color(0xFF2A2D37) else Color(0xFFDCE8FF)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = studentAccent, modifier = Modifier.size(14.dp))
                        Text("PORTAL UJIAN & CBT", color = studentAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (allDone) (if (isDark) Color(0xFF064E3B) else Color(0xFFDCFCE7)) else innerCardBg,
                    border = BorderStroke(0.8.dp, if (allDone) NeonSuccess.copy(alpha = 0.5f) else innerCardBorder),
                ) {
                    Text(
                        text = if (allDone) "Semua Selesai" else "$completionPercent% Tuntas",
                        color = if (allDone) NeonSuccess else textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            if (spotlightQuiz != null) {
                val spPhase = spotlightQuiz.phaseAt(nowMs)
                val spWindow = formatExamWindowWib(spotlightQuiz.startAt, spotlightQuiz.endAt, spotlightQuiz.releaseAt)
                val spCountdown = if (spPhase == "LIVE") {
                    computeSecondsRemaining(spotlightQuiz.endAt, spotlightQuiz.secondsRemaining, nowMs)?.let { "Berakhir ${formatCountdownHuman(it)}" }
                } else {
                    computeSecondsUntilStart(spotlightQuiz.startAt, spotlightQuiz.releaseAt, spotlightQuiz.secondsUntilStart, nowMs)?.let { "Dimulai ${formatCountdownHuman(it)}" }
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenSpotlight(spotlightQuiz.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = (if (spPhase == "LIVE") studentAccent else NeonWarning).copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, (if (spPhase == "LIVE") studentAccent else NeonWarning).copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (spPhase == "LIVE") "UJIAN SEDANG BERLANGSUNG" else "UJIAN BERIKUTNYA",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (spPhase == "LIVE") studentAccent else NeonWarning,
                                letterSpacing = 0.4.sp,
                            )
                            Text(
                                text = spotlightQuiz.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = listOfNotNull(spWindow.combinedLabel, spCountdown).joinToString(" • "),
                                fontSize = 11.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onOpenSpotlight(spotlightQuiz.id) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (spPhase == "LIVE") studentAccent else NeonWarning,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier.height(34.dp),
                        ) {
                            if (spPhase == "LIVE") {
                                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(2.dp))
                            }
                            Text(if (spPhase == "LIVE") "Mulai" else "Jadwal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModernQuizStatCard(
                    title = "Aktif Live",
                    value = "$activeCount",
                    icon = Icons.Rounded.PlayArrow,
                    valueColor = if (activeCount > 0) studentAccent else textSecondary,
                    innerCardBg = innerCardBg,
                    innerCardBorder = innerCardBorder,
                    textTertiary = textTertiary,
                    onClick = if (studentMode == StudentQuizPortalMode.UPCOMING_ONLY) onOpenActivePage else null,
                    modifier = Modifier.weight(1f),
                )
                ModernQuizStatCard(
                    title = "Terjadwal",
                    value = "$upcomingCount",
                    icon = Icons.Rounded.CalendarMonth,
                    valueColor = if (upcomingCount > 0) NeonWarning else textSecondary,
                    innerCardBg = innerCardBg,
                    innerCardBorder = innerCardBorder,
                    textTertiary = textTertiary,
                    onClick = if (studentMode != StudentQuizPortalMode.UPCOMING_ONLY && upcomingCount > 0) onOpenUpcomingPage else null,
                    modifier = Modifier.weight(1f),
                )
                ModernQuizStatCard(
                    title = "Selesai",
                    value = "$doneCount",
                    icon = Icons.Rounded.FactCheck,
                    valueColor = NeonSuccess,
                    innerCardBg = innerCardBg,
                    innerCardBorder = innerCardBorder,
                    textTertiary = textTertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(innerCardBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(studentAccent),
                )
            }
        }
    }
}

@Composable
private fun TeacherProctorHeroBanner(
    isPrincipal: Boolean,
    quizzes: List<Quiz>,
    effectiveSessions: List<com.schoolos.android.domain.model.QuizProctorSessionOverview>,
    schedule: QuizProctorScheduleDashboard?,
    widthClass: QuizWindowWidthClass,
) {
    val isDark = LocalIsDarkTheme.current
    val innerCardBg = if (isDark) Color(0xFF16171C) else Color.White
    val innerCardBorder = if (isDark) Color(0xFF262830) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val teacherAccent = TeacherNeon
    val warningColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)

    val liveCount = effectiveSessions.count { it.examPhase.equals("LIVE", ignoreCase = true) }
    val upcomingCount = effectiveSessions.count { it.examPhase.equals("UPCOMING", ignoreCase = true) }
    val tokenCount = quizzes.count { !it.examToken.isNullOrBlank() }
    val flaggedOrConflict = (schedule?.summary?.flaggedStudentsTotal ?: 0L) + (schedule?.summary?.conflictCount?.toLong() ?: 0L)

    ExecutiveHeroSurface(
        modifier = Modifier.fillMaxWidth(),
        accentColor = teacherAccent,
        lightGradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFF0FDF4), Color(0xFFDCFCE7)),
        lightBorderColor = Color(0xFFBBF7D0),
        cornerRadius = 24.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF1B1D24) else Color.White,
                    border = BorderStroke(0.8.dp, if (isDark) Color(0xFF2A2D37) else Color(0xFFBBF7D0)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.MonitorHeart, contentDescription = null, tint = teacherAccent, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (isPrincipal) "SUPERVISI PROKTOR & CBT" else "KENDALI PROKTOR & CBT",
                            color = teacherAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = innerCardBg,
                    border = BorderStroke(0.8.dp, innerCardBorder),
                ) {
                    Text(
                        text = "${quizzes.size} Paket Ujian",
                        color = textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isPrincipal) "Pusat Kendali Ujian Sekolah" else "Manajemen Sesi & Token CBT",
                    color = textPrimary,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Lihat & salin token, cek jadwal bentrok, serta pantau kehadiran dan pelanggaran siswa langsung dari perangkat Anda.",
                    color = textSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                )
            }

            if (widthClass == QuizWindowWidthClass.COMPACT) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModernQuizStatCard("Sedang Live", "$liveCount", Icons.Rounded.MonitorHeart, teacherAccent, innerCardBg, innerCardBorder, textTertiary, Modifier.weight(1f))
                        ModernQuizStatCard("Terjadwal", "$upcomingCount", Icons.Rounded.CalendarMonth, warningColor, innerCardBg, innerCardBorder, textTertiary, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModernQuizStatCard("Token Siap", "$tokenCount", Icons.Rounded.Key, NeonBlue, innerCardBg, innerCardBorder, textTertiary, Modifier.weight(1f))
                        ModernQuizStatCard(
                            title = if (flaggedOrConflict > 0L) "Alert / Bentrok" else "Aman",
                            value = "$flaggedOrConflict",
                            icon = Icons.Rounded.FactCheck,
                            valueColor = if (flaggedOrConflict > 0L) NeonError else textPrimary,
                            innerCardBg = innerCardBg,
                            innerCardBorder = innerCardBorder,
                            textTertiary = textTertiary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModernQuizStatCard("Sedang Live", "$liveCount", Icons.Rounded.MonitorHeart, teacherAccent, innerCardBg, innerCardBorder, textTertiary, Modifier.weight(1f))
                    ModernQuizStatCard("Terjadwal", "$upcomingCount", Icons.Rounded.CalendarMonth, warningColor, innerCardBg, innerCardBorder, textTertiary, Modifier.weight(1f))
                    ModernQuizStatCard("Token Siap", "$tokenCount", Icons.Rounded.Key, NeonBlue, innerCardBg, innerCardBorder, textTertiary, Modifier.weight(1f))
                    ModernQuizStatCard(
                        title = if (flaggedOrConflict > 0L) "Alert / Bentrok" else "Total Ujian",
                        value = if (flaggedOrConflict > 0L) "$flaggedOrConflict" else "${quizzes.size}",
                        icon = Icons.Rounded.FactCheck,
                        valueColor = if (flaggedOrConflict > 0L) NeonError else textPrimary,
                        innerCardBg = innerCardBg,
                        innerCardBorder = innerCardBorder,
                        textTertiary = textTertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModernQuizStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    valueColor: Color,
    innerCardBg: Color,
    innerCardBorder: Color,
    textTertiary: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val cardModifier = if (onClick != null) {
        modifier
            .height(60.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    } else {
        modifier.height(60.dp)
    }
    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(14.dp),
        color = innerCardBg,
        border = BorderStroke(1.dp, innerCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = valueColor, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = value,
                    color = valueColor,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                color = textTertiary,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EmptyQuizStateCard(
    title: String,
    subtitle: String,
    cardBg: Color,
    cardBorder: Color,
    innerCardBg: Color,
    innerCardBorder: Color,
    textPrimary: Color,
    textSecondary: Color,
    textTertiary: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(innerCardBg)
                    .border(1.dp, innerCardBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = textTertiary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(text = title, color = textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = textSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp,
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudentNeon,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(actionLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
