package com.schoolos.android.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.schoolos.android.core.auth.AuthManager
import com.schoolos.android.core.navigation.NotificationDeepLink
import com.schoolos.android.core.navigation.Screen
import com.schoolos.android.feature.achievements.AchievementScreen
import com.schoolos.android.feature.assignments.AssignmentDetailScreen
import com.schoolos.android.feature.assignments.AssignmentListScreen
import com.schoolos.android.feature.assignments.habits.HabitsScreen
import com.schoolos.android.feature.auth.LoginScreen
import com.schoolos.android.feature.grades.GradeDetailScreen
import com.schoolos.android.feature.grades.GradebookListScreen
import com.schoolos.android.feature.home.AtRiskMonitoringScreen
import com.schoolos.android.feature.home.AtRiskStudentDetailScreen
import com.schoolos.android.feature.home.analytics.TeacherAnalyticsHubScreen
import com.schoolos.android.feature.home.HomeScreen
import com.schoolos.android.feature.home.RombelStudentsScreen
import com.schoolos.android.feature.home.StudentDetailScreen
import com.schoolos.android.feature.home.TeacherPerformanceDetailScreen
import com.schoolos.android.feature.home.TeacherStaffSupervisionScreen
import com.schoolos.android.feature.learning.LearningMaterialDetailScreen
import com.schoolos.android.feature.learning.LearningMaterialListScreen
import com.schoolos.android.feature.notifications.BroadcastCenterScreen
import com.schoolos.android.feature.notifications.NotificationDetailScreen
import com.schoolos.android.feature.notifications.NotificationListScreen
import com.schoolos.android.feature.profile.AboutAppScreen
import com.schoolos.android.feature.profile.NotificationSettingsScreen
import com.schoolos.android.feature.profile.ProfileScreen
import com.schoolos.android.feature.profile.SchoolHelpContactScreen
import com.schoolos.android.feature.profile.SecuritySettingsScreen
import com.schoolos.android.feature.profile.StudentOfficialProfileScreen
import com.schoolos.android.feature.profile.StudentDossierScreen
import com.schoolos.android.feature.profile.TeacherOfficialProfileScreen
import com.schoolos.android.feature.progress.ProgressScreen
import com.schoolos.android.feature.quizzes.QuizAttemptScreen
import com.schoolos.android.feature.quizzes.QuizBuilderScreen
import com.schoolos.android.feature.quizzes.QuizDetailScreen
import com.schoolos.android.feature.quizzes.QuizListScreen
import com.schoolos.android.feature.quizzes.StudentQuizPortalMode
import com.schoolos.android.feature.quizzes.QuizResultScreen
import com.schoolos.android.feature.sessions.SessionDetailScreen
import com.schoolos.android.feature.sessions.TodayScreen
import androidx.compose.runtime.collectAsState
import com.schoolos.android.core.network.MaintenanceManager
import com.schoolos.android.feature.assignments.AssignmentCreatorScreen
import com.schoolos.android.feature.auth.MaintenanceScreen
import com.schoolos.android.feature.learning.MaterialCreatorScreen
import com.schoolos.android.core.chat.ChatManager
import com.schoolos.android.core.chat.InquiryType
import com.schoolos.android.feature.notifications.ChatDetailScreen
import com.schoolos.android.feature.notifications.TeacherChatScreen
import kotlinx.coroutines.launch

