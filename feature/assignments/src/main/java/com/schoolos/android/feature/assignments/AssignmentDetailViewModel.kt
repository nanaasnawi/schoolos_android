package com.schoolos.android.feature.assignments

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schoolos.android.core.common.toHumanReadableError
import com.schoolos.android.domain.model.Assignment
import com.schoolos.android.domain.model.AssignmentSubmission
import com.schoolos.android.domain.repository.AssignmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AssignmentDetailUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val userRole: String = "student",
    val childName: String = "",
    val assignment: Assignment? = null,
    val submission: AssignmentSubmission? = null, // Student specific
    val allSubmissions: List<AssignmentSubmission> = emptyList(), // Teacher specific
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val submitError: String? = null,
    val isUploadingFile: Boolean = false,
    val attachedFileUrl: String? = null,
    val attachedFileName: String? = null,
    // Grading state
    val isGrading: Boolean = false,
    val gradeSuccess: Boolean = false,
    val gradeError: String? = null,
)

@HiltViewModel
class AssignmentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AssignmentRepository,
    private val academicRepository: com.schoolos.android.domain.repository.AcademicRepository,
    private val authManager: com.schoolos.android.core.auth.AuthManager,
    private val gamificationRepository: com.schoolos.android.domain.repository.GamificationRepository,
) : ViewModel() {

    private val assignmentId: String = savedStateHandle["id"] ?: ""

    private val _state = MutableStateFlow(AssignmentDetailUiState())
    val state = _state.asStateFlow()
    val xpRewardEvent = MutableStateFlow<com.schoolos.android.core.designsystem.XpRewardData?>(null)

    fun clearXpReward() {
        xpRewardEvent.value = null
    }

    init {
        viewModelScope.launch {
            authManager.authState.collect { auth ->
                val prevRole = _state.value.userRole
                val newRole = auth.role ?: "student"
                _state.value = _state.value.copy(
                    userRole = newRole,
                    childName = auth.childName ?: ""
                )
                if (prevRole != newRole && _state.value.assignment != null) {
                    loadSubmissions()
                }
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getAssignment(assignmentId)
                .onSuccess { assignment ->
                    _state.value = _state.value.copy(isLoading = false, assignment = assignment)
                    loadSubmissions()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = e.toHumanReadableError("Penugasan tidak ditemukan atau telah dihapus.")
                    )
                }
        }
    }

    private suspend fun loadSubmissions() {
        val auth = authManager.authState.first()
        val isTeacher = com.schoolos.android.core.auth.isTeacherRole(auth.role) || com.schoolos.android.core.auth.isPrincipalRole(auth.role)
        val studentId = auth.childId ?: auth.userId ?: ""
        val studentUserId = auth.userId ?: ""
        val studentName = auth.name ?: ""
        val studentNisn = auth.identifier ?: ""

        repository.getSubmissions(assignmentId)
            .onSuccess { submissions ->
                var mergedSubmissions = submissions
                if (isTeacher) {
                    val className = _state.value.assignment?.className ?: ""
                    val classId = _state.value.assignment?.classId ?: ""
                    val classStudents = if (classId.isNotBlank()) {
                        academicRepository.getClassStudents(classId).getOrNull() ?: emptyList()
                    } else if (className.isNotBlank() && !className.equals("Semua Rombel", ignoreCase = true)) {
                        academicRepository.getClassStudents(className).getOrNull() ?: emptyList()
                    } else {
                        emptyList()
                    }
                    
                    if (classStudents.isNotEmpty()) {
                        val submittedStudentIds = submissions.map { it.studentId }.toSet()
                        val unsubmittedList = classStudents.filter { s -> s.id !in submittedStudentIds }.map { s ->
                            AssignmentSubmission(
                                id = "unsub-${s.id}",
                                assignmentId = assignmentId,
                                studentId = s.id,
                                content = null,
                                fileUrl = null,
                                submittedAt = "",
                                status = "unsubmitted",
                                score = null,
                                feedback = null,
                                gradedAt = null,
                                gradedBy = null,
                                studentName = s.fullName,
                                studentNisn = s.nisn,
                                studentUserId = s.id,
                            )
                        }
                        mergedSubmissions = submissions + unsubmittedList
                    }
                }

                val ownSubmission = if (isTeacher) {
                    null
                } else {
                    submissions.firstOrNull { sub ->
                        sub.status != "unsubmitted" && (
                            (!sub.studentUserId.isNullOrBlank() && sub.studentUserId == studentUserId) ||
                            (sub.studentId.isNotBlank() && (sub.studentId == studentId || sub.studentId == studentUserId)) ||
                            (!sub.studentNisn.isNullOrBlank() && studentNisn.isNotBlank() && sub.studentNisn == studentNisn) ||
                            (!sub.studentName.isNullOrBlank() && studentName.isNotBlank() && sub.studentName.equals(studentName, ignoreCase = true))
                        )
                    }
                }
                _state.value = _state.value.copy(
                    allSubmissions = mergedSubmissions,
                    submission = ownSubmission,
                )
            }
    }

    fun uploadAttachment(bytes: ByteArray, fileName: String, mimeType: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isUploadingFile = true, submitError = null)
            repository.uploadAssignmentFile(bytes, fileName, mimeType)
                .onSuccess { url ->
                    _state.value = _state.value.copy(
                        isUploadingFile = false,
                        attachedFileUrl = url,
                        attachedFileName = fileName,
                    )
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isUploadingFile = false,
                        submitError = e.toHumanReadableError("Gagal mengunggah berkas lampiran. Silakan coba kembali."),
                    )
                }
        }
    }

    fun clearAttachment() {
        _state.value = _state.value.copy(attachedFileUrl = null, attachedFileName = null)
    }

    /**
     * Submit assignment with structured answers:
     * - [pgAnswers]: Map of questionId -> chosenChoiceId for multiple-choice questions
     * - [essayAnswers]: Map of questionId -> text answer for essay questions
     * - [content]: optional free-form text (for PR/file-upload type assignments without questions)
     */
    fun submit(
        content: String = "",
        pgAnswers: Map<String, String> = emptyMap(),          // questionId -> chosenChoiceId
        essayAnswers: Map<String, String> = emptyMap(),       // questionId -> text answer
        interactiveAnswers: Map<String, String> = emptyMap(), // questionId -> serialized game JSON
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isSubmitting = true, submitError = null)

            // Build unified answers list: PG uses chosenChoiceId; ESSAY & Interactive Games use textAnswers
            val questions = _state.value.assignment?.questions ?: emptyList()
            val answers = questions.map { q ->
                val qId = q.id ?: return@map null
                when (q.questionType.uppercase()) {
                    "MULTIPLE_CHOICE" -> Pair(qId, pgAnswers[qId])
                    else -> Pair(qId, null) // essay text & game JSON go into textAnswers map
                }
            }.filterNotNull()

            val mergedTextAnswers = buildMap<String, String> {
                putAll(essayAnswers)
                putAll(interactiveAnswers)
            }

            val effectiveFileUrl = if (_state.value.assignment?.allowsFileSubmission == true) {
                _state.value.attachedFileUrl
            } else {
                null
            }

            repository.submitAssignment(
                assignmentId = assignmentId,
                content = content.ifBlank { null },
                fileUrl = effectiveFileUrl,
                answers = answers,
                textAnswers = mergedTextAnswers,
            )
                .onSuccess { submission ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        submitSuccess = true,
                        submission = submission,
                        attachedFileUrl = null,
                        attachedFileName = null,
                    )
                    loadSubmissions()

                    viewModelScope.launch {
                        gamificationRepository.awardXp(
                            actionType = "SUBMIT_ASSIGNMENT",
                            referenceId = submission.id,
                            description = "Mengumpulkan tugas: ${_state.value.assignment?.title ?: "Tugas Sekolah"}",
                        ).onSuccess { res ->
                            if (res.awarded || res.alreadyAwarded) {
                                xpRewardEvent.value = com.schoolos.android.core.designsystem.XpRewardData(
                                    xpEarned = res.xpEarned,
                                    newTotalXp = res.totalXp.toInt(),
                                    level = res.level,
                                    title = if (res.alreadyAwarded) "Tugas Telah Dikumpulkan" else "Tugas Berhasil Dikumpulkan!",
                                    description = if (res.alreadyAwarded) "Anda telah mengumpulkan tugas ini sebelumnya." else "Kerja hebat! Pengumpulan tugas mandiri memberi Anda +${res.xpEarned} XP.",
                                    actionType = "SUBMIT_ASSIGNMENT",
                                )
                            }
                        }
                    }
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isSubmitting = false,
                        submitError = e.toHumanReadableError("Gagal mengumpulkan penugasan. Periksa koneksi internet Anda.")
                    )
                }
        }
    }

    fun gradeSubmission(
        submissionId: String,
        score: Int,
        feedback: String?,
        answerPoints: Map<String, Int> = emptyMap(),
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isGrading = true, gradeError = null, gradeSuccess = false)
            repository.gradeSubmission(assignmentId, submissionId, score, feedback, answerPoints)
                .onSuccess { gradedSubmission ->
                    // Update the submission in the list
                    val updatedList = _state.value.allSubmissions.map { sub ->
                        if (sub.id == submissionId) gradedSubmission else sub
                    }
                    _state.value = _state.value.copy(
                        isGrading = false,
                        gradeSuccess = true,
                        allSubmissions = updatedList,
                    )
                    loadSubmissions()
                }
                .onFailure { e ->
                    _state.value = _state.value.copy(
                        isGrading = false,
                        gradeError = e.toHumanReadableError("Gagal menyimpan nilai tugas. Silakan coba lagi.")
                    )
                }
        }
    }

    fun dismissSubmitSuccess() {
        _state.value = _state.value.copy(submitSuccess = false)
    }

    fun dismissSubmitError() {
        _state.value = _state.value.copy(submitError = null)
    }

    fun dismissGradeSuccess() {
        _state.value = _state.value.copy(gradeSuccess = false)
    }

    fun dismissGradeError() {
        _state.value = _state.value.copy(gradeError = null)
    }
}
