package com.schoolos.android.feature.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schoolos.android.core.auth.AuthManager
import com.schoolos.android.core.common.toHumanReadableError
import com.schoolos.android.core.auth.AuthState
import com.schoolos.android.core.chat.ChatManager
import com.schoolos.android.core.notification.TeacherScheduleReminderManager
import com.schoolos.android.core.reading.ReadingHistoryManager
import com.schoolos.android.domain.model.AcademicClass
import com.schoolos.android.domain.model.AcademicSubject
import com.schoolos.android.domain.model.Assignment
import com.schoolos.android.domain.model.BookReadingItem
import com.schoolos.android.domain.model.DailyQuest
import com.schoolos.android.domain.model.LearningSession
import com.schoolos.android.domain.model.LibraryBook
import com.schoolos.android.domain.model.MaterialType
import com.schoolos.android.domain.model.Notification
import com.schoolos.android.domain.model.Progress
import com.schoolos.android.domain.model.WeeklyActivity
import com.schoolos.android.domain.model.SubjectGradeSummary
import com.schoolos.android.domain.model.toSubjectSummary
import com.schoolos.android.domain.model.SchoolHealthMetrics
import com.schoolos.android.domain.model.ExecutiveDecisionType
import com.schoolos.android.domain.model.GtkSupervisionOverview
import com.schoolos.android.domain.repository.AcademicRepository
import com.schoolos.android.domain.repository.AchievementRepository
import com.schoolos.android.domain.repository.AnalyticsRepository
import com.schoolos.android.domain.repository.AssignmentRepository
import com.schoolos.android.domain.repository.AuthRepository
import com.schoolos.android.domain.repository.GradeRepository
import com.schoolos.android.domain.repository.LearningMaterialRepository
import com.schoolos.android.domain.repository.NotificationRepository
import com.schoolos.android.domain.repository.ProgressRepository
import com.schoolos.android.domain.repository.QuizRepository
import com.schoolos.android.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import javax.inject.Inject

