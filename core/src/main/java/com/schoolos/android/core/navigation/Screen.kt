package com.schoolos.android.core.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object Home : Screen("home")
    data object Learning : Screen("learning")
    data object LearningBySubject : Screen("learning/subject/{subjectId}?className={className}&date={date}") {
        fun createRoute(subjectId: String, className: String? = null, date: String? = null): String {
            val encodedSubject = Uri.encode(subjectId)
            val params = mutableListOf<String>()
            if (!className.isNullOrBlank()) params.add("className=${Uri.encode(className)}")
            if (!date.isNullOrBlank()) params.add("date=${Uri.encode(date)}")
            return if (params.isNotEmpty()) {
                "learning/subject/$encodedSubject?${params.joinToString("&")}"
            } else {
                "learning/subject/$encodedSubject"
            }
        }
    }
    data object LearningDetail : Screen("learning/{id}") {
        fun createRoute(id: String) = "learning/$id"
    }
    data object Assignments : Screen("assignments")
    data object AssignmentsBySubject : Screen("assignments/subject/{subjectId}?className={className}&date={date}") {
        fun createRoute(subjectId: String, className: String? = null, date: String? = null): String {
            val encodedSubject = Uri.encode(subjectId)
            val params = mutableListOf<String>()
            if (!className.isNullOrBlank()) params.add("className=${Uri.encode(className)}")
            if (!date.isNullOrBlank()) params.add("date=${Uri.encode(date)}")
            return if (params.isNotEmpty()) {
                "assignments/subject/$encodedSubject?${params.joinToString("&")}"
            } else {
                "assignments/subject/$encodedSubject"
            }
        }
    }
    data object AssignmentDetail : Screen("assignments/{id}") {
        fun createRoute(id: String) = "assignments/$id"
    }
    data object Quizzes : Screen("quizzes")
    data object ActiveQuizzesToday : Screen("quizzes/active-today")
    data object UpcomingQuizzes : Screen("quizzes/upcoming")
    data object QuizzesBySubject : Screen("quizzes/subject/{subjectId}?className={className}&date={date}") {
        fun createRoute(subjectId: String, className: String? = null, date: String? = null): String {
            val encodedSubject = Uri.encode(subjectId)
            val params = mutableListOf<String>()
            if (!className.isNullOrBlank()) params.add("className=${Uri.encode(className)}")
            if (!date.isNullOrBlank()) params.add("date=${Uri.encode(date)}")
            return if (params.isNotEmpty()) {
                "quizzes/subject/$encodedSubject?${params.joinToString("&")}"
            } else {
                "quizzes/subject/$encodedSubject"
            }
        }
    }
    data object QuizDetail : Screen("quizzes/{id}") {
        fun createRoute(id: String) = "quizzes/$id"
    }
    data object QuizAttempt : Screen("quizzes/{quizId}/attempt/{attemptId}") {
        fun createRoute(quizId: String, attemptId: String) = "quizzes/$quizId/attempt/$attemptId"
    }
    data object QuizResult : Screen("quizzes/{quizId}/result/{attemptId}?score={score}&totalPoints={totalPoints}") {
        fun createRoute(quizId: String, attemptId: String, score: Int = 0, totalPoints: Int = 100) =
            "quizzes/$quizId/result/$attemptId?score=$score&totalPoints=$totalPoints"
    }
    data object Sessions : Screen("sessions")
    data object SessionDetail : Screen("sessions/{id}") {
        fun createRoute(id: String) = "sessions/$id"
    }
    data object Grades : Screen("grades")
    data object GradeDetail : Screen("grades/{subjectId}/{subjectName}") {
        fun createRoute(subjectId: String, subjectName: String) = "grades/$subjectId/${Uri.encode(subjectName)}"
    }
    data object Progress : Screen("progress")
    data object Achievements : Screen("achievements")
    data object Habits : Screen("habits")
    data object DailyQuest : Screen("daily-quest")
    data object Notifications : Screen("notifications")
    data object NotificationDetail : Screen("notifications/{id}?title={title}&body={body}&type={type}&createdAt={createdAt}&referenceType={referenceType}&referenceId={referenceId}") {
        fun createRoute(
            id: String,
            title: String = "",
            body: String = "",
            type: String = "",
            createdAt: String = "",
            referenceType: String = "",
            referenceId: String = "",
        ): String {
            val safeTitle = Uri.encode(title)
            val safeBody = Uri.encode(body)
            val safeType = Uri.encode(type)
            val safeCreatedAt = Uri.encode(createdAt)
            val safeRefType = Uri.encode(referenceType)
            val safeRefId = Uri.encode(referenceId)
            return "notifications/${Uri.encode(id)}?title=$safeTitle&body=$safeBody&type=$safeType&createdAt=$safeCreatedAt&referenceType=$safeRefType&referenceId=$safeRefId"
        }
    }
    data object Chat : Screen("chat")
    data object AiChat : Screen("ai-chat")
    data object ChatDetail : Screen("chat/{recipientId}/{recipientName}") {
        fun createRoute(recipientId: String, recipientName: String) =
            "chat/${Uri.encode(recipientId)}/${Uri.encode(recipientName)}"
    }
    data object Profile : Screen("profile")
    data object Supervision : Screen("supervision")
    data object TeacherStaffSupervision : Screen("supervision/gtk")
    data object TeacherDetail : Screen("supervision/teacher/{teacherId}") {
        fun createRoute(teacherId: String) = "supervision/teacher/${Uri.encode(teacherId)}"
    }
    data object AtRisk : Screen("at-risk")
    data object AtRiskStudentDetail : Screen("at-risk/student/{studentId}?studentName={studentName}&nisn={nisn}&className={className}") {
        fun createRoute(
            studentId: String,
            studentName: String,
            nisn: String = "",
            className: String = "",
        ): String {
            val safeName = Uri.encode(studentName)
            val safeNisn = Uri.encode(nisn)
            val safeClass = Uri.encode(className)
            return "at-risk/student/${Uri.encode(studentId)}?studentName=$safeName&nisn=$safeNisn&className=$safeClass"
        }
    }
    data object TeacherAnalytics : Screen("teacher-analytics")
    data object RombelStudents : Screen("rombel/{className}/students") {
        fun createRoute(className: String) = "rombel/${Uri.encode(className)}/students"
    }
    data object StudentDetail : Screen("rombel/student/{studentId}?studentName={studentName}&nisn={nisn}&gender={gender}&className={className}&phone={phone}&email={email}") {
        fun createRoute(
            studentId: String,
            studentName: String,
            nisn: String = "",
            gender: String? = null,
            className: String = "",
            phone: String? = null,
            email: String? = null,
        ): String {
            val safeName = Uri.encode(studentName)
            val safeNisn = Uri.encode(nisn)
            val safeGender = Uri.encode(gender ?: "")
            val safeClass = Uri.encode(className)
            val safePhone = Uri.encode(phone ?: "")
            val safeEmail = Uri.encode(email ?: "")
            return "rombel/student/${Uri.encode(studentId)}?studentName=$safeName&nisn=$safeNisn&gender=$safeGender&className=$safeClass&phone=$safePhone&email=$safeEmail"
        }
    }
    
    // Management Routes (Teacher)
    data object AssignmentCreator : Screen("management/assignments/new")
    data object QuizBuilder : Screen("management/quizzes/new")
    data object MaterialCreator : Screen("management/materials/new")
    data object BroadcastCenter : Screen("management/broadcast")

    // Profile sub-routes
    data object ProfileSecurity : Screen("profile/security")
    data object ProfileNotifications : Screen("profile/notifications")
    data object ProfileHelp : Screen("profile/help")
    data object ProfileAbout : Screen("profile/about")
    data object OfficialBiodata : Screen("profile/official-biodata")
    data object OfficialGtkBiodata : Screen("profile/official-gtk-biodata")
    data object StudentDossier : Screen("profile/student-dossier")

    // System Maintenance Route
    data object Maintenance : Screen("maintenance")
}