@Composable
fun NavGraph(
    authManager: AuthManager,
    maintenanceManager: MaintenanceManager,
    chatManager: ChatManager,
    navController: NavHostController = rememberNavController(),
    pendingDeepLink: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
) {
    var startCheck by remember { mutableStateOf(false) }
    var isLoggedIn by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val isMaintenance by maintenanceManager.isMaintenance.collectAsState()

    LaunchedEffect(Unit) {
        isLoggedIn = authManager.checkIsLoggedIn()
        startCheck = true
    }

    // Auto-navigate if deep link / notification click occurred (e.g. from lockscreen / status bar)
    LaunchedEffect(pendingDeepLink, isLoggedIn, startCheck) {
        if (startCheck && isLoggedIn && !pendingDeepLink.isNullOrBlank()) {
            val link = pendingDeepLink
            onDeepLinkConsumed()
            try {
                when {
                    link.startsWith("announcement_detail:") -> {
                        val id = link.removePrefix("announcement_detail:")
                        navController.navigate(Screen.NotificationDetail.createRoute(id)) {
                            launchSingleTop = true
                        }
                    }
                    link.startsWith("material_detail:") -> {
                        val id = link.removePrefix("material_detail:")
                        navController.navigate(Screen.LearningDetail.createRoute(id)) {
                            launchSingleTop = true
                        }
                    }
                    link.startsWith("assignment_detail:") -> {
                        val id = link.removePrefix("assignment_detail:")
                        navController.navigate(Screen.AssignmentDetail.createRoute(id)) {
                            launchSingleTop = true
                        }
                    }
                    link.startsWith("quiz_detail:") -> {
                        val id = link.removePrefix("quiz_detail:")
                        navController.navigate(Screen.QuizDetail.createRoute(id)) {
                            launchSingleTop = true
                        }
                    }
                    link.startsWith("chat_detail:") || link.startsWith("inquiry_detail:") -> {
                        val id = link.removePrefix("chat_detail:").removePrefix("inquiry_detail:")
                        navController.navigate(Screen.ChatDetail.createRoute(id, "Tanya Jawab")) {
                            launchSingleTop = true
                        }
                    }
                    link.startsWith("session_detail:") -> {
                        val id = link.removePrefix("session_detail:")
                        navController.navigate(Screen.SessionDetail.createRoute(id)) {
                            launchSingleTop = true
                        }
                    }
                    link == "notifications" -> {
                        navController.navigate(Screen.Notifications.route) {
                            launchSingleTop = true
                        }
                    }
                    link == "materials" -> {
                        navController.navigate(Screen.Learning.route) {
                            launchSingleTop = true
                        }
                    }
                    link == "assignments" -> {
                        navController.navigate(Screen.Assignments.route) {
                            launchSingleTop = true
                        }
                    }
                    link == "quizzes" -> {
                        navController.navigate(Screen.Quizzes.route) {
                            launchSingleTop = true
                        }
                    }
                    link == "chat" -> {
                        navController.navigate(Screen.Chat.route) {
                            launchSingleTop = true
                        }
                    }
                    else -> {
                        navController.navigate(link) {
                            launchSingleTop = true
                        }
                    }
                }
            } catch (e: Exception) {
                timber.log.Timber.w(e, "Failed to navigate to deep link: %s", link)
            }
        }
    }

    // Auto-redirect if maintenance activates / deactivates while user is using app
    LaunchedEffect(isMaintenance) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (isMaintenance) {
            if (currentRoute != Screen.Maintenance.route) {
                navController.navigate(Screen.Maintenance.route) {
                    launchSingleTop = true
                }
            }
        } else {
            if (currentRoute == Screen.Maintenance.route) {
                val targetRoute = if (authManager.isLoggedIn) {
                    Screen.Home.route
                } else {
                    Screen.Auth.route
                }
                navController.navigate(targetRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val authState by authManager.authState.collectAsState(initial = null)
    LaunchedEffect(authState?.isLoggedIn) {
        if (startCheck && authState != null && !authState!!.isLoggedIn) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route ?: navController.currentDestination?.route
            if (currentRoute != Screen.Auth.route && currentRoute != Screen.Maintenance.route) {
                navController.navigate(Screen.Auth.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    if (!startCheck) return

    val startRoute = when {
        isMaintenance -> Screen.Maintenance.route
        isLoggedIn -> Screen.Home.route
        else -> Screen.Auth.route
    }

    MainContainerScreen(
        authManager = authManager,
        navController = navController,
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = androidx.compose.ui.Modifier.padding(
                bottom = innerPadding.calculateBottomPadding()
            ),
        ) {
            // Maintenance Gatekeeper Screen
            composable(Screen.Maintenance.route) {
                MaintenanceScreen(
                    maintenanceManager = maintenanceManager,
                    onMaintenanceResolved = {
                        val targetRoute = if (authManager.isLoggedIn) {
                            Screen.Home.route
                        } else {
                            Screen.Auth.route
                        }

                        navController.navigate(targetRoute) {
                            // Sapu bersih seluruh backstack sampai ke root navigation graph
                            popUpTo(navController.graph.id) { inclusive = true }
                            // Mencegah double navigation kalau callback ter-trigger 2x
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Auth
            composable(Screen.Auth.route) {
                LoginScreen(onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                })
            }

            // Home
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToSessions = { navController.navigate(Screen.Sessions.route) },
                    onNavigateToSessionDetail = { sessionId -> navController.navigate(Screen.SessionDetail.createRoute(sessionId)) },
                    onNavigateToAssignments = { navController.navigate(Screen.Assignments.route) },
                    onNavigateToAssignmentDetail = { assignmentId -> navController.navigate(Screen.AssignmentDetail.createRoute(assignmentId)) },
                    onNavigateToQuizzes = { navController.navigate(Screen.Quizzes.route) },
                    onNavigateToActiveQuizzesToday = { navController.navigate(Screen.ActiveQuizzesToday.route) },
                    onNavigateToQuizDetail = { quizId -> navController.navigate(Screen.QuizDetail.createRoute(quizId)) },
                    onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                    onNavigateToGrades = { navController.navigate(Screen.Grades.route) },
                    onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                    onNavigateToAchievements = { navController.navigate(Screen.Achievements.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                    onNavigateToLearning = { navController.navigate(Screen.Learning.route) },
                    onNavigateToMaterialDetail = { materialId -> navController.navigate(Screen.LearningDetail.createRoute(materialId)) },
                    onNavigateToAssignmentCreator = { navController.navigate(Screen.AssignmentCreator.route) },
                    onNavigateToQuizBuilder = { navController.navigate(Screen.QuizBuilder.route) },
                    onNavigateToMaterialCreator = { navController.navigate(Screen.MaterialCreator.route) },
                    onNavigateToBroadcastCenter = { navController.navigate(Screen.BroadcastCenter.route) },
                    onNavigateToAssignmentsWithSubject = { subject ->
                        if (subject.isNotBlank()) navController.navigate(Screen.AssignmentsBySubject.createRoute(subject))
                        else navController.navigate(Screen.Assignments.route)
                    },
                    onNavigateToQuizzesWithSubject = { subject ->
                        if (subject.isNotBlank()) navController.navigate(Screen.QuizzesBySubject.createRoute(subject))
                        else navController.navigate(Screen.Quizzes.route)
                    },
                    onNavigateToLearningWithSubject = { subject ->
                        if (subject.isNotBlank()) navController.navigate(Screen.LearningBySubject.createRoute(subject))
                        else navController.navigate(Screen.Learning.route)
                    },
                    onNavigateToRombelStudents = { className ->
                        if (className.equals("SUPERVISION", ignoreCase = true) || className.equals("ALL", ignoreCase = true)) {
                            navController.navigate(Screen.Supervision.route)
                        } else {
                            navController.navigate(Screen.RombelStudents.createRoute(className))
                        }
                    },
                    onNavigateToTeacherStaffSupervision = {
                        navController.navigate(Screen.TeacherStaffSupervision.route)
                    },
                    onNavigateToAiChat = { navController.navigate(Screen.AiChat.route) },
                    onNavigateToDailyQuest = { navController.navigate(Screen.DailyQuest.route) }
                )
            }

            // Learning Materials
            composable(Screen.Learning.route) {
                LearningMaterialListScreen(
                    onBack = { navController.popBackStack() },
                    onMaterialClick = { id -> navController.navigate(Screen.LearningDetail.createRoute(id)) },
                    onCreateMaterial = { navController.navigate(Screen.MaterialCreator.route) },
                )
            }
            composable(
                route = Screen.LearningBySubject.route,
                arguments = listOf(
                    navArgument("subjectId") { type = NavType.StringType },
                    navArgument("className") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("date") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                ),
            ) { backStackEntry ->
                val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
                val className = backStackEntry.arguments?.getString("className")
                LearningMaterialListScreen(
                    subjectId = subjectId,
                    className = className,
                    onBack = { navController.popBackStack() },
                    onMaterialClick = { id -> navController.navigate(Screen.LearningDetail.createRoute(id)) },
                    onCreateMaterial = { navController.navigate(Screen.MaterialCreator.route) },
                )
            }
            composable(
                route = Screen.LearningDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { backStackEntry ->
                val materialId = backStackEntry.arguments?.getString("id") ?: ""
                LearningMaterialDetailScreen(
                    materialId = materialId,
                    onBack = { navController.popBackStack() },
                    onCreateMaterial = { navController.navigate(Screen.MaterialCreator.route) },
                    onAskTeacher = { title, id, subject, teacherName, customQuestion ->
                        val effectiveTeacher = if (teacherName.isNotBlank() && !teacherName.equals("Guru Pengampu", ignoreCase = true)) teacherName else "Guru Mata Pelajaran"
                        val greeting = if (effectiveTeacher != "Guru Mata Pelajaran") "Halo $effectiveTeacher," else "Halo Bapak/Ibu guru,"
                        val defaultQuestion = "$greeting saya ingin bertanya mengenai materi '$title' ini karena ada bagian yang belum saya pahami."
                        val finalQuestion = if (customQuestion.isNotBlank()) customQuestion else defaultQuestion
                        val thread = chatManager.createInquiry(
                            studentId = authState?.userId ?: "std-current",
                            studentName = authState?.name ?: "Siswa",
                            studentClass = authState?.className ?: "Kelas",
                            teacherName = effectiveTeacher,
                            subjectName = subject.ifBlank { "Materi Ajar" },
                            inquiryType = InquiryType.MATERIAL,
                            referenceTitle = title,
                            referenceId = id,
                            initialQuestion = finalQuestion
                        )
                        navController.navigate(Screen.ChatDetail.createRoute(thread.id, effectiveTeacher))
                    }
                )
            }

            // Sessions
            composable(Screen.Sessions.route) {
                TodayScreen(
                    onBack = null,
                    onSessionClick = { id -> navController.navigate(Screen.SessionDetail.createRoute(id)) },
                )
            }
            composable(
                route = Screen.SessionDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) {
                SessionDetailScreen(
                    onBack = { navController.popBackStack() },
                    onOpenAssignments = { subject, className, date ->
                        if (subject.isNotBlank()) navController.navigate(Screen.AssignmentsBySubject.createRoute(subject, className, date))
                        else navController.navigate(Screen.Assignments.route)
                    },
                    onOpenQuizzes = { subject, className, date ->
                        if (subject.isNotBlank()) navController.navigate(Screen.QuizzesBySubject.createRoute(subject, className, date))
                        else navController.navigate(Screen.Quizzes.route)
                    },
                    onOpenMaterials = { subject, className, date ->
                        if (subject.isNotBlank()) navController.navigate(Screen.LearningBySubject.createRoute(subject, className, date))
                        else navController.navigate(Screen.Learning.route)
                    },
                    onOpenAssignmentDetail = { id -> navController.navigate(Screen.AssignmentDetail.createRoute(id)) },
                    onOpenMaterialDetail = { id -> navController.navigate(Screen.LearningDetail.createRoute(id)) },
                )
            }

            // Character & Habits (G7KAIH)
            composable(Screen.Habits.route) {
                HabitsScreen(
                    onBack = null,
                    onNavigateToAssignments = { navController.navigate(Screen.Assignments.route) }
                )
            }

            // Misi Game Tugas dari Guru
            composable(Screen.DailyQuest.route) {
                com.schoolos.android.feature.quizzes.dailyquest.DailyQuestScreen(
                    onBack = { navController.popBackStack() },
                    onOpenAssignment = { id -> navController.navigate(Screen.AssignmentDetail.createRoute(id)) },
                    onOpenAssignments = { navController.navigate(Screen.Assignments.route) },
                )
            }

            // Assignments
            composable(Screen.Assignments.route) {
                AssignmentListScreen(
                    onBack = { navController.popBackStack() },
                    onAssignmentClick = { id -> navController.navigate(Screen.AssignmentDetail.createRoute(id)) },
                    onCreateAssignment = { navController.navigate(Screen.AssignmentCreator.route) },
                    onCreateQuiz = { navController.navigate(Screen.QuizBuilder.route) },
                )
            }
            composable(
                route = Screen.AssignmentsBySubject.route,
                arguments = listOf(
                    navArgument("subjectId") { type = NavType.StringType },
                    navArgument("className") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("date") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                ),
            ) { backStackEntry ->
                val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
                val className = backStackEntry.arguments?.getString("className")
                AssignmentListScreen(
                    subjectId = subjectId,
                    className = className,
                    onBack = { navController.popBackStack() },
                    onAssignmentClick = { id -> navController.navigate(Screen.AssignmentDetail.createRoute(id)) },
                    onCreateAssignment = { navController.navigate(Screen.AssignmentCreator.route) },
                    onCreateQuiz = { navController.navigate(Screen.QuizBuilder.route) },
                )
            }
            composable(
                route = Screen.AssignmentDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) {
                AssignmentDetailScreen(
                    onBack = { navController.popBackStack() },
                    onOpenMaterial = { id -> navController.navigate(Screen.LearningDetail.createRoute(id)) },
                    onAskTeacher = { title, id, subject, teacher, customQuestion ->
                        val effectiveTeacher = if (teacher.isNotBlank() && !teacher.equals("Guru Pengampu", ignoreCase = true)) teacher else "Guru Mata Pelajaran"
                        val greeting = if (effectiveTeacher != "Guru Mata Pelajaran") "Halo $effectiveTeacher," else "Halo Bapak/Ibu guru,"
                        val defaultQuestion = "$greeting saya ingin berkonsultasi mengenai tugas '$title' ini karena ada hal yang ingin saya tanyakan."
                        val finalQuestion = if (customQuestion.isNotBlank()) customQuestion else defaultQuestion
                        val thread = chatManager.createInquiry(
                            studentId = authState?.userId ?: "std-current",
                            studentName = authState?.name ?: "Siswa",
                            studentClass = authState?.className ?: "Kelas",
                            teacherName = effectiveTeacher,
                            subjectName = subject.ifBlank { "Tugas" },
                            inquiryType = InquiryType.ASSIGNMENT,
                            referenceTitle = title,
                            referenceId = id,
                            initialQuestion = finalQuestion,
                        )
                        navController.navigate(Screen.ChatDetail.createRoute(thread.id, effectiveTeacher))
                    }
                )
            }

            // Quizzes
            composable(Screen.Quizzes.route) {
                QuizListScreen(
                    studentMode = StudentQuizPortalMode.STANDARD,
                    onBack = { navController.popBackStack() },
                    onQuizClick = { id -> navController.navigate(Screen.QuizDetail.createRoute(id)) },
                    onCreateQuiz = { navController.navigate(Screen.QuizBuilder.route) },
                    onNavigateToUpcomingQuizzes = { navController.navigate(Screen.UpcomingQuizzes.route) },
                    onNavigateToActiveQuizzesToday = { navController.navigate(Screen.ActiveQuizzesToday.route) },
                )
            }
            composable(Screen.ActiveQuizzesToday.route) {
                QuizListScreen(
                    studentMode = StudentQuizPortalMode.ACTIVE_TODAY,
                    onBack = { navController.popBackStack() },
                    onQuizClick = { id -> navController.navigate(Screen.QuizDetail.createRoute(id)) },
                    onCreateQuiz = { navController.navigate(Screen.QuizBuilder.route) },
                    onNavigateToUpcomingQuizzes = { navController.navigate(Screen.UpcomingQuizzes.route) },
                )
            }
            composable(Screen.UpcomingQuizzes.route) {
                QuizListScreen(
                    studentMode = StudentQuizPortalMode.UPCOMING_ONLY,
                    onBack = { navController.popBackStack() },
                    onQuizClick = { id -> navController.navigate(Screen.QuizDetail.createRoute(id)) },
                    onCreateQuiz = { navController.navigate(Screen.QuizBuilder.route) },
                    onNavigateToActiveQuizzesToday = { navController.navigate(Screen.ActiveQuizzesToday.route) },
                )
            }
            composable(
                route = Screen.QuizzesBySubject.route,
                arguments = listOf(
                    navArgument("subjectId") { type = NavType.StringType },
                    navArgument("className") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("date") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                ),
            ) { backStackEntry ->
                val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
                val className = backStackEntry.arguments?.getString("className")
                QuizListScreen(
                    subjectId = subjectId,
                    className = className,
                    studentMode = StudentQuizPortalMode.STANDARD,
                    onBack = { navController.popBackStack() },
                    onQuizClick = { id -> navController.navigate(Screen.QuizDetail.createRoute(id)) },
                    onCreateQuiz = { navController.navigate(Screen.QuizBuilder.route) },
                    onNavigateToUpcomingQuizzes = { navController.navigate(Screen.UpcomingQuizzes.route) },
                    onNavigateToActiveQuizzesToday = { navController.navigate(Screen.ActiveQuizzesToday.route) },
                )
            }
            composable(
                route = Screen.QuizDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { backStackEntry ->
                val quizId = backStackEntry.arguments?.getString("id") ?: ""
                QuizDetailScreen(
                    onBack = { navController.popBackStack() },
                    onAttemptStarted = { attemptId ->
                        navController.navigate(Screen.QuizAttempt.createRoute(quizId, attemptId))
                    },
                    onCreateQuiz = { navController.navigate(Screen.QuizBuilder.route) },
                    onViewResult = { attemptId, score, totalPoints ->
                        navController.navigate(Screen.QuizResult.createRoute(quizId, attemptId, score, totalPoints))
                    },
                )
            }
            composable(
                route = Screen.QuizAttempt.route,
                arguments = listOf(
                    navArgument("quizId") { type = NavType.StringType },
                    navArgument("attemptId") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val quizId = backStackEntry.arguments?.getString("quizId") ?: ""
                QuizAttemptScreen(
                    onBack = { navController.popBackStack() },
                    onSubmitted = { attemptId, score, totalPoints ->
                        navController.navigate(Screen.QuizResult.createRoute(quizId, attemptId, score, totalPoints)) {
                            popUpTo(Screen.Quizzes.route)
                        }
                    },
                )
            }
            composable(
                route = Screen.QuizResult.route,
                arguments = listOf(
                    navArgument("quizId") { type = NavType.StringType },
                    navArgument("attemptId") { type = NavType.StringType },
                    navArgument("score") {
                        type = NavType.IntType
                        defaultValue = 0
                    },
                    navArgument("totalPoints") {
                        type = NavType.IntType
                        defaultValue = 100
                    },
                ),
            ) {
                QuizResultScreen(onBack = { navController.popBackStack(Screen.Home.route, false) })
            }

            // Teacher & Principal Analytics Hub (Literasi & Bacaan, Early Warning)
            composable(Screen.TeacherAnalytics.route) {
                val isPrincipal = authState?.isPrincipal == true
                TeacherAnalyticsHubScreen(
                    initialTab = 0,
                    isPrincipal = isPrincipal,
                    onBack = null,
                    onNavigateToStudentDetail = { studentId, name, nisn, className ->
                        navController.navigate(
                            Screen.StudentDetail.createRoute(
                                studentId = studentId,
                                studentName = name,
                                nisn = nisn,
                                gender = "",
                                className = className,
                                phone = "",
                                email = "",
                            )
                        )
                    },
                    onNavigateToAtRiskDetail = { studentId, name, nisn, className ->
                        navController.navigate(
                            Screen.AtRiskStudentDetail.createRoute(
                                studentId = studentId,
                                studentName = name,
                                nisn = nisn,
                                className = className,
                            )
                        )
                    }
                )
            }

            // Gradebook
            composable(Screen.Grades.route) {
                GradebookListScreen(
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    },
                    onSubjectClick = { subjectId, subjectName ->
                        navController.navigate(Screen.GradeDetail.createRoute(subjectId, subjectName))
                    },
                )
            }
            composable(
                route = Screen.GradeDetail.route,
                arguments = listOf(
                    navArgument("subjectId") { type = NavType.StringType },
                    navArgument("subjectName") { type = NavType.StringType },
                ),
            ) {
                GradeDetailScreen(onBack = { navController.popBackStack() })
            }

            // Notifications
            composable(Screen.Notifications.route) {
                val isParent = authState?.isParent == true
                NotificationListScreen(
                    onBack = if (isParent) null else { { navController.popBackStack() } },
                    onNotificationClick = { notification ->
                        navController.navigate(
                            Screen.NotificationDetail.createRoute(
                                id = notification.id,
                                title = notification.title,
                                body = notification.body,
                                type = notification.notificationType,
                                createdAt = notification.createdAt,
                                referenceType = notification.referenceType ?: "",
                                referenceId = notification.referenceId ?: ""
                            )
                        )
                    },
                )
            }
            composable(
                route = Screen.NotificationDetail.route,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" },
                    navArgument("body") { type = NavType.StringType; defaultValue = "" },
                    navArgument("type") { type = NavType.StringType; defaultValue = "PENGUMUMAN" },
                    navArgument("createdAt") { type = NavType.StringType; defaultValue = "" },
                    navArgument("referenceType") { type = NavType.StringType; defaultValue = "" },
                    navArgument("referenceId") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: ""
                val body = backStackEntry.arguments?.getString("body") ?: ""
                val type = backStackEntry.arguments?.getString("type") ?: "PENGUMUMAN"
                val createdAt = backStackEntry.arguments?.getString("createdAt") ?: ""
                val referenceType = backStackEntry.arguments?.getString("referenceType") ?: ""
                val referenceId = backStackEntry.arguments?.getString("referenceId") ?: ""

                NotificationDetailScreen(
                    id = id,
                    initialTitle = title,
                    initialBody = body,
                    initialType = type,
                    initialCreatedAt = createdAt,
                    initialReferenceType = referenceType,
                    initialReferenceId = referenceId,
                    onBack = { navController.popBackStack() },
                    onOpenRelated = { refType, refId ->
                        NotificationDeepLink.navigate(refType, refId, navController)
                    }
                )
            }

            // Chat & Q&A Consultation (Teacher, Principal & Student)
            composable(Screen.Chat.route) {
                val isPrincipal = authState?.isPrincipal == true
                val isTeacher = authState?.isTeacher == true
                TeacherChatScreen(
                    chatManager = chatManager,
                    onOpenThread = { threadId, recipientName ->
                        navController.navigate(Screen.ChatDetail.createRoute(threadId, recipientName))
                    },
                    isTeacherMode = isTeacher || isPrincipal
                )
            }

            // Dedicated Guru AI Screen (Akselerasi Mascot & NVIDIA NIM)
            composable(Screen.AiChat.route) {
                val isPkbm = com.schoolos.android.core.auth.isPkbmInstitution(authState?.schoolName)
                val isPrincipal = authState?.isPrincipal == true
                val isTeacher = authState?.isTeacher == true && !isPrincipal
                val aiThread = remember { chatManager.getOrCreateAiThread() }
                ChatDetailScreen(
                    threadId = aiThread.id,
                    initialRecipientName = when {
                        isPrincipal -> "AI Analitik Kepala Sekolah"
                        isTeacher -> if (isPkbm) "AI Copilot Tutor" else "AI Copilot Guru"
                        else -> "Guru AI Akselerasi"
                    },
                    chatManager = chatManager,
                    onBack = { navController.popBackStack() },
                    isTeacherMode = isTeacher
                )
            }
            composable(
                route = Screen.ChatDetail.route,
                arguments = listOf(
                    navArgument("recipientId") { type = NavType.StringType },
                    navArgument("recipientName") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val threadId = backStackEntry.arguments?.getString("recipientId") ?: ""
                val recipientName = backStackEntry.arguments?.getString("recipientName") ?: ""
                ChatDetailScreen(
                    threadId = threadId,
                    initialRecipientName = recipientName,
                    chatManager = chatManager,
                    onBack = { navController.popBackStack() },
                    onOpenReference = { type, refId ->
                        if (!refId.isNullOrBlank()) {
                            when (type) {
                                InquiryType.MATERIAL -> navController.navigate(Screen.LearningDetail.createRoute(refId))
                                InquiryType.ASSIGNMENT -> navController.navigate(Screen.AssignmentDetail.createRoute(refId))
                                else -> {}
                            }
                        }
                    },
                    isTeacherMode = authState?.isTeacher == true || authState?.isPrincipal == true
                )
            }

            // Progress
            composable(Screen.Progress.route) {
                val isParent = authState?.isParent == true
                ProgressScreen(
                    onBack = if (isParent) null else { { navController.popBackStack() } },
                    onNavigateToAssignments = { navController.navigate(Screen.Assignments.route) },
                    onNavigateToMaterials = { navController.navigate(Screen.Learning.route) },
                    onNavigateToQuizzes = { navController.navigate(Screen.Quizzes.route) },
                )
            }

            // Achievements
            composable(Screen.Achievements.route) {
                AchievementScreen(onBack = { navController.popBackStack() })
            }

            // Profile
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToSecurity = {
                        navController.navigate(Screen.ProfileSecurity.route)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Screen.ProfileNotifications.route)
                    },
                    onNavigateToHelp = {
                        navController.navigate(Screen.ProfileHelp.route)
                    },
                    onNavigateToAbout = {
                        navController.navigate(Screen.ProfileAbout.route)
                    },
                    onNavigateToOfficialBiodata = {
                        navController.navigate(Screen.OfficialBiodata.route)
                    },
                    onNavigateToOfficialGtkBiodata = {
                        navController.navigate(Screen.OfficialGtkBiodata.route)
                    },
                    onNavigateToStudentDossier = {
                        navController.navigate(Screen.StudentDossier.route)
                    },
                )
            }
            composable(Screen.ProfileSecurity.route) {
                SecuritySettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ProfileNotifications.route) {
                NotificationSettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ProfileHelp.route) {
                SchoolHelpContactScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ProfileAbout.route) {
                AboutAppScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.OfficialBiodata.route) {
                StudentOfficialProfileScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.OfficialGtkBiodata.route) {
                TeacherOfficialProfileScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.StudentDossier.route) {
                StudentDossierScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            // Management
            composable(Screen.AssignmentCreator.route) {
                AssignmentCreatorScreen(
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() }
                )
            }
            composable(Screen.QuizBuilder.route) {
                QuizBuilderScreen(
                    onBack = { navController.popBackStack() },
                    onFinish = { navController.popBackStack() }
                )
            }
            composable(Screen.MaterialCreator.route) {
                MaterialCreatorScreen(
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() }
                )
            }
            composable(Screen.BroadcastCenter.route) {
                BroadcastCenterScreen(
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() }
                )
            }

            // Executive Supervision Rombel (Principal & Leadership View — Supervisi 13 Rombel PKBM)
            composable(Screen.Supervision.route) {
                RombelStudentsScreen(
                    className = "ALL",
                    onBack = { navController.popBackStack() },
                    onNavigateToStudentDetail = { student ->
                        navController.navigate(
                            Screen.StudentDetail.createRoute(
                                studentId = student.id,
                                studentName = student.fullName,
                                nisn = student.nisn,
                                gender = student.gender,
                                className = student.className,
                                phone = student.noHp,
                                email = student.email,
                            )
                        )
                    }
                )
            }

            // Executive Supervision GTK (Principal — Daftar Guru / Tutor & Tenaga Kependidikan)
            composable(Screen.TeacherStaffSupervision.route) {
                TeacherStaffSupervisionScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToTeacherDetail = { teacherId ->
                        navController.navigate(Screen.TeacherDetail.createRoute(teacherId))
                    }
                )
            }

            // Teacher Performance & Official GTK Detail (Principal Supervision)
            composable(
                route = Screen.TeacherDetail.route,
                arguments = listOf(navArgument("teacherId") { type = NavType.StringType }),
            ) {
                TeacherPerformanceDetailScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToChatThread = { threadId, recipientName ->
                        navController.navigate(Screen.ChatDetail.createRoute(threadId, recipientName))
                    },
                    onNavigateToAiChat = { navController.navigate(Screen.AiChat.route) },
                    onNavigateToMaterialDetail = { materialId ->
                        navController.navigate(Screen.LearningDetail.createRoute(materialId))
                    },
                    onNavigateToAssignmentDetail = { assignmentId ->
                        navController.navigate(Screen.AssignmentDetail.createRoute(assignmentId))
                    },
                    onNavigateToQuizDetail = { quizId ->
                        navController.navigate(Screen.QuizDetail.createRoute(quizId))
                    },
                    onNavigateToSessionDetail = { sessionId ->
                        navController.navigate(Screen.SessionDetail.createRoute(sessionId))
                    },
                    onNavigateToRombelStudents = { className ->
                        navController.navigate(Screen.RombelStudents.createRoute(className))
                    },
                )
            }

            // Early Warning System / At-Risk Monitoring Screen (Halaman Warning)
            composable(Screen.AtRisk.route) {
                val isPrincipal = authState?.isPrincipal == true
                val isTeacher = authState?.isTeacher == true
                if (isTeacher) {
                    TeacherAnalyticsHubScreen(
                        initialTab = 1,
                        onBack = { navController.popBackStack() },
                        onNavigateToStudentDetail = { studentId, name, nisn, className ->
                            navController.navigate(
                                Screen.StudentDetail.createRoute(
                                    studentId = studentId,
                                    studentName = name,
                                    nisn = nisn,
                                    gender = "",
                                    className = className,
                                    phone = "",
                                    email = "",
                                )
                            )
                        },
                        onNavigateToAtRiskDetail = { studentId, name, nisn, className ->
                            navController.navigate(
                                Screen.AtRiskStudentDetail.createRoute(
                                    studentId = studentId,
                                    studentName = name,
                                    nisn = nisn,
                                    className = className,
                                )
                            )
                        }
                    )
                } else {
                    AtRiskMonitoringScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onNavigateToStudentDetail = { studentId, name, nisn, className ->
                            navController.navigate(
                                Screen.AtRiskStudentDetail.createRoute(
                                    studentId = studentId,
                                    studentName = name,
                                    nisn = nisn,
                                    className = className,
                                )
                            )
                        }
                    )
                }
            }

            // Early Warning Student Detail Breakdown (Kenapa Siswa Perlu Perhatian)
            composable(
                route = Screen.AtRiskStudentDetail.route,
                arguments = listOf(
                    navArgument("studentId") { type = NavType.StringType },
                    navArgument("studentName") { type = NavType.StringType; defaultValue = "" },
                    navArgument("nisn") { type = NavType.StringType; defaultValue = "" },
                    navArgument("className") { type = NavType.StringType; defaultValue = "" },
                )
            ) {
                AtRiskStudentDetailScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToFullProfile = { studentId, studentName, nisn, className ->
                        navController.navigate(
                            Screen.StudentDetail.createRoute(
                                studentId = studentId,
                                studentName = studentName,
                                nisn = nisn,
                                gender = "",
                                className = className,
                                phone = "",
                                email = "",
                            )
                        )
                    },
                    onOpenMaterial = { materialId ->
                        navController.navigate(Screen.LearningDetail.createRoute(materialId))
                    },
                    onOpenAssignment = { assignmentId ->
                        navController.navigate(Screen.AssignmentDetail.createRoute(assignmentId))
                    },
                    onOpenQuiz = { quizId ->
                        navController.navigate(Screen.QuizDetail.createRoute(quizId))
                    }
                )
            }

            // Rombel Students List (Homeroom Teacher View)
            composable(
                route = Screen.RombelStudents.route,
                arguments = listOf(navArgument("className") { type = NavType.StringType }),
            ) { backStackEntry ->
                val className = backStackEntry.arguments?.getString("className") ?: ""
                RombelStudentsScreen(
                    className = className,
                    onBack = { navController.popBackStack() },
                    onNavigateToStudentDetail = { student ->
                        navController.navigate(
                            Screen.StudentDetail.createRoute(
                                studentId = student.id,
                                studentName = student.fullName,
                                nisn = student.nisn,
                                gender = student.gender,
                                className = student.className,
                                phone = student.noHp,
                                email = student.email,
                            )
                        )
                    }
                )
            }

            // Student Detail Screen (Full-Screen Dedicated Page)
            composable(
                route = Screen.StudentDetail.route,
                arguments = listOf(
                    navArgument("studentId") { type = NavType.StringType },
                    navArgument("studentName") { type = NavType.StringType; defaultValue = "" },
                    navArgument("nisn") { type = NavType.StringType; defaultValue = "" },
                    navArgument("gender") { type = NavType.StringType; defaultValue = "" },
                    navArgument("className") { type = NavType.StringType; defaultValue = "" },
                    navArgument("phone") { type = NavType.StringType; defaultValue = "" },
                    navArgument("email") { type = NavType.StringType; defaultValue = "" },
                ),
            ) {
                StudentDetailScreen(
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