data class UrgentTeachingSession(
    val sessionId: String,
    val subjectName: String,
    val className: String,
    val scheduledTimeStr: String,
    val minutesUntilStart: Long,
    val isLive: Boolean,
    val isOneHourWarning: Boolean,
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val userRole: String = "student",
    val userEmail: String = "",
    val userAvatarUrl: String? = null,
    val schoolName: String = "",
    val schoolLogoUrl: String? = null,
    val unreadCount: Int = 0,
    val gradeAverage: String = "-",
    val gradeStatus: String = "Belum ada data nilai",
    val gradeTrendPoints: List<Float> = emptyList(),
    val topGradeSubjects: List<SubjectGradeSummary> = emptyList(),
    val studentProgress: Progress? = null,
    val progressPercentage: Float = 0f,
    val weeklyActivity: WeeklyActivity? = null,
    val assignmentsCount: String = "0",
    val xpCount: String = "0",
    val dailyQuestSummary: DailyQuest? = null,
    val badgeCount: String = "0",
    val teacherScheduleCount: String = "0",
    val teacherAttendanceRate: String = "-",
    val teacherPendingCount: String = "0",
    val teacherQuizzesCount: String = "0",
    val teacherMaterialsCount: String = "0",
    val teacherAssignments: List<Assignment> = emptyList(),
    val assignmentsReadyToGrade: List<Assignment> = emptyList(),
    val teacherAnnouncements: List<Notification> = emptyList(),
    val activeSessionSubject: String = "-",
    val activeSessionClass: String = "-",
    val homeroomClass: String = "",
    val todaySessions: List<LearningSession> = emptyList(),
    val urgentTeachingSession: UrgentTeachingSession? = null,
    val nextSessionSubject: String = "-",
    val nextSessionRoom: String = "-",
    val nextSessionTime: String = "-",
    val nextSessionIsLive: Boolean = false,
    val childName: String = "",
    val childId: String = "",
    val parentAttendanceRate: String = "-",
    val parentPresentDays: String = "-",
    val parentPermitDays: String = "-",
    val parentAbsentDays: String = "-",
    val parentAssignmentsCount: String = "0",
    val parentActivities: List<ActivityItem> = emptyList(),
    val teacherClasses: List<AcademicClass> = emptyList(),
    val teacherSubjects: List<AcademicSubject> = emptyList(),
    val activeReadingHistory: List<BookReadingItem> = emptyList(),
    val recommendedSibiBook: LibraryBook? = null,
    val totalStudentsCount: String = "0",
    val schoolHealthMetrics: SchoolHealthMetrics? = null,
    val gtkSupervisionOverview: GtkSupervisionOverview? = null,
    val userIdentifier: String = "",
    val studentAssignments: List<Assignment> = emptyList(),
    val studentMaterials: List<com.schoolos.android.domain.model.LearningMaterial> = emptyList(),
    val studyTracker: com.schoolos.android.domain.model.StudyTracker? = null,
    val streakDays: Int = 5,
    val isExecutingDecision: Boolean = false,
    val isRefreshing: Boolean = false,
    val activeStartedQuizId: String? = null,
    val activeStartedQuizTitle: String? = null,
    val activeStartedQuizIsResume: Boolean = false,
    val activeLiveExams: List<com.schoolos.android.domain.model.Quiz> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val authManager: AuthManager,
    private val notificationRepository: NotificationRepository,
    private val gradeRepository: GradeRepository,
    private val progressRepository: ProgressRepository,
    private val academicRepository: AcademicRepository,
    private val assignmentRepository: AssignmentRepository,
    private val achievementRepository: AchievementRepository,
    private val sessionRepository: SessionRepository,
    private val quizRepository: QuizRepository,
    private val learningMaterialRepository: LearningMaterialRepository,
    private val readingHistoryManager: ReadingHistoryManager,
    private val firebaseRtdbManager: com.schoolos.android.core.firebase.FirebaseRealtimeDatabaseManager,
    private val gamificationRepository: com.schoolos.android.domain.repository.GamificationRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val chatManager: ChatManager,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()

    private var lastSyncTimestamp: Long = 0L
    private var isSyncInProgress: Boolean = false
    private var hasLoadedInitialData: Boolean = false
    private var currentAuth = AuthState()
    private var cachedClassMap: Map<String, String> = emptyMap()
    private var cachedSubjectMap: Map<String, String> = emptyMap()
    private var cachedStudentQuizzes: List<com.schoolos.android.domain.model.Quiz> = emptyList()
    private var teacherScheduledClassIds: Set<String> = emptySet()
    private var teacherScheduledClassNames: Set<String> = emptySet()

    private var lastUnreadRefreshTimestamp: Long = 0L

    init {
        observeAuthState()
        observeNotifications()
        startTeacherUrgentTicker()
    }

    private fun startTeacherUrgentTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                if (currentAuth.isTeacher && _state.value.todaySessions.isNotEmpty()) {
                    val teacherUserId = currentAuth.userId ?: ""
                    val teacherName = currentAuth.name ?: ""
                    val mySessions = _state.value.todaySessions.filter { s ->
                        (teacherUserId.isNotBlank() && (s.teacherId == teacherUserId || s.substituteTeacherId == teacherUserId)) ||
                        (teacherName.isNotBlank() && s.teacherName?.equals(teacherName, ignoreCase = true) == true)
                    }
                    if (mySessions.isNotEmpty()) {
                        TeacherScheduleReminderManager.scheduleReminders(context, mySessions)
                    }
                    val updatedUrgent = evaluateUrgentSession(
                        if (mySessions.isNotEmpty()) mySessions else _state.value.todaySessions,
                        cachedClassMap,
                        cachedSubjectMap,
                        currentAuth.className ?: ""
                    )
                    if (_state.value.urgentTeachingSession != updatedUrgent) {
                        _state.update { it.copy(urgentTeachingSession = updatedUrgent) }
                    }
                } else if (!currentAuth.isTeacher && !currentAuth.isPrincipal && !currentAuth.isParent && cachedStudentQuizzes.isNotEmpty()) {
                    val refreshedOpenExams = computeActiveTodayExamsForStudent(
                        quizzes = cachedStudentQuizzes,
                        studentEnrolledClass = currentAuth.className?.trim()?.takeIf { it.isNotBlank() && !it.equals("ALL", ignoreCase = true) },
                    )
                    if (refreshedOpenExams.map { it.id } != _state.value.activeLiveExams.map { it.id }) {
                        val prioritizedExam = refreshedOpenExams.firstOrNull()
                        _state.update { current ->
                            current.copy(
                                activeLiveExams = refreshedOpenExams,
                                activeStartedQuizId = prioritizedExam?.id,
                                activeStartedQuizTitle = prioritizedExam?.title,
                                activeStartedQuizIsResume = prioritizedExam?.studentAttemptStatus.equals("in_progress", ignoreCase = true),
                            )
                        }
                    }
                }
            }
        }
    }

    private fun computeActiveTodayExamsForStudent(
        quizzes: List<com.schoolos.android.domain.model.Quiz>,
        studentEnrolledClass: String?,
    ): List<com.schoolos.android.domain.model.Quiz> {
        val nowMs = System.currentTimeMillis()
        return quizzes.filter { q ->
            val classMatch = studentEnrolledClass == null ||
                com.schoolos.android.core.designsystem.matchesClassFilter(q.className, studentEnrolledClass) ||
                (q.className.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesClassFilter(q.title, studentEnrolledClass))
            classMatch && q.isActiveTodayForStudent(nowMs)
        }.sortedWith(
            compareByDescending<com.schoolos.android.domain.model.Quiz> {
                it.studentAttemptStatus.equals("in_progress", ignoreCase = true)
            }.thenByDescending {
                it.examMode.equals("PROCTORED_CBT", ignoreCase = true) || it.requiresToken
            }.thenBy {
                com.schoolos.android.domain.model.Quiz.parseIsoInstantOrNull(it.endAt)?.toEpochMilli() ?: Long.MAX_VALUE
            }.thenBy {
                com.schoolos.android.domain.model.Quiz.parseIsoInstantOrNull(it.releaseAt ?: it.startAt)?.toEpochMilli() ?: Long.MAX_VALUE
            }
        )
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            notificationRepository.getUnreadCountFlow().collect { localCount ->
                _state.update { current ->
                    if (localCount > 0 || current.unreadCount == 0) {
                        current.copy(unreadCount = localCount)
                    } else {
                        current
                    }
                }
            }
        }
        refreshUnreadCount(force = true)
    }

    fun refreshUnreadCount(force: Boolean = false) {
        val now = System.currentTimeMillis()
        if (!force && (now - lastUnreadRefreshTimestamp) < 5_000L) return
        lastUnreadRefreshTimestamp = now
        viewModelScope.launch {
            notificationRepository.getUnreadCount().onSuccess { count ->
                _state.update { it.copy(unreadCount = count) }
            }
        }
    }

    fun executePrincipalDecision(
        decisionType: ExecutiveDecisionType,
        targetId: String,
        targetName: String,
        title: String,
        instructions: String,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isExecutingDecision = true) }
            val result = analyticsRepository.executePrincipalDecision(
                decisionType = decisionType,
                targetId = targetId,
                targetName = targetName,
                title = title,
                instructions = instructions
            )
            _state.update { it.copy(isExecutingDecision = false) }
            result.onSuccess { msg ->
                onComplete(msg)
                // Refresh analytics metrics to reflect immediate decision impact
                analyticsRepository.getSchoolStabilityMetrics().onSuccess { metrics ->
                    _state.update { it.copy(schoolHealthMetrics = metrics) }
                }
            }.onFailure { err ->
                onComplete(err.toHumanReadableError("Gagal mengeksekusi keputusan pimpinan."))
            }
        }
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            authManager.authState.collect { auth ->
                val authChanged = currentAuth.userId != auth.userId || currentAuth.role != auth.role || currentAuth.tenantId != auth.tenantId
                currentAuth = auth
                val name = if (!auth.name.isNullOrBlank()) auth.name!! else "Pengguna Akselerasi-Edu"
                val role = if (!auth.role.isNullOrBlank()) auth.role!! else "student"
                val homeroom = auth.className ?: ""
                val child = auth.childName ?: ""
                val cId = auth.childId ?: ""

                _state.update { current ->
                    val effectiveClass = current.activeSessionClass.takeIf { it.isNotBlank() && it != "-" && !isUuid(it) }
                        ?: homeroom.takeIf { it.isNotBlank() && !isUuid(it) }
                        ?: "-"
                    current.copy(
                        userName = name,
                        userRole = role,
                        userEmail = auth.email ?: "",
                        userAvatarUrl = auth.avatarUrl,
                        schoolName = auth.schoolName ?: "",
                        schoolLogoUrl = auth.schoolLogoUrl,
                        userIdentifier = auth.identifier ?: "",
                        homeroomClass = homeroom,
                        activeSessionClass = effectiveClass,
                        childName = child,
                        childId = cId,
                    )
                }

                if (auth.isLoggedIn) {
                    syncData(silent = hasLoadedInitialData && !isDataEmpty(), force = authChanged)
                }
            }
        }
        viewModelScope.launch {
            if (authManager.isLoggedIn) {
                authRepository.getCurrentUser()
            }
        }
    }

    private fun isDataEmpty(): Boolean {
        val current = _state.value
        return current.todaySessions.isEmpty() &&
            current.teacherAssignments.isEmpty() &&
            current.topGradeSubjects.isEmpty() &&
            current.studentProgress == null &&
            current.activeReadingHistory.isEmpty() &&
            current.recommendedSibiBook == null
    }

    /**
     * Public manual or swipe-to-refresh method called by HomeScreen.
     */
    fun refresh(isPullRefresh: Boolean = false) {
        if (isPullRefresh) {
            _state.update { it.copy(isRefreshing = true) }
        } else if (!hasLoadedInitialData || isDataEmpty()) {
            _state.update { it.copy(isLoading = true) }
        }
        refreshUnreadCount()
        viewModelScope.launch {
            try {
                withTimeoutOrNull(15000L) {
                    syncData(
                        silent = !isPullRefresh && hasLoadedInitialData && !isDataEmpty(),
                        force = isPullRefresh || isDataEmpty()
                    )
                }
            } catch (e: Exception) {
                timber.log.Timber.e(e, "Error refreshing home data")
            } finally {
                _state.update { it.copy(isRefreshing = false, isLoading = false) }
            }
        }
    }

    private fun isUuid(str: String?): Boolean {
        if (str.isNullOrBlank()) return false
        val clean = str.trim()
        return clean.length >= 32 && clean.contains("-")
    }

    private fun parseTime(iso: String): String {
        return try {
            val dt = Instant.parse(iso).atZone(ZoneId.systemDefault())
            val formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
            "${dt.format(formatter)} WIB"
        } catch (_: Exception) {
            "Hari ini"
        }
    }

    private suspend fun syncData(silent: Boolean, force: Boolean = false) {
        if (isSyncInProgress && !force) return
        val emptyData = isDataEmpty()
        if (!force && hasLoadedInitialData && !emptyData && System.currentTimeMillis() - lastSyncTimestamp < 15_000L) return
        isSyncInProgress = true
        if (!silent || emptyData) {
            _state.update { it.copy(isLoading = true) }
        }
        try {
            lastSyncTimestamp = System.currentTimeMillis()
            val auth = currentAuth
            val isParent = auth.isParent
            val isPrincipal = auth.isPrincipal
            val isTeacher = auth.isTeacher && !isPrincipal
            val isStudent = auth.isStudent
            val homeroom = auth.className ?: ""

            val targetClassId = when {
                isStudent || isParent -> auth.classId?.takeIf { it.isNotBlank() }
                else -> null
            }

            // 1. Real-time Learning Sessions Sync (Filtered to Today's Agenda)
            sessionRepository.getSessions(targetClassId).onSuccess { sessions ->
            val today = LocalDate.now()
            val todaySessions = sessions.filter { s ->
                val scheduled = s.scheduledAt?.let { parseDate(it) }
                val started = s.startedAt?.let { parseDate(it) }
                val sDate = s.sessionDate?.let { try { LocalDate.parse(it.substringBefore("T")) } catch (_: Exception) { null } }
                
                val isDateToday = scheduled == today || started == today || sDate == today
                if (s.status.equals("active", ignoreCase = true)) {
                    isDateToday || (scheduled == null && started == null && sDate == null)
                } else {
                    isDateToday
                }
            }.sortedWith(
                compareBy<LearningSession> {
                    if (it.status.equals("active", ignoreCase = true)) 0 else 1
                }.thenBy { it.scheduledAt ?: it.startedAt ?: "" }
            )

            teacherScheduledClassIds = sessions.mapNotNull { it.classId }.filter { it.isNotBlank() }.toSet()
            teacherScheduledClassNames = sessions.mapNotNull { it.className }.filter { it.isNotBlank() && !isUuid(it) }.toSet()

            // Resolve class & subject name maps so UUIDs are NEVER passed to UI
            val classList = academicRepository.getClasses().getOrNull() ?: emptyList()
            val classMap = classList.associate { it.id to it.name }
            val subjectList = academicRepository.getSubjects().getOrNull() ?: emptyList()
            val subjectMap = subjectList.associate { it.id to it.name }
            cachedClassMap = classMap
            cachedSubjectMap = subjectMap

            val teacherUserId = currentAuth.userId ?: ""
            val teacherName = currentAuth.name ?: ""

            // STRICT: Teachers must ONLY receive sessions they are assigned to teach.
            // Never fallback to all school sessions when the teacher has no classes scheduled today.
            val effectiveTodaySessions = if (isTeacher) {
                todaySessions.filter { s ->
                    isTeacherSession(s, teacherUserId, teacherName)
                }
            } else {
                todaySessions
            }

            if (isTeacher && effectiveTodaySessions.isNotEmpty()) {
                TeacherScheduleReminderManager.scheduleReminders(context, effectiveTodaySessions)
            }

            val urgentSession = if (isTeacher) {
                evaluateUrgentSession(effectiveTodaySessions, classMap, subjectMap, homeroom)
            } else null

            // Real-time active session check: must belong to the teacher / effective sessions and have status == "active"
            val liveSession = effectiveTodaySessions.firstOrNull { it.status.equals("active", ignoreCase = true) }
            val isLive = liveSession != null

            val upcomingSession = effectiveTodaySessions.firstOrNull { it.status.equals("scheduled", ignoreCase = true) }
                ?: effectiveTodaySessions.firstOrNull()

            val displaySession = liveSession ?: upcomingSession

            val nextSubj = if (displaySession != null) {
                cleanSubjectName(displaySession.lessonId, displaySession.subjectName, displaySession.notes, subjectMap)
            } else {
                "-"
            }

            val nextRm = if (displaySession != null) {
                val cls = cleanClassName(displaySession.classId, displaySession.className, classMap, homeroom)
                if (cls.isNotBlank()) cls else (displaySession.room ?: "Ruang Kelas")
            } else {
                "-"
            }

            val timeText = if (isLive) {
                "Sedang Berlangsung"
            } else if (upcomingSession != null) {
                upcomingSession.scheduledAt?.let { parseTime(it) } ?: "Hari ini"
            } else {
                "-"
            }

            val activeTeacherSession = liveSession
            val activeSubj = if (activeTeacherSession != null) {
                cleanSubjectName(activeTeacherSession.lessonId, activeTeacherSession.subjectName, activeTeacherSession.notes, subjectMap)
            } else if (isTeacher && currentAuth.subject != null && currentAuth.subject?.isNotBlank() == true) {
                currentAuth.subject.orEmpty()
            } else if (_state.value.activeSessionSubject.isNotBlank() && _state.value.activeSessionSubject != "-" && !isUuid(_state.value.activeSessionSubject)) {
                _state.value.activeSessionSubject
            } else {
                "-"
            }

            val activeClass = if (activeTeacherSession != null) {
                cleanClassName(activeTeacherSession.classId, activeTeacherSession.className, classMap, homeroom)
            } else if (homeroom.isNotBlank() && !isUuid(homeroom)) {
                homeroom
            } else {
                "-"
            }

            val scheduleCount = effectiveTodaySessions.size
            val attendanceRate = if (effectiveTodaySessions.isNotEmpty()) {
                val completedOrActive = effectiveTodaySessions.count {
                    it.status.equals("completed", ignoreCase = true) || it.status.equals("active", ignoreCase = true)
                }
                val pct = (completedOrActive.toFloat() / effectiveTodaySessions.size.toFloat()) * 100f
                "${pct.toInt()}%"
            } else {
                "0%"
            }

            _state.update { current ->
                current.copy(
                    todaySessions = effectiveTodaySessions,
                    urgentTeachingSession = urgentSession,
                    nextSessionSubject = nextSubj,
                    nextSessionRoom = nextRm,
                    nextSessionTime = timeText,
                    nextSessionIsLive = isLive,
                    teacherScheduleCount = scheduleCount.toString(),
                    teacherAttendanceRate = attendanceRate,
                    activeSessionSubject = activeSubj,
                    activeSessionClass = activeClass,
                )
            }
        }

        // 2. Unread Notifications Count
        notificationRepository.getUnreadCount().onSuccess { count ->
            _state.update { it.copy(unreadCount = count) }
        }

        // 3. Role-specific real-time metrics (run concurrently for fast first-paint & thumbnails)
        if (isStudent) {
            val studentEnrolledClass = (currentAuth.className ?: auth.className)?.trim()?.takeIf { it.isNotBlank() && !it.equals("ALL", ignoreCase = true) }
            val studentId = auth.userId ?: ""

            coroutineScope {
                launch {
                    gradeRepository.getGradebook().onSuccess { entries ->
                        val validScores = entries.mapNotNull { it.rawScore ?: it.weightedScore }
                        val trendPoints = validScores.map { it.toFloat() }
                        val avg = if (validScores.isNotEmpty()) validScores.average() else 0.0
                        val avgStr = if (validScores.isNotEmpty()) String.format(Locale.US, "%.1f", avg) else "-"
                        val statusStr = if (validScores.isNotEmpty()) {
                            "${validScores.size} Capaian Modul Terdata"
                        } else {
                            "Belum ada data capaian modul"
                        }

                        val subjectMap = academicRepository.getSubjects().getOrDefault(emptyList()).associate { it.id to it.name }
                        val subjectIds = entries.map { it.subjectId }.distinct()
                        val summaries = subjectIds.mapNotNull { id ->
                            val realName = subjectMap[id] ?: return@mapNotNull null
                            entries.toSubjectSummary(id, realName)
                        }.sortedByDescending { summary -> summary.finalScore }

                        _state.update { current ->
                            current.copy(
                                gradeAverage = avgStr,
                                gradeStatus = statusStr,
                                gradeTrendPoints = trendPoints,
                                topGradeSubjects = summaries,
                            )
                        }
                    }
                }

                launch {
                    progressRepository.getProgress("").onSuccess { progress ->
                        val pct = (progress.overallProgress / 100.0).toFloat().coerceIn(0f, 1f)
                        _state.update { current ->
                            current.copy(
                                studentProgress = progress,
                                progressPercentage = pct,
                            )
                        }
                    }
                }

                launch {
                    progressRepository.getWeeklyActivity().onSuccess { weekly ->
                        _state.update { it.copy(weeklyActivity = weekly) }
                    }.onFailure { err ->
                        timber.log.Timber.w(err, "Failed to load student weekly activity")
                    }
                }

                launch {
                    progressRepository.getStudyTracker().onSuccess { tracker ->
                        _state.update { it.copy(studyTracker = tracker) }
                    }.onFailure { err ->
                        timber.log.Timber.w(err, "Failed to load student study tracker")
                    }
                }

                launch {
                    assignmentRepository.getAssignments(classId = "").onSuccess { assignments ->
                        val releasedOnly = assignments.filterNot { it.isBlockedUnpublishedForStudent }
                        val scopedAssignments = if (studentEnrolledClass != null) {
                            releasedOnly.filter { a ->
                                com.schoolos.android.core.designsystem.matchesClassFilter(a.className, studentEnrolledClass) ||
                                (a.className.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesClassFilter(a.title, studentEnrolledClass))
                            }
                        } else releasedOnly
                        val activePendingCount = scopedAssignments.count { a ->
                            val isCompleted = a.status.equals("submitted", ignoreCase = true) || a.status.equals("graded", ignoreCase = true)
                            !isCompleted && !isAssignmentPastDue(a.dueAt)
                        }
                        _state.update { it.copy(assignmentsCount = activePendingCount.toString(), studentAssignments = scopedAssignments) }
                    }
                }

                launch {
                    quizRepository.getQuizzes(classId = "").onSuccess { quizzes ->
                        cachedStudentQuizzes = quizzes
                        val openExams = computeActiveTodayExamsForStudent(quizzes, studentEnrolledClass)
                        val prioritizedExam = openExams.firstOrNull()

                        _state.update { current ->
                            current.copy(
                                activeLiveExams = openExams,
                                activeStartedQuizId = prioritizedExam?.id,
                                activeStartedQuizTitle = prioritizedExam?.title,
                                activeStartedQuizIsResume = prioritizedExam?.studentAttemptStatus.equals("in_progress", ignoreCase = true),
                            )
                        }
                    }
                }

                launch {
                    achievementRepository.getAchievements().onSuccess { achievements ->
                        val earned = achievements.filter { !it.earnedAt.isNullOrBlank() }
                        _state.update { current -> current.copy(badgeCount = earned.size.toString()) }
                    }
                }

                launch {
                    gamificationRepository.getGamificationStatus().onSuccess { gamification ->
                        _state.update { current ->
                            current.copy(
                                xpCount = gamification.totalXp.toString(),
                                streakDays = gamification.streakDays,
                            )
                        }
                    }
                }

                launch {
                    // Reading History, Materials (with thumbnails) & SIBI Book Recommendations
                    val localHistory = readingHistoryManager.getReadingHistory(studentId).filter { !it.isCompleted }
                    val assignedMaterialsResult = learningMaterialRepository.getMaterials()
                    val scopedMaterials = assignedMaterialsResult.getOrNull()?.let { list ->
                        if (studentEnrolledClass != null) {
                            list.filter { m ->
                                com.schoolos.android.core.designsystem.matchesClassFilter(m.className, studentEnrolledClass) ||
                                (m.className.isNullOrBlank() && com.schoolos.android.core.designsystem.matchesClassFilter(m.title, studentEnrolledClass))
                            }
                        } else list
                    } ?: emptyList()
                    _state.update {
                        it.copy(
                            teacherMaterialsCount = scopedMaterials.size.toString(),
                            studentMaterials = scopedMaterials,
                        )
                    }
                    val allServerMaterials = assignedMaterialsResult.getOrNull().orEmpty()
                    val materialById = allServerMaterials.associateBy { it.id }
                    val materialByTitleWithThumb = allServerMaterials
                        .filter { !it.thumbnailUrl.isNullOrBlank() }
                        .associateBy { it.title.trim().lowercase() }
                    val enrichedLocalHistory = localHistory.map { item ->
                        if (!item.coverUrl.isNullOrBlank()) {
                            item
                        } else {
                            val matchedMat = materialById[item.materialId ?: item.id]
                                ?: materialById[item.id]
                                ?: materialByTitleWithThumb[item.title.trim().lowercase()]
                            if (matchedMat?.thumbnailUrl != null) item.copy(coverUrl = matchedMat.thumbnailUrl) else item
                        }
                    }
                    val assignedBookItems = assignedMaterialsResult.getOrNull()?.filter { mat ->
                        (mat.startPage != null || mat.materialType == MaterialType.DOCUMENT || mat.materialType == MaterialType.ARTICLE) && !mat.isCompleted
                    }?.map { mat ->
                        BookReadingItem(
                            id = mat.id,
                            title = mat.title,
                            author = mat.teacherName?.takeIf { it.isNotBlank() && !it.equals("Guru Pengampu", ignoreCase = true) } ?: "Guru Mata Pelajaran",
                            publisher = if (mat.startPage != null) "Materi Sekolah" else "Artikel Naskah",
                            subjectName = mat.subject,
                            gradeLevelName = mat.className,
                            coverUrl = mat.thumbnailUrl,
                            fileUrl = mat.mediaUrl,
                            currentPage = mat.startPage ?: 1,
                            totalPages = mat.endPage ?: 50,
                            startPage = mat.startPage,
                            endPage = mat.endPage,
                            isCompleted = mat.isCompleted,
                            materialId = mat.id,
                        )
                    } ?: emptyList()

                    val combinedHistory = (enrichedLocalHistory + assignedBookItems.filter { assigned ->
                        enrichedLocalHistory.none { it.id == assigned.id || (assigned.fileUrl != null && it.fileUrl == assigned.fileUrl) }
                    }).sortedByDescending { it.lastReadAt ?: "" }

                    if (combinedHistory.isNotEmpty()) {
                        _state.update { it.copy(activeReadingHistory = combinedHistory, recommendedSibiBook = null) }

                        val currentWeekly = _state.value.weeklyActivity
                        if (currentWeekly != null) {
                            val updatedDays = currentWeekly.days.map { day ->
                                val matchingReadings = combinedHistory.filter { item ->
                                    val itemDate = item.lastReadAt?.take(10)
                                    itemDate == day.date && day.activities.none { act -> act.title == item.title }
                                }
                                if (matchingReadings.isNotEmpty()) {
                                    val newActs = day.activities.toMutableList()
                                    matchingReadings.forEach { r ->
                                        newActs.add(
                                            com.schoolos.android.domain.model.DailyActivityItem(
                                                id = r.id,
                                                title = r.title,
                                                category = "MATERIAL",
                                                categoryLabel = "Materi Belajar",
                                                subType = "Modul PDF",
                                                subjectName = r.subjectName ?: "Pembelajaran",
                                                time = r.lastReadAt?.substringAfter('T')?.take(5) ?: "Hari ini"
                                            )
                                        )
                                    }
                                    day.copy(
                                        materialsCount = day.materialsCount + matchingReadings.size,
                                        totalCount = day.totalCount + matchingReadings.size,
                                        activities = newActs
                                    )
                                } else {
                                    day
                                }
                            }
                            val totalAct = updatedDays.sumOf { it.totalCount }
                            val totalMat = updatedDays.sumOf { it.materialsCount }
                            val peak = updatedDays.maxByOrNull { it.totalCount }
                            _state.update {
                                it.copy(
                                    weeklyActivity = currentWeekly.copy(
                                        days = updatedDays,
                                        totalActivities = totalAct,
                                        totalMaterials = totalMat,
                                        peakDay = peak?.dayName ?: currentWeekly.peakDay,
                                        peakCount = peak?.totalCount ?: currentWeekly.peakCount,
                                        activeDaysCount = updatedDays.count { d -> d.totalCount > 0 }
                                    )
                                )
                            }
                        }
                    } else {
                        val studentClassName = (currentAuth.className ?: auth.className ?: "").lowercase()
                        val studentClassNum = Regex("\\d+").find(studentClassName)?.value?.toIntOrNull()

                        learningMaterialRepository.getLibraryBooks(recommendations = true).onSuccess { books ->
                            val gradeMatchedBooks = books.filter { book ->
                                val t = book.title.lowercase()
                                val isNotTeacherGuide = !t.contains("panduan guru") && !t.contains("buku guru")
                                if (!isNotTeacherGuide) return@filter false

                                if (studentClassNum != null) {
                                    book.classLevel == studentClassNum ||
                                    book.gradeLevelName?.contains(studentClassNum.toString()) == true ||
                                    t.contains("kelas $studentClassNum") ||
                                    (studentClassNum == 5 && (t.contains("kelas v") || t.contains("kelas 5"))) ||
                                    (studentClassNum == 4 && (t.contains("kelas iv") || t.contains("kelas 4"))) ||
                                    (studentClassNum == 6 && (t.contains("kelas vi") || t.contains("kelas 6"))) ||
                                    (studentClassNum == 7 && (t.contains("kelas vii") || t.contains("kelas 7"))) ||
                                    (studentClassNum == 8 && (t.contains("kelas viii") || t.contains("kelas 8"))) ||
                                    (studentClassNum == 9 && (t.contains("kelas ix") || t.contains("kelas 9"))) ||
                                    (studentClassNum == 10 && (t.contains("kelas x") || t.contains("kelas 10"))) ||
                                    (studentClassNum == 11 && (t.contains("kelas xi") || t.contains("kelas 11"))) ||
                                    (studentClassNum == 12 && (t.contains("kelas xii") || t.contains("kelas 12")))
                                } else true
                            }

                            val candidateBooks = if (gradeMatchedBooks.isNotEmpty()) gradeMatchedBooks else books.filter {
                                val t = it.title.lowercase()
                                !t.contains("panduan guru") && !t.contains("buku guru")
                            }

                            val recommended = candidateBooks.firstOrNull { book ->
                                val t = book.title.lowercase()
                                t.contains("koding") || t.contains("informatika") || t.contains("bahasa") || t.contains("matematika") || t.contains("ilmu pengetahuan") || t.contains("pancasila")
                            } ?: candidateBooks.firstOrNull() ?: books.firstOrNull()

                            _state.update { it.copy(activeReadingHistory = emptyList(), recommendedSibiBook = recommended) }
                        }
                    }
                }
            }
        } else if (isPrincipal) {
            // ── PRINCIPAL EXECUTIVE SUITE & SCHOOL STABILITY ANALYTICS ──
            analyticsRepository.getSchoolStabilityMetrics().onSuccess { metrics ->
                _state.update { it.copy(schoolHealthMetrics = metrics) }
            }
            viewModelScope.launch {
                analyticsRepository.getGtkSupervisionOverview().onSuccess { overview ->
                    _state.update { it.copy(gtkSupervisionOverview = overview) }
                }
            }
            academicRepository.getClassStudents("ALL").onSuccess { students ->
                _state.update { it.copy(totalStudentsCount = students.size.toString()) }
            }
            assignmentRepository.getAssignments(classId = "").onSuccess { assignments ->
                applyStaffAssignments(assignments)
            }
            notificationRepository.getNotifications(page = 1).onSuccess { notifs ->
                _state.update { it.copy(
                    teacherAnnouncements = notifs.take(3),
                ) }
            }
            learningMaterialRepository.getMaterials().onSuccess { materials ->
                _state.update { it.copy(teacherMaterialsCount = materials.size.toString()) }
            }
            quizRepository.getQuizzes(classId = "").onSuccess { quizzes ->
                _state.update { it.copy(teacherQuizzesCount = quizzes.size.toString()) }
            }
            academicRepository.getClasses().onSuccess { classes ->
                _state.update { it.copy(teacherClasses = classes.filter { !isUuid(it.name) }) }
            }
            academicRepository.getSubjects().onSuccess { subjects ->
                _state.update { it.copy(teacherSubjects = subjects) }
            }
            syncPrincipalAiContext(_state.value)
        } else if (isTeacher) {
            // Fetch official GTK / Dapodik biodata from PostgreSQL via SSOT backend
            authRepository.getTeacherOfficialBiodata().onSuccess { biodata ->
                val realSubject = biodata.subject?.takeIf { it.isNotBlank() }
                val realRombel = biodata.classesAssigned?.takeIf { it.isNotBlank() }
                _state.update { current ->
                    val activeSubj = if (current.activeSessionSubject.isBlank() || current.activeSessionSubject == "-" || isUuid(current.activeSessionSubject)) {
                        realSubject ?: current.activeSessionSubject
                    } else current.activeSessionSubject
                    val activeCls = if (current.activeSessionClass.isBlank() || current.activeSessionClass == "-" || isUuid(current.activeSessionClass)) {
                        realRombel ?: current.activeSessionClass
                    } else current.activeSessionClass
                    val homeroomResolved = realRombel ?: current.homeroomClass
                    current.copy(
                        activeSessionSubject = activeSubj,
                        activeSessionClass = activeCls,
                        homeroomClass = homeroomResolved,
                    )
                }
            }
            // Fetch total registered students across school from Railway PostgreSQL
            academicRepository.getClassStudents("ALL").onSuccess { students ->
                _state.update { it.copy(totalStudentsCount = students.size.toString()) }
            }
            assignmentRepository.getAssignments(classId = "").onSuccess { assignments ->
                applyStaffAssignments(assignments)
            }
            notificationRepository.getNotifications(page = 1).onSuccess { notifs ->
                _state.update { it.copy(
                    teacherAnnouncements = notifs.take(3),
                ) }
            }
            learningMaterialRepository.getMaterials().onSuccess { materials ->
                _state.update { it.copy(teacherMaterialsCount = materials.size.toString()) }
            }
            quizRepository.getQuizzes(classId = "").onSuccess { quizzes ->
                _state.update { it.copy(teacherQuizzesCount = quizzes.size.toString()) }
            }
            academicRepository.getClasses().onSuccess { classes ->
                val validClasses = classes.filter { !isUuid(it.name) }
                val teacherUserId = currentAuth.userId ?: ""

                // Find explicit homeroom class matching the teacher's userId or auth homeroom name
                val matchedHomeroomClass = validClasses.find { c ->
                    (teacherUserId.isNotBlank() && c.homeroomTeacherId == teacherUserId) ||
                    (homeroom.isNotBlank() && c.name.equals(homeroom, ignoreCase = true))
                }

                val resolvedHomeroom = matchedHomeroomClass?.name ?: homeroom

                _state.update { current ->
                    val homeroomToUse = resolvedHomeroom.takeIf { it.isNotBlank() && !isUuid(it) }
                        ?: current.homeroomClass.takeIf { it.isNotBlank() && !isUuid(it) }
                        ?: ""
                    val activeCls = homeroomToUse.takeIf { it.isNotBlank() }
                        ?: current.activeSessionClass.takeIf { it.isNotBlank() && it != "-" && !isUuid(it) }
                        ?: validClasses.firstOrNull()?.name
                        ?: "-"
                    current.copy(
                        teacherClasses = validClasses,
                        homeroomClass = homeroomToUse,
                        activeSessionClass = activeCls
                    )
                }
            }
            academicRepository.getSubjects().onSuccess { subjects ->
                _state.update { current ->
                    current.copy(teacherSubjects = subjects)
                }
            }
        } else if (isParent) {
            val targetChildId = auth.childId?.takeIf { it.isNotBlank() }
            progressRepository.getWeeklyActivity(targetChildId).onSuccess { weekly ->
                val activityItems = weekly.days.flatMap { day ->
                    day.activities.map { act ->
                        ActivityItem(
                            title = act.title,
                            description = "${act.categoryLabel} • ${act.subjectName ?: "Mata Pelajaran"}",
                            timestamp = "${day.dayName}, ${act.time}",
                            type = when (act.category) {
                                "ASSIGNMENT" -> ActivityType.ASSIGNMENT
                                "QUIZ" -> ActivityType.GRADE
                                "MATERIAL" -> ActivityType.INFO
                                else -> ActivityType.INFO
                            }
                        )
                    }
                }.take(10)

                _state.update {
                    it.copy(
                        weeklyActivity = weekly,
                        parentActivities = activityItems,
                    )
                }
            }.onFailure { err ->
                timber.log.Timber.w(err, "Failed to load child weekly activity")
            }
            assignmentRepository.getAssignments(classId = "").onSuccess { assignments ->
                val releasedCount = assignments.count { !it.isBlockedUnpublishedForStudent }
                _state.update { current ->
                    current.copy(
                        parentAssignmentsCount = releasedCount.toString(),
                        assignmentsCount = releasedCount.toString()
                    )
                }
            }
        }
    } finally {
        hasLoadedInitialData = true
        _state.update { it.copy(isLoading = false) }
        isSyncInProgress = false
    }
}

    private fun applyStaffAssignments(assignments: List<Assignment>) {
        val readyToGrade = assignments
            .filter { it.isReadyToGrade }
            .sortedWith(
                compareByDescending<Assignment> { it.isExpiredOrClosed }
                    .thenByDescending { it.effectiveUngradedCount }
            )
        val activeNotYetReady = assignments.filter { !it.isReadyToGrade && !it.isExpiredOrClosed && !it.isScheduled }
        val expiredClosedDone = assignments.filter { it.isExpiredOrClosed && !it.isReadyToGrade }
        val scheduled = assignments.filter { !it.isExpiredOrClosed && it.isScheduled }
        val prioritized = (readyToGrade + activeNotYetReady + expiredClosedDone + scheduled).distinctBy { it.id }

        _state.update {
            it.copy(
                teacherPendingCount = assignments.size.toString(),
                teacherAssignments = prioritized.take(4),
                assignmentsReadyToGrade = readyToGrade,
            )
        }
    }

    private fun isTeacherSession(session: LearningSession, teacherUserId: String, teacherName: String): Boolean {
        val cleanUserId = teacherUserId.trim()
        val cleanName = teacherName.trim().replace(Regex("\\s+"), " ").lowercase()

        // 1. Direct ID matches
        if (cleanUserId.isNotBlank()) {
            if (session.teacherId.equals(cleanUserId, ignoreCase = true)) return true
            if (session.substituteTeacherId?.equals(cleanUserId, ignoreCase = true) == true) return true
        }

        // 2. Exact normalized full-name matches (never substring .contains)
        if (cleanName.isNotBlank()) {
            val sTeacher = session.teacherName?.trim()?.replace(Regex("\\s+"), " ")?.lowercase()
            if (!sTeacher.isNullOrBlank() && sTeacher == cleanName) {
                return true
            }
            val sSubTeacher = session.substituteTeacherName?.trim()?.replace(Regex("\\s+"), " ")?.lowercase()
            if (!sSubTeacher.isNullOrBlank() && sSubTeacher == cleanName) {
                return true
            }
        }

        return false
    }

    private fun cleanClassName(cid: String?, cname: String?, classMap: Map<String, String>, homeroom: String): String {
        if (!cname.isNullOrBlank() && !isUuid(cname)) return cname
        val mapped = cid?.let { classMap[it] }
        if (!mapped.isNullOrBlank() && !isUuid(mapped)) return mapped
        if (homeroom.isNotBlank() && !isUuid(homeroom)) return homeroom
        return ""
    }

    private fun cleanSubjectName(lid: String?, sname: String?, notes: String?, subjectMap: Map<String, String>): String {
        if (!sname.isNullOrBlank() && !isUuid(sname)) return sname
        val mapped = lid?.let { subjectMap[it] }
        if (!mapped.isNullOrBlank()) return mapped
        val notePart = notes?.substringBefore(" • ")?.trim()
        if (!notePart.isNullOrBlank() && !isUuid(notePart)) return notePart
        return "Pelajaran"
    }

    private fun evaluateUrgentSession(
        sessions: List<LearningSession>,
        classMap: Map<String, String>,
        subjectMap: Map<String, String>,
        homeroom: String
    ): UrgentTeachingSession? {
        if (sessions.isEmpty()) return null
        val now = System.currentTimeMillis()

        // 1. Live or current session (status == "active" or now is within startMs until startMs + 2 hours)
        val liveOrCurrent = sessions.firstOrNull { s ->
            if (s.status.equals("active", ignoreCase = true)) return@firstOrNull true
            val startMs = TeacherScheduleReminderManager.getSessionStartEpochMs(s)
            if (startMs != null && now >= startMs && now < (startMs + 2 * 3600_000L) && !s.status.equals("completed", ignoreCase = true)) {
                return@firstOrNull true
            }
            false
        }

        if (liveOrCurrent != null) {
            val startMs = TeacherScheduleReminderManager.getSessionStartEpochMs(liveOrCurrent) ?: now
            val subj = cleanSubjectName(liveOrCurrent.lessonId, liveOrCurrent.subjectName, liveOrCurrent.notes, subjectMap)
            val cls = cleanClassName(liveOrCurrent.classId, liveOrCurrent.className, classMap, homeroom).ifBlank { liveOrCurrent.room ?: "Kelas" }
            val timeStr = TeacherScheduleReminderManager.formatHourMinute(startMs)
            return UrgentTeachingSession(
                sessionId = liveOrCurrent.id,
                subjectName = subj,
                className = cls,
                scheduledTimeStr = timeStr,
                minutesUntilStart = 0L,
                isLive = true,
                isOneHourWarning = false,
            )
        }

        // 2. Upcoming session starting within 60 minutes
        val upcoming1h = sessions.filter { s ->
            !s.status.equals("completed", ignoreCase = true)
        }.mapNotNull { s ->
            val startMs = TeacherScheduleReminderManager.getSessionStartEpochMs(s) ?: return@mapNotNull null
            val diffMs = startMs - now
            val mins = diffMs / (60 * 1000L)
            if (mins in 0..60) Pair(s, mins) else null
        }.minByOrNull { it.second }

        if (upcoming1h != null) {
            val session = upcoming1h.first
            val mins = upcoming1h.second
            val startMs = TeacherScheduleReminderManager.getSessionStartEpochMs(session) ?: now
            val subj = cleanSubjectName(session.lessonId, session.subjectName, session.notes, subjectMap)
            val cls = cleanClassName(session.classId, session.className, classMap, homeroom).ifBlank { session.room ?: "Kelas" }
            val timeStr = TeacherScheduleReminderManager.formatHourMinute(startMs)
            return UrgentTeachingSession(
                sessionId = session.id,
                subjectName = subj,
                className = cls,
                scheduledTimeStr = timeStr,
                minutesUntilStart = mins,
                isLive = false,
                isOneHourWarning = true,
            )
        }

        return null
    }

    private fun isAssignmentPastDue(dueAt: String?): Boolean {
        val raw = dueAt?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        return try {
            Instant.parse(raw).isBefore(Instant.now())
        } catch (_: Exception) {
            try {
                ZonedDateTime.parse(raw).toInstant().isBefore(Instant.now())
            } catch (_: Exception) {
                try {
                    LocalDate.parse(raw.substringBefore("T").substringBefore(" "))
                        .isBefore(LocalDate.now(ZoneId.of("Asia/Jakarta")))
                } catch (_: Exception) {
                    false
                }
            }
        }
    }

    private fun parseDate(iso: String): LocalDate? {
        return try {
            Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (_: Exception) {
            try {
                ZonedDateTime.parse(iso).withZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
            } catch (_: Exception) {
                try {
                    LocalDate.parse(iso.substringBefore("T"))
                } catch (_: Exception) { null }
            }
        }
    }

    fun recordReadingProgress(item: BookReadingItem) {
        val studentId = currentAuth.userId ?: ""
        readingHistoryManager.saveReadingProgress(studentId, item)
        val updatedHistory = readingHistoryManager.getReadingHistory(studentId).filter { !it.isCompleted }
        _state.update { it.copy(activeReadingHistory = updatedHistory) }
        val targetMaterialId = item.materialId?.trim()?.takeIf { it.isNotEmpty() }
        if (targetMaterialId != null) {
            viewModelScope.launch {
                progressRepository.updateReadingProgress(targetMaterialId, item.currentPage, item.isCompleted)
                    .onSuccess {
                        progressRepository.getStudyTracker().onSuccess { tracker ->
                            _state.update { it.copy(studyTracker = tracker) }
                        }
                    }
            }
        }
    }

    fun startReadingSibiBook(book: LibraryBook): BookReadingItem {
        val item = BookReadingItem(
            id = book.id,
            title = book.title,
            author = book.author ?: "Pusat Perbukuan",
            publisher = book.publisher ?: "Kemendikdasmen",
            subjectName = book.subjectName ?: "Mata Pelajaran",
            gradeLevelName = book.gradeLevelName,
            coverUrl = book.coverUrl,
            fileUrl = book.fileUrl,
            currentPage = 1,
            totalPages = book.totalPages,
        )
        recordReadingProgress(item)
        return item
    }

    fun markBookCompleted(bookId: String) {
        val studentId = currentAuth.userId ?: ""
        readingHistoryManager.markBookCompleted(studentId, bookId)
        val allHistory = readingHistoryManager.getReadingHistory(studentId)
        val completedItem = allHistory.firstOrNull { it.id == bookId }
        val updatedHistory = allHistory.filter { !it.isCompleted }
        _state.update { it.copy(activeReadingHistory = updatedHistory) }
        val targetMaterialId = completedItem?.materialId?.trim()?.takeIf { it.isNotEmpty() }
        if (targetMaterialId != null) {
            viewModelScope.launch {
                val finalPage = completedItem.endPage ?: completedItem.totalPages
                progressRepository.updateReadingProgress(targetMaterialId, finalPage, true)
                    .onSuccess {
                        progressRepository.getStudyTracker().onSuccess { tracker ->
                            _state.update { it.copy(studyTracker = tracker) }
                        }
                    }
            }
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    private fun syncPrincipalAiContext(state: HomeUiState) {
        val metrics = state.schoolHealthMetrics
        val stability = metrics?.stabilityScore ?: 0
        val level = metrics?.stabilityLevel?.name ?: "STABLE"
        val attendance = metrics?.attendanceRate?.toInt() ?: 0
        val compliance = metrics?.complianceRate?.toInt() ?: 0
        val mastery = metrics?.academicMasteryRate?.toInt() ?: 0
        val anomalies = metrics?.anomalies?.joinToString("; ") { "${it.title}: ${it.description ?: ""}" }?.takeIf { it.isNotBlank() } ?: "Nihil (Kondusif)"
        val sessions = state.todaySessions
        val liveCount = sessions.count { it.status.equals("active", ignoreCase = true) }

        val summary = """
- Indeks Stabilitas PKBM: $stability% ($level)
- Tingkat Kehadiran Warga Belajar: $attendance%
- Keterlaksanaan Sesi Pembelajaran: $compliance%
- Ketercapaian Target KKTP: $mastery%
- Total Warga Belajar Terdaftar: ${state.totalStudentsCount} orang
- Total Rombel Aktif: ${state.teacherClasses.size} rombel
- Modul Pembelajaran Terunggah: ${state.teacherMaterialsCount} modul
- Penugasan Mandiri Aktif: ${state.teacherPendingCount} tugas
- Kuis & Ujian CBT Aktif: ${state.teacherQuizzesCount} asesmen
- Sesi Tutorial Hari Ini: ${sessions.size} sesi ($liveCount sesi berlangsung LIVE)
- Deteksi Early Warning & Anomali: $anomalies
""".trimIndent()

        chatManager.setPrincipalContext(summary)
    }

}
