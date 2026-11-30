package com.schoolos.android.domain.repository

import com.schoolos.android.domain.model.ProctorEventResult
import com.schoolos.android.domain.model.Quiz
import com.schoolos.android.domain.model.QuizAttempt
import com.schoolos.android.domain.model.QuizProctorMonitor
import com.schoolos.android.domain.model.QuizProctorScheduleDashboard
import com.schoolos.android.domain.model.QuizQuestion

interface QuizRepository {
    suspend fun getQuizzes(classId: String): Result<List<Quiz>>
    suspend fun getProctorSchedule(): Result<QuizProctorScheduleDashboard>
    suspend fun getQuiz(id: String): Result<Quiz>
    suspend fun updateQuiz(
        id: String,
        durationMinutes: Int? = null,
        startAt: String? = null,
        endAt: String? = null,
        examMode: String? = null,
        examToken: String? = null,
        status: String? = null,
    ): Result<Quiz>
    suspend fun getProctorMonitor(id: String): Result<QuizProctorMonitor>
    suspend fun rotateProctorToken(
        id: String,
        customToken: String? = null,
        expiresInMinutes: Int? = null,
    ): Result<Quiz>
    suspend fun extendProctorTime(id: String, extraMinutes: Int): Result<Quiz>
    suspend fun forceSubmitAttempt(quizId: String, attemptId: String): Result<Unit>
    suspend fun reopenAttempt(quizId: String, attemptId: String): Result<Unit>
    suspend fun createQuiz(
        title: String,
        description: String?,
        classId: String,
        timeLimitMinutes: Int?,
        passingScore: Int,
        maxScore: Int,
        releaseAt: String? = null,
        status: String? = "published",
    ): Result<Quiz>
    suspend fun getQuestions(quizId: String): Result<List<QuizQuestion>>
    suspend fun addQuestion(
        quizId: String,
        questionText: String,
        questionType: String,
        points: Int,
        imageUrl: String?,
        choices: List<ChoiceInput>
    ): Result<QuizQuestion>
    suspend fun publishQuiz(id: String): Result<Quiz>
    suspend fun deleteQuiz(id: String): Result<Unit>
    suspend fun startAttempt(quizId: String): Result<QuizAttempt>
    suspend fun submitAttempt(quizId: String, attemptId: String, answers: List<AnswerInput>): Result<QuizAttempt>
    suspend fun getQuizAttempts(quizId: String): Result<List<QuizAttempt>>
    suspend fun getQuizAttempt(quizId: String, attemptId: String): Result<QuizAttempt>
    suspend fun gradeAttempt(quizId: String, attemptId: String, score: Int, feedback: String?): Result<QuizAttempt>
    suspend fun verifyToken(quizId: String, token: String): Result<Boolean>
    suspend fun recordProctorEvent(
        quizId: String,
        attemptId: String,
        eventType: String,
        detail: String? = null,
    ): Result<ProctorEventResult>
}

data class ChoiceInput(
    val choiceText: String,
    val orderIndex: Int = 1,
    val isCorrect: Boolean = false,
)

data class AnswerInput(
    val questionId: String,
    val chosenChoiceId: String?,
    val textAnswer: String?,
)
