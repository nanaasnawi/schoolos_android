package com.schoolos.android.feature.assignments

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolos.android.core.designsystem.CosmicBlack
import com.schoolos.android.core.designsystem.CosmicNavy
import com.schoolos.android.core.designsystem.CosmicSurface2
import com.schoolos.android.core.designsystem.GlassBorder
import com.schoolos.android.core.designsystem.GlassBorder2
import com.schoolos.android.core.designsystem.GlassOverlay
import com.schoolos.android.core.designsystem.NeonBlue
import com.schoolos.android.core.designsystem.NeonError
import com.schoolos.android.core.designsystem.NeonInfo
import com.schoolos.android.core.designsystem.NeonSuccess
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.core.designsystem.StudentNeon
import com.schoolos.android.core.designsystem.TeacherNeon
import com.schoolos.android.core.designsystem.TextPrimary
import com.schoolos.android.core.designsystem.TextSecondary
import com.schoolos.android.core.common.formatPublishTimestamp
import com.schoolos.android.core.designsystem.TextTertiary
import com.schoolos.android.core.designsystem.LocalIsDarkTheme
import com.schoolos.android.core.designsystem.QuestionPromptWithDiagram
import com.schoolos.android.core.designsystem.resolveServerMediaUrl
import com.schoolos.android.domain.model.Assignment
import com.schoolos.android.domain.model.AssignmentQuestion
import com.schoolos.android.domain.model.AssignmentSubmission
import com.schoolos.android.domain.model.LearningMaterial
import com.schoolos.android.domain.model.MaterialType
import com.schoolos.android.domain.model.SubmissionAnswer

@Composable
fun StudentAssignmentDetailContent(
    assignment: Assignment,
    submission: AssignmentSubmission?,
    isParent: Boolean,
    isSubmitting: Boolean,
    content: String,
    onContentChange: (String) -> Unit,
    onOpenMaterial: (String) -> Unit,
    onSubmitClick: () -> Unit,
    childName: String = "",
    onAskTeacher: ((customQuestion: String) -> Unit)? = null,
    // PG answers: questionId -> chosenChoiceId
    pgAnswers: Map<String, String> = emptyMap(),
    // Essay answers: questionId -> text
    essayAnswers: Map<String, String> = emptyMap(),
    // Interactive game answers: questionId -> serialized JSON string
    interactiveAnswers: Map<String, String> = emptyMap(),
    onPgAnswerSelected: (questionId: String, choiceId: String) -> Unit = { _, _ -> },
    onEssayAnswerChanged: (questionId: String, text: String) -> Unit = { _, _ -> },
    onInteractiveAnswerChanged: (questionId: String, json: String) -> Unit = { _, _ -> },
    attachedFileUrl: String? = null,
    attachedFileName: String? = null,
    isUploadingFile: Boolean = false,
    onPickAttachment: (() -> Unit)? = null,
    onClearAttachment: (() -> Unit)? = null,
) {
    val dueInfo = dueDateInfo(assignment.dueAt)
    val isSubmitted = submission != null && submission.status.lowercase() !in listOf("draft")
    val isGraded = submission?.status?.lowercase() == "graded"
    val isLate = submission?.status?.lowercase() == "late"
    val isDark = LocalIsDarkTheme.current
    var showAskTeacherDialog by remember { mutableStateOf(false) }
    var tutorQuestionDraft by remember { mutableStateOf("") }
    val resolvedTeacherName = remember(assignment.teacherName) {
        if (!assignment.teacherName.isNullOrBlank() && !assignment.teacherName.equals("Guru Pengampu", ignoreCase = true)) {
            assignment.teacherName!!
        } else {
            "Guru Pengampu"
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ── 1. STATUS OVERVIEW CARD ──────────────────────────────────────────
        AssignmentStatusCard(
            assignment = assignment,
            isSubmitted = isSubmitted,
            isGraded = isGraded,
            dueInfo = dueInfo,
            isParent = isParent,
            childName = childName,
        )

        // ── 2. TIMELINE STRIP (Due Date + Submission Time) ───────────────────
        TimelineCard(
            createdAt = assignment.createdAt,
            dueAt = assignment.dueAt,
            submission = submission,
            dueInfo = dueInfo,
        )

        // ── 3. DESCRIPTION / INSTRUKSI ───────────────────────────────────────
        val effectiveInstructions = when {
            assignment.instructions?.isNotBlank() == true -> assignment.instructions
            assignment.description?.isNotBlank() == true -> assignment.description
            else -> null
        }
        if (effectiveInstructions != null) {
            InstructionsCard(instructions = effectiveInstructions)
        }

        // ── 4. MATERIALS ─────────────────────────────────────────────────────
        if (assignment.materials.isNotEmpty()) {
            MaterialsSection(
                materials = assignment.materials,
                onOpenMaterial = onOpenMaterial
            )
        }

        // ── 4B. TANYA GURU KONSULTASI LANGSUNG (In-App Q&A) ─────────────────
        if (!isParent && onAskTeacher != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TeacherNeon.copy(alpha = 0.08f))
                    .border(1.dp, TeacherNeon.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                    .clickable {
                        tutorQuestionDraft = "Halo $resolvedTeacherName, saya ingin berkonsultasi mengenai tugas '${assignment.title}' ini karena ada bagian yang belum saya pahami:"
                        showAskTeacherDialog = true
                    }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(TeacherNeon.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Forum,
                                contentDescription = null,
                                tint = TeacherNeon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ada Pertanyaan Seputar Tugas Ini?",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Tanya $resolvedTeacherName langsung tanpa keluar app",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TeacherNeon)
                            .clickable {
                                tutorQuestionDraft = "Halo $resolvedTeacherName, saya ingin berkonsultasi mengenai tugas '${assignment.title}' ini karena ada bagian yang belum saya pahami:"
                                showAskTeacherDialog = true
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Tanya Tutor Pamong",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        // ── CUSTOM TANYA TUTOR PAMONG CONFIRMATION & EDIT FORM DIALOG ──
        if (showAskTeacherDialog) {
            val askDialogCardBg = if (isDark) Color(0xFF161618) else Color.White
            val askDialogCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
            val askDialogTextPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
            val askDialogTextSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
            val askDialogTextTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
            val askDialogInnerBg = if (isDark) Color(0xFF1E1E22) else Color(0xFFF8FAFC)
            val askDialogInnerBorder = if (isDark) Color(0xFF2F2F36) else Color(0xFFCBD5E1)
            val askDialogAccent = if (isDark) Color(0xFF10B981) else Color(0xFF059669)

            Dialog(
                onDismissRequest = { showAskTeacherDialog = false }
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = askDialogCardBg,
                    border = BorderStroke(1.dp, askDialogCardBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(askDialogAccent.copy(alpha = 0.15f))
                                    .border(1.dp, askDialogAccent.copy(alpha = 0.35f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Forum,
                                        contentDescription = null,
                                        tint = askDialogAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Tanya Tutor Pamong",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = askDialogTextPrimary
                                    )
                                    Text(
                                        text = "Konsultasi tugas dengan $resolvedTeacherName",
                                        fontSize = 11.5.sp,
                                        color = askDialogTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showAskTeacherDialog = false },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = askDialogTextTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Context Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = askDialogInnerBg,
                            border = BorderStroke(1.dp, askDialogInnerBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = askDialogAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${assignment.subjectName ?: "Tugas"} • ${assignment.title}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = askDialogTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Question Form Field
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Draft / Edit Pertanyaan Anda",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = askDialogTextSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 100.dp, max = 170.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(askDialogInnerBg)
                                    .border(1.dp, askDialogInnerBorder, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                BasicTextField(
                                    value = tutorQuestionDraft,
                                    onValueChange = { tutorQuestionDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        color = askDialogTextPrimary,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                    ),
                                    decorationBox = { innerTextField ->
                                        if (tutorQuestionDraft.isEmpty()) {
                                            Text(
                                                text = "Tulis pertanyaan atau kesulitan pengerjaan tugas di sini...",
                                                color = askDialogTextTertiary,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp
                                            )
                                        }
                                        innerTextField()
                                    }
                                )
                            }
                        }

                        // Actions Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { showAskTeacherDialog = false },
                                shape = RoundedCornerShape(12.dp),
                                color = askDialogInnerBg,
                                border = BorderStroke(1.dp, askDialogInnerBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Batal",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = askDialogTextSecondary
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    val finalQuestion = tutorQuestionDraft.trim().ifBlank {
                                        "Halo $resolvedTeacherName, saya ingin berkonsultasi mengenai tugas '${assignment.title}' ini karena ada bagian yang belum saya pahami."
                                    }
                                    showAskTeacherDialog = false
                                    onAskTeacher?.invoke(finalQuestion)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = askDialogAccent,
                                shadowElevation = 0.dp,
                                modifier = Modifier.weight(1.3f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Kirim Pertanyaan",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── 5. QUESTIONS SECTION (PG / Essay) ────────────────────────────────
        val isUnpublishedLocked = !isSubmitted && assignment.isBlockedUnpublishedForStudent
        val questions = assignment.questions
        if (isUnpublishedLocked) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NeonWarning.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, NeonWarning.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = NeonWarning,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Tugas Belum Diterbitkan",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonWarning
                        )
                        val releaseFormatted = formatPublishTimestamp(assignment.releaseAt)
                        Text(
                            text = if (!releaseFormatted.isNullOrBlank()) {
                                "Tugas ini masih berstatus terjadwal dan baru dapat dikerjakan mulai $releaseFormatted."
                            } else {
                                "Tugas ini masih berstatus draft atau belum diterbitkan oleh guru."
                            },
                            fontSize = 12.sp,
                            color = if (isDark) TextSecondary else Color(0xFF475569),
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        } else if (questions.isNotEmpty()) {
            if (isSubmitted && submission != null) {
                // REVIEW MODE: View all questions with submitted choices, essay text & scores
                SubmittedQuestionsReviewSection(
                    questions = questions,
                    submission = submission,
                    isParent = isParent,
                )
            } else {
                // ACTIVE WORKING MODE: Questions with interactive answer inputs
                QuestionsSection(
                    questions = questions,
                    pgAnswers = pgAnswers,
                    essayAnswers = essayAnswers,
                    interactiveAnswers = interactiveAnswers,
                    onPgAnswerSelected = onPgAnswerSelected,
                    onEssayAnswerChanged = onEssayAnswerChanged,
                    onInteractiveAnswerChanged = onInteractiveAnswerChanged,
                    isParent = isParent,
                )
            }
        }

        // ── 6. SUBMISSION PANEL ──────────────────────────────────────────────
        if (isSubmitted && submission != null) {
            // Already submitted: Show detailed status card (score, date, feedback).
            // NO SUBMIT BUTTON, NO RE-SUBMISSION INPUT FORM!
            SubmissionStatusCard(
                submission = submission,
                maxScore = assignment.maxScore,
                childName = childName,
            )
        } else if (!isUnpublishedLocked) {
            val totalQuestions = questions.size
            val answeredCount = questions.count { q ->
                val qId = q.id ?: return@count false
                when {
                    q.questionType.uppercase() == "MULTIPLE_CHOICE" -> pgAnswers.containsKey(qId)
                    isInteractiveGameQuestionType(q.questionType) ->
                        isInteractiveAnswerComplete(q.questionType, interactiveAnswers[qId], q.interactionConfigJson)
                    q.questionType.uppercase() == "ESSAY" -> essayAnswers[qId]?.isNotBlank() == true
                    else -> false
                }
            }
            val allAnswered = questions.isEmpty() || answeredCount == totalQuestions

            val allowsFileSubmission = assignment.allowsFileSubmission

            val canSubmitNow = !assignment.isBlockedUnpublishedForStudent &&
                assignment.isActive &&
                assignment.status.lowercase() !in listOf("closed", "archived", "draft", "scheduled", "cancelled")

            if (questions.isNotEmpty()) {
                QuestionsSubmissionCard(
                    isParent = isParent,
                    isSubmitting = isSubmitting,
                    isActive = canSubmitNow,
                    totalQuestions = totalQuestions,
                    answeredCount = answeredCount,
                    allAnswered = allAnswered,
                    content = content,
                    onContentChange = onContentChange,
                    onSubmitClick = onSubmitClick,
                    allowsFileSubmission = allowsFileSubmission,
                    attachedFileUrl = if (allowsFileSubmission) attachedFileUrl else null,
                    attachedFileName = if (allowsFileSubmission) attachedFileName else null,
                    isUploadingFile = if (allowsFileSubmission) isUploadingFile else false,
                    onPickAttachment = if (allowsFileSubmission) onPickAttachment else null,
                    onClearAttachment = if (allowsFileSubmission) onClearAttachment else null,
                )
            } else {
                SubmissionEditor(
                    isParent = isParent,
                    isSubmitting = isSubmitting,
                    isActive = canSubmitNow,
                    content = content,
                    onContentChange = onContentChange,
                    onSubmitClick = onSubmitClick,
                    hasQuestions = false,
                    allAnswered = content.isNotBlank() || (allowsFileSubmission && !attachedFileUrl.isNullOrBlank()),
                    allowsFileSubmission = allowsFileSubmission,
                    attachedFileUrl = if (allowsFileSubmission) attachedFileUrl else null,
                    attachedFileName = if (allowsFileSubmission) attachedFileName else null,
                    isUploadingFile = if (allowsFileSubmission) isUploadingFile else false,
                    onPickAttachment = if (allowsFileSubmission) onPickAttachment else null,
                    onClearAttachment = if (allowsFileSubmission) onClearAttachment else null,
                )
            }
        }
    }
}

// ── STATUS OVERVIEW CARD ─────────────────────────────────────────────────────
@Composable
private fun AssignmentStatusCard(
    assignment: Assignment,
    isSubmitted: Boolean,
    isGraded: Boolean,
    dueInfo: DueInfo?,
    isParent: Boolean,
    childName: String,
) {
    val isClosed = !assignment.isActive || assignment.status.lowercase() in listOf("closed", "archived", "cancelled")
    val isScheduledDraft = assignment.isScheduled || assignment.status.lowercase() in listOf("draft", "scheduled")
    val (accentColor, statusLabel) = when {
        isGraded -> Pair(NeonSuccess, "Dinilai")
        isSubmitted -> Pair(NeonBlue, "Dikumpulkan")
        isScheduledDraft -> Pair(NeonWarning, "Terjadwal")
        isClosed -> Pair(TextTertiary, "Ditutup")
        dueInfo?.label?.contains("Terlambat") == true -> Pair(NeonError, "Terlambat")
        dueInfo?.label?.contains("Hari ini") == true -> Pair(NeonWarning, "Hari Terakhir")
        else -> Pair(StudentNeon, "Aktif")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CosmicNavy)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(accentColor.copy(alpha = 0.45f), GlassBorder)
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Top row: header label + status chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (isParent && childName.isNotBlank()) "Tugas Anak · $childName" else "STATUS TUGAS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = TextTertiary,
                        letterSpacing = 0.8.sp
                    )
                }
                // Submitted status chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .border(1.dp, accentColor.copy(alpha = 0.40f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }

            // Assignment title
            Text(
                text = assignment.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                lineHeight = 24.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            // Meta row: subject + class
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonBlue.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = NeonBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = listOfNotNull(
                        assignment.subjectName,
                        assignment.className?.let { "Kelas $it" }
                    ).joinToString(" • "),
                    fontSize = 12.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // Teacher row
            val displayTeacher = if (!assignment.teacherName.isNullOrBlank() && !assignment.teacherName.equals("Guru Pengampu", ignoreCase = true)) assignment.teacherName!! else "Guru Mata Pelajaran"
            HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(TeacherNeon.copy(alpha = 0.15f))
                        .border(0.5.dp, TeacherNeon.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayTeacher.take(1).uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TeacherNeon
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Guru Pengampu",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextTertiary
                    )
                    Text(
                        text = displayTeacher,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Max score chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudentNeon.copy(alpha = 0.10f))
                        .border(0.5.dp, StudentNeon.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Skor Max: ${assignment.maxScore}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = StudentNeon
                    )
                }
            }

            if (assignment.createdAt.isNotBlank()) {
                HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Diterbitkan: ${formatPublishTimestamp(assignment.createdAt)}",
                        fontSize = 11.sp,
                        color = TextTertiary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ── TIMELINE CARD (Due + Submission time) ────────────────────────────────────
@Composable
private fun TimelineCard(
    createdAt: String?,
    dueAt: String?,
    submission: AssignmentSubmission?,
    dueInfo: DueInfo?,
) {
    if (createdAt.isNullOrBlank() && dueAt.isNullOrBlank() && submission == null) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = NeonBlue,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    "LINIMASA TUGAS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = TextTertiary,
                    letterSpacing = 0.8.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            // Published date row
            if (!createdAt.isNullOrBlank()) {
                TimelineItem(
                    icon = Icons.Default.Schedule,
                    accentColor = TeacherNeon,
                    title = "Diterbitkan Guru",
                    subtitle = formatPublishTimestamp(createdAt),
                    isLast = dueAt.isNullOrBlank() && submission == null
                )
            }

            // Due date row
            if (!dueAt.isNullOrBlank() && dueInfo != null) {
                TimelineItem(
                    icon = Icons.Default.Schedule,
                    accentColor = dueInfo.color,
                    title = dueInfo.label,
                    subtitle = "Tenggat: ${formatPublishTimestamp(dueAt)}",
                    isLast = submission == null
                )
            }

            // Submission row
            if (submission != null) {
                val subColor = when (submission.status) {
                    "graded" -> NeonSuccess
                    "late" -> NeonError
                    else -> NeonBlue
                }
                val subTitle = when (submission.status) {
                    "submitted" -> "Terkirim"
                    "graded" -> "Sudah Dinilai"
                    "late" -> "Terlambat"
                    else -> "Diproses"
                }
                TimelineItem(
                    icon = if (submission.status == "graded") Icons.Default.CheckCircle else Icons.Default.Schedule,
                    accentColor = subColor,
                    title = subTitle,
                    subtitle = "Dikirim: ${formatDateShort(submission.submittedAt)}",
                    isLast = true
                )
            }
        }
    }
}

@Composable
private fun TimelineItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    isLast: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Timeline track
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.40f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(16.dp))
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(20.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(accentColor.copy(alpha = 0.4f), GlassBorder)
                            )
                        )
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.padding(top = 5.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Black, color = accentColor)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
    }
}

// ── INSTRUCTIONS CARD ────────────────────────────────────────────────────────
@Composable
private fun InstructionsCard(instructions: String) {
    var expanded by remember { mutableStateOf(true) }
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = tween(200),
        label = "chevronAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
    ) {
        Column {
            // Header (clickable to expand/collapse)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(StudentNeon.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = StudentNeon,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "Instruksi Tugas",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            "Baca dengan cermat",
                            fontSize = 10.sp,
                            color = TextTertiary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(chevronAngle)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)
                    Text(
                        text = instructions,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

// ── MATERIALS SECTION ────────────────────────────────────────────────────────
@Composable
private fun MaterialsSection(
    materials: List<LearningMaterial>,
    onOpenMaterial: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(NeonBlue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = NeonBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "Bahan Belajar",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Text(
                    "${materials.size} materi tersedia",
                    fontSize = 10.sp,
                    color = TextTertiary
                )
            }
        }

        materials.forEachIndexed { idx, material ->
            MaterialRow(
                material = material,
                index = idx + 1,
                onOpenMaterial = onOpenMaterial
            )
        }
    }
}

@Composable
private fun MaterialRow(
    material: LearningMaterial,
    index: Int,
    onOpenMaterial: (String) -> Unit,
) {
    val (matColor, matIcon) = when (material.materialType) {
        MaterialType.VIDEO -> Pair(NeonError, Icons.Default.PlayCircle)
        MaterialType.IMAGE -> Pair(NeonWarning, Icons.Default.Image)
        MaterialType.DOCUMENT -> Pair(NeonBlue, Icons.Default.Description)
        else -> Pair(StudentNeon, Icons.Default.Folder)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .clickable { onOpenMaterial(material.id) }
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(matColor.copy(alpha = 0.12f))
                    .border(1.dp, matColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = matIcon, contentDescription = null, tint = matColor, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = material.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = material.size ?: material.subject,
                    fontSize = 11.sp,
                    color = TextTertiary
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(matColor.copy(alpha = 0.10f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("Buka", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = matColor)
            }
        }
    }
}

// ── SHARED ATTACHMENT UPLOAD BOX ──────────────────────────────────────────────
@Composable
private fun AssignmentAttachmentBox(
    attachedFileUrl: String?,
    attachedFileName: String?,
    isUploadingFile: Boolean,
    enabled: Boolean,
    onPickAttachment: (() -> Unit)?,
    onClearAttachment: (() -> Unit)?,
    optionalLabel: Boolean = false,
) {
    val isDark = LocalIsDarkTheme.current
    val hasAttachment = !attachedFileUrl.isNullOrBlank()
    val displayFileName = attachedFileName?.takeIf { it.isNotBlank() }
        ?: attachedFileUrl?.substringAfterLast('/')
        ?: "Berkas lampiran"

    when {
        isUploadingFile -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonBlue.copy(alpha = if (isDark) 0.14f else 0.08f))
                    .border(1.dp, NeonBlue.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(
                    color = NeonBlue,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mengunggah berkas lampiran...",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonBlue,
                    )
                    Text(
                        text = "Mohon tunggu hingga berkas tersimpan ke server",
                        fontSize = 10.5.sp,
                        color = TextSecondary,
                    )
                }
            }
        }

        hasAttachment -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonSuccess.copy(alpha = if (isDark) 0.14f else 0.08f))
                    .border(1.dp, NeonSuccess.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonSuccess.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Attachment,
                            contentDescription = null,
                            tint = NeonSuccess,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Berkas Terlampir ✓",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonSuccess,
                        )
                        Text(
                            text = displayFileName,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (enabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (onPickAttachment != null) {
                            OutlinedButton(
                                onClick = onPickAttachment,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NeonSuccess.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonSuccess),
                            ) {
                                Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ganti Berkas", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (onClearAttachment != null) {
                            OutlinedButton(
                                onClick = onClearAttachment,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NeonError.copy(alpha = 0.40f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonError),
                            ) {
                                Icon(Icons.Default.DeleteOutline, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Hapus", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        onPickAttachment != null -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudentNeon.copy(alpha = if (isDark) 0.10f else 0.06f))
                    .border(1.dp, StudentNeon.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable(enabled = enabled) { onPickAttachment() }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudentNeon.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = StudentNeon,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (optionalLabel) "Unggah Berkas Lampiran (Opsional)" else "Unggah Berkas / Foto Lembar Kerja",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Pilih foto bukti skor, PDF, atau Word (Maks. 25 MB)",
                            fontSize = 11.sp,
                            color = TextSecondary,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudentNeon)
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Pilih Berkas / Foto dari HP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

// ── SUBMISSION EDITOR ─────────────────────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun SubmissionEditor(
    isParent: Boolean,
    isSubmitting: Boolean,
    isActive: Boolean,
    content: String,
    onContentChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    hasQuestions: Boolean = false,
    allAnswered: Boolean = true,
    allowsFileSubmission: Boolean = true,
    attachedFileUrl: String? = null,
    attachedFileName: String? = null,
    isUploadingFile: Boolean = false,
    onPickAttachment: (() -> Unit)? = null,
    onClearAttachment: (() -> Unit)? = null,
) {
    var showEditorSheet by remember { mutableStateOf(false) }
    val isDark = LocalIsDarkTheme.current
    val submitBtnBg = if (isDark) Color(0xFF6366F1) else Color(0xFF4F46E5)
    val disabledBtnBg = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val disabledBtnFg = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val hasAttachment = allowsFileSubmission && !attachedFileUrl.isNullOrBlank()
    val canSubmitWork = if (hasQuestions) allAnswered else (content.isNotBlank() || hasAttachment)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(StudentNeon.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (allowsFileSubmission) Icons.Default.CloudUpload else Icons.Default.Edit,
                        contentDescription = null,
                        tint = StudentNeon,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        when {
                            isParent -> "Pengumpulan Tugas Anak"
                            allowsFileSubmission -> "Pengumpulan Berkas & Jawaban"
                            else -> "Pengumpulan Jawaban"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        when {
                            !isActive -> "Tugas telah ditutup"
                            isParent -> "Mode pratinjau orang tua"
                            allowsFileSubmission -> "Unggah foto/PDF lembar kerja atau tulis jawaban langsung"
                            else -> "Tulis uraian jawaban langsung untuk tugas ini"
                        },
                        fontSize = 10.sp,
                        color = TextTertiary
                    )
                }
            }

            HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)

            if (isParent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicBlack)
                        .border(1.dp, GlassBorder2, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (allowsFileSubmission) {
                            "Mode Pratinjau Orang Tua (Hanya siswa yang dapat mengunggah berkas & mengumpulkan tugas)"
                        } else {
                            "Mode Pratinjau Orang Tua (Hanya siswa yang dapat mengumpulkan tugas)"
                        },
                        fontSize = 11.5.sp,
                        color = TextTertiary,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (!isActive) {
                // Closed state
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicBlack)
                        .border(1.dp, GlassBorder2, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Tugas ini sudah ditutup dan tidak bisa dikirim",
                            fontSize = 12.sp,
                            color = TextTertiary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Prominent file/photo upload section ONLY for upload-based / PR assignments
                if (allowsFileSubmission) {
                    AssignmentAttachmentBox(
                        attachedFileUrl = attachedFileUrl,
                        attachedFileName = attachedFileName,
                        isUploadingFile = isUploadingFile,
                        enabled = !isSubmitting,
                        onPickAttachment = onPickAttachment,
                        onClearAttachment = onClearAttachment,
                        optionalLabel = false,
                    )
                }

                // Clickable text note/answer box that opens ModalBottomSheet
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicBlack)
                        .border(
                            1.dp,
                            if (content.isNotBlank()) StudentNeon.copy(alpha = 0.45f) else GlassBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { showEditorSheet = true }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    content.isNotBlank() -> content
                                    allowsFileSubmission -> "Ketuk untuk menulis uraian jawaban / catatan (opsional jika unggah berkas)..."
                                    else -> "Ketuk untuk menulis uraian jawaban tugas..."
                                },
                                fontSize = 12.sp,
                                color = if (content.isNotBlank()) TextPrimary else TextTertiary,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 18.sp
                            )
                            if (content.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${content.length} karakter tersimpan • Ketuk untuk mengedit",
                                    fontSize = 10.sp,
                                    color = StudentNeon,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Tulis Jawaban",
                            tint = StudentNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Primary submit button
                Button(
                    onClick = {
                        if (canSubmitWork) {
                            onSubmitClick()
                        } else {
                            showEditorSheet = true
                        }
                    },
                    enabled = canSubmitWork && !isSubmitting && !isUploadingFile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = submitBtnBg,
                        contentColor = Color.White,
                        disabledContainerColor = disabledBtnBg,
                        disabledContentColor = disabledBtnFg
                    ),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Mengirim...",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            tint = if (canSubmitWork) Color.White else disabledBtnFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                canSubmitWork -> "Kirim / Serahkan Tugas"
                                allowsFileSubmission -> "Lampirkan Berkas atau Isi Jawaban"
                                else -> "Isi Jawaban Terlebih Dahulu"
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (canSubmitWork) Color.White else disabledBtnFg,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEditorSheet = false },
            sheetState = sheetState,
            containerColor = CosmicNavy,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (allowsFileSubmission) "Lembar Jawaban & Lampiran" else "Lembar Jawaban",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = if (allowsFileSubmission) {
                                "Tulis uraian atau lampirkan berkas jawaban"
                            } else {
                                "Tulis uraian jawaban Anda di bawah ini"
                            },
                            fontSize = 11.5.sp,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = "${content.length} karakter",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudentNeon
                    )
                }

                if (allowsFileSubmission) {
                    AssignmentAttachmentBox(
                        attachedFileUrl = attachedFileUrl,
                        attachedFileName = attachedFileName,
                        isUploadingFile = isUploadingFile,
                        enabled = !isSubmitting,
                        onPickAttachment = onPickAttachment,
                        onClearAttachment = onClearAttachment,
                        optionalLabel = true,
                    )
                }

                OutlinedTextField(
                    value = content,
                    onValueChange = onContentChange,
                    placeholder = {
                        Text(
                            "Tulis jawaban atau catatan tambahan di sini...",
                            fontSize = 12.5.sp,
                            color = TextTertiary
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp),
                    maxLines = 8,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StudentNeon,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = CosmicBlack,
                        unfocusedContainerColor = CosmicBlack,
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditorSheet = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) {
                        Text("Simpan Draf", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            showEditorSheet = false
                            onSubmitClick()
                        },
                        enabled = canSubmitWork && !isSubmitting && !isUploadingFile,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = submitBtnBg,
                            contentColor = Color.White,
                            disabledContainerColor = disabledBtnBg,
                            disabledContentColor = disabledBtnFg
                        )
                    ) {
                        Icon(Icons.Default.Send, null, tint = if (canSubmitWork) Color.White else disabledBtnFg, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kumpulkan", fontWeight = FontWeight.Bold, color = if (canSubmitWork) Color.White else disabledBtnFg, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// ── SUBMISSION STATUS CARD (after submission) ─────────────────────────────────
@Composable
private fun SubmissionStatusCard(
    submission: AssignmentSubmission,
    maxScore: Int,
    childName: String = "",
) {
    val (statusColor, statusIcon, statusTitle) = when (submission.status) {
        "graded" -> Triple(NeonSuccess, Icons.Default.CheckCircle, "Tugas Dinilai")
        "late" -> Triple(NeonError, Icons.Default.Warning, "Terlambat")
        "submitted" -> Triple(NeonBlue, Icons.Default.Schedule, "Terkirim")
        else -> Triple(NeonWarning, Icons.Default.Schedule, "Menunggu Penilaian")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CosmicNavy)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(statusColor.copy(alpha = 0.45f), GlassBorder)
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Status header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.15f))
                            .border(1.dp, statusColor.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = statusTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = statusColor
                        )
                        Text(
                            text = "Dikirim: ${formatDateShort(submission.submittedAt)}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Score badge (if graded)
                if (submission.status == "graded" && submission.score != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(NeonSuccess.copy(alpha = 0.20f), NeonSuccess.copy(alpha = 0.08f))
                                )
                            )
                            .border(1.dp, NeonSuccess.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = NeonSuccess,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${submission.score}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = NeonSuccess
                                )
                            }
                            Text(
                                text = "dari $maxScore",
                                fontSize = 10.sp,
                                color = TextTertiary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Submitted attachment preview
            if (!submission.fileUrl.isNullOrBlank()) {
                val context = LocalContext.current
                val rawFileUrl = submission.fileUrl!!
                val resolvedUrl = remember(rawFileUrl) { resolveServerMediaUrl(rawFileUrl) }
                HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)
                Column {
                    Text(
                        "BERKAS LAMPIRAN YANG DIKIRIM",
                        fontSize = 10.sp,
                        color = TextTertiary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonBlue.copy(alpha = 0.10f))
                            .border(1.dp, NeonBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable {
                                runCatching {
                                    val intent = android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(resolvedUrl)
                                    ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                }.onFailure {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Tidak ada aplikasi untuk membuka berkas ini.",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Attachment, null, tint = NeonBlue, modifier = Modifier.size(17.dp))
                            Text(
                                text = rawFileUrl.substringAfterLast('/'),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonBlue)
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        ) {
                            Icon(Icons.Default.OpenInNew, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Text("Buka", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Submitted content preview
            if (!submission.content.isNullOrBlank()) {
                HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)
                Column {
                    Text(
                        "JAWABAN YANG DIKIRIM",
                        fontSize = 10.sp,
                        color = TextTertiary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CosmicBlack)
                            .border(1.dp, GlassBorder2, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = submission.content!!,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Feedback from teacher
            if (!submission.feedback.isNullOrBlank() && submission.status == "graded") {
                HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Grade,
                            contentDescription = null,
                            tint = NeonSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "CATATAN GURU",
                            fontSize = 10.sp,
                            color = NeonSuccess,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonSuccess.copy(alpha = 0.06f))
                            .border(1.dp, NeonSuccess.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = submission.feedback!!,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Parent child name
            if (childName.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Anak: $childName",
                        fontSize = 11.sp,
                        color = TextTertiary
                    )
                }
            }
        }
    }
}

// ── QUESTIONS SECTION ─────────────────────────────────────────────────────────
@Composable
private fun QuestionsSection(
    questions: List<AssignmentQuestion>,
    pgAnswers: Map<String, String>,
    essayAnswers: Map<String, String>,
    interactiveAnswers: Map<String, String>,
    onPgAnswerSelected: (String, String) -> Unit,
    onEssayAnswerChanged: (String, String) -> Unit,
    onInteractiveAnswerChanged: (String, String) -> Unit,
    isParent: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Section header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(StudentNeon.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = StudentNeon,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "Soal Tugas",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Text(
                    "${questions.size} soal · Jawab semua soal sebelum kumpul",
                    fontSize = 10.sp,
                    color = TextTertiary
                )
            }
        }

        val gameQuestions = questions.filter { isInteractiveGameQuestionType(it.questionType) }
        if (gameQuestions.isNotEmpty() && !isParent) {
            val doneGames = gameQuestions.count { q ->
                val qId = q.id ?: return@count false
                isInteractiveAnswerComplete(q.questionType, interactiveAnswers[qId], q.interactionConfigJson)
            }
            val pct = (doneGames.toFloat() / gameQuestions.size.toFloat()).coerceIn(0f, 1f)
            val allDone = doneGames >= gameQuestions.size
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CosmicNavy)
                    .border(
                        1.dp,
                        if (allDone) NeonSuccess.copy(alpha = 0.5f) else NeonBlue.copy(alpha = 0.35f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (allDone) "🎮 Semua Misi Game Siap Dikirim!" else "🎮 Arena Misi Game Interaktif",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (allDone) NeonSuccess else TextPrimary
                        )
                        Text(
                            text = "$doneGames / ${gameQuestions.size} Misi",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = if (allDone) NeonSuccess else NeonBlue
                        )
                    }
                    LinearProgressIndicator(
                        progress = { pct },
                        color = if (allDone) NeonSuccess else NeonBlue,
                        trackColor = CosmicBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        questions.forEachIndexed { idx, question ->
            val qId = question.id ?: return@forEachIndexed
            when {
                question.questionType.uppercase() == "MULTIPLE_CHOICE" -> MultipleChoiceCard(
                    index = idx + 1,
                    question = question,
                    selectedChoiceId = pgAnswers[qId],
                    onChoiceSelected = { choiceId -> onPgAnswerSelected(qId, choiceId) },
                    isParent = isParent,
                )
                isInteractiveGameQuestionType(question.questionType) -> InteractiveGameStudentCard(
                    index = idx + 1,
                    question = question,
                    answerJson = interactiveAnswers[qId],
                    onAnswerJsonChanged = { json -> onInteractiveAnswerChanged(qId, json) },
                    isParent = isParent,
                )
                else -> EssayQuestionCard(
                    index = idx + 1,
                    question = question,
                    answer = essayAnswers[qId] ?: "",
                    onAnswerChanged = { text -> onEssayAnswerChanged(qId, text) },
                    isParent = isParent,
                )
            }
        }
    }
}

@Composable
private fun MultipleChoiceCard(
    index: Int,
    question: AssignmentQuestion,
    selectedChoiceId: String?,
    onChoiceSelected: (String) -> Unit,
    isParent: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(StudentNeon.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$index", fontSize = 11.sp, fontWeight = FontWeight.Black, color = StudentNeon)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    QuestionPromptWithDiagram(
                        rawText = question.questionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        lineHeight = 20.sp
                    )
                    if (question.points != null) {
                        Spacer(Modifier.height(3.dp))
                        Text("${question.points} poin · Pilihan Ganda", fontSize = 10.sp, color = TextTertiary)
                    }
                }
            }

            HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)

            question.choices.sortedBy { it.orderIndex ?: 0 }.forEach { choice ->
                val choiceId = choice.id ?: return@forEach
                val isSelected = selectedChoiceId == choiceId
                val choiceColor = if (isSelected) StudentNeon else TextTertiary

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(choiceColor.copy(alpha = if (isSelected) 0.12f else 0.0f))
                        .border(
                            1.dp,
                            if (isSelected) StudentNeon.copy(alpha = 0.5f) else GlassBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .then(if (!isParent) Modifier.clickable { onChoiceSelected(choiceId) } else Modifier)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) StudentNeon else Color.Transparent)
                                .border(1.5.dp, choiceColor.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(CosmicBlack)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = choice.choiceText,
                            fontSize = 13.sp,
                            color = if (isSelected) TextPrimary else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun EssayQuestionCard(
    index: Int,
    question: AssignmentQuestion,
    answer: String,
    onAnswerChanged: (String) -> Unit,
    isParent: Boolean,
) {
    var showEssaySheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicNavy)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(NeonInfo.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$index", fontSize = 11.sp, fontWeight = FontWeight.Black, color = NeonInfo)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    QuestionPromptWithDiagram(
                        rawText = question.questionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        lineHeight = 20.sp
                    )
                    if (question.points != null) {
                        Spacer(Modifier.height(3.dp))
                        Text("${question.points} poin · Uraian", fontSize = 10.sp, color = TextTertiary)
                    }
                }
            }

            HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)

            if (isParent) {
                Text(
                    "Jawaban anak akan terisi di sini",
                    fontSize = 12.sp,
                    color = TextTertiary,
                    modifier = Modifier.padding(4.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicBlack)
                        .border(
                            1.dp,
                            if (answer.isNotBlank()) NeonInfo.copy(alpha = 0.45f) else GlassBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { showEssaySheet = true }
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (answer.isNotBlank()) answer else "Ketuk untuk menulis jawaban uraian soal ini...",
                                fontSize = 12.5.sp,
                                color = if (answer.isNotBlank()) TextPrimary else TextTertiary,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 18.sp
                            )
                            if (answer.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "✓ Terjawab (${answer.length} karakter) • Ketuk untuk mengedit",
                                    fontSize = 10.sp,
                                    color = NeonInfo,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Tulis Jawaban",
                            tint = NeonInfo,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    if (showEssaySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEssaySheet = false },
            sheetState = sheetState,
            containerColor = CosmicNavy,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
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
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(NeonInfo.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$index", fontSize = 12.sp, fontWeight = FontWeight.Black, color = NeonInfo)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Jawaban Soal Uraian #$index",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                    }
                    if (question.points != null) {
                        Text(
                            text = "${question.points} Poin",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonInfo
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicBlack)
                        .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    QuestionPromptWithDiagram(
                        rawText = question.questionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextPrimary,
                        lineHeight = 19.sp
                    )
                }

                OutlinedTextField(
                    value = answer,
                    onValueChange = onAnswerChanged,
                    placeholder = {
                        Text("Tulis jawabanmu untuk soal ini...", fontSize = 12.5.sp, color = TextTertiary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp),
                    maxLines = 7,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonInfo,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = CosmicBlack,
                        unfocusedContainerColor = CosmicBlack,
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${answer.length} karakter", fontSize = 10.5.sp, color = TextTertiary)
                }

                Button(
                    onClick = { showEssaySheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonInfo,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Jawaban Soal #$index", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

// ── SUBMITTED QUESTIONS REVIEW (READ-ONLY WITH FEEDBACK & SCORING) ───────────
@Composable
private fun SubmittedQuestionsReviewSection(
    questions: List<AssignmentQuestion>,
    submission: AssignmentSubmission,
    isParent: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Section Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(NeonBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = NeonBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = if (isParent) "Lembar Jawaban Anak" else "Lembar Jawaban yang Dikirimkan",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Text(
                    text = if (submission.status.lowercase() == "graded") {
                        "Tinjau koreksi & evaluasi nilai setiap soal"
                    } else {
                        "Tugas telah tersimpan & menunggu koreksi guru"
                    },
                    fontSize = 10.sp,
                    color = TextTertiary
                )
            }
        }

        val answersMap = remember(submission.answers) {
            submission.answers.associateBy { it.questionId }
        }

        questions.forEachIndexed { idx, question ->
            val qId = question.id ?: return@forEachIndexed
            val answer = answersMap[qId]

            when {
                question.questionType.uppercase() == "MULTIPLE_CHOICE" -> SubmittedMultipleChoiceCard(
                    index = idx + 1,
                    question = question,
                    answer = answer,
                    isGraded = submission.status.lowercase() == "graded",
                )
                isInteractiveGameQuestionType(question.questionType) -> SubmittedInteractiveGameReviewCard(
                    index = idx + 1,
                    question = question,
                    answer = answer,
                    isGraded = submission.status.lowercase() == "graded",
                )
                else -> SubmittedEssayCard(
                    index = idx + 1,
                    question = question,
                    answer = answer,
                    fallbackContent = if (idx == 0) submission.content else null,
                    isGraded = submission.status.lowercase() == "graded",
                )
            }
        }
    }
}

@Composable
private fun SubmittedMultipleChoiceCard(
    index: Int,
    question: AssignmentQuestion,
    answer: SubmissionAnswer?,
    isGraded: Boolean,
) {
    val chosenChoiceId = answer?.chosenChoiceId
    val isCorrect = answer?.isCorrect

    val statusColor = when {
        !isGraded -> NeonBlue
        isCorrect == true -> NeonSuccess
        else -> NeonError
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicNavy)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(statusColor.copy(alpha = 0.35f), GlassBorder)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header Row: index + question text + score pill
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$index", fontSize = 11.sp, fontWeight = FontWeight.Black, color = statusColor)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    QuestionPromptWithDiagram(
                        rawText = question.questionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${question.points ?: 10} poin · Pilihan Ganda",
                            fontSize = 10.sp,
                            color = TextTertiary
                        )
                        if (isGraded) {
                            val badgeColor = if (isCorrect == true) NeonSuccess else NeonError
                            val effectiveEarned = if (isCorrect == true) {
                                val raw = answer?.pointsEarned ?: 0
                                if (raw > 0) raw else (question.points ?: 10)
                            } else 0
                            val badgeText = if (isCorrect == true) "+$effectiveEarned Poin (Benar)" else "0 Poin (Salah)"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(badgeColor.copy(alpha = 0.15f))
                                    .border(0.5.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)

            // Choices list
            question.choices.sortedBy { it.orderIndex ?: 0 }.forEach { choice ->
                val choiceId = choice.id ?: return@forEach
                val isSelected = choiceId == chosenChoiceId
                val isAnswerKey = isGraded && choice.isCorrect == true

                val (cardBg, cardBorder, cardTint) = when {
                    isSelected && isGraded && isCorrect == true -> Triple(
                        NeonSuccess.copy(alpha = 0.12f),
                        NeonSuccess.copy(alpha = 0.6f),
                        NeonSuccess
                    )
                    isSelected && isGraded && isCorrect == false -> Triple(
                        NeonError.copy(alpha = 0.12f),
                        NeonError.copy(alpha = 0.6f),
                        NeonError
                    )
                    isSelected -> Triple(
                        NeonBlue.copy(alpha = 0.12f),
                        NeonBlue.copy(alpha = 0.6f),
                        NeonBlue
                    )
                    isAnswerKey -> Triple(
                        NeonSuccess.copy(alpha = 0.06f),
                        NeonSuccess.copy(alpha = 0.35f),
                        NeonSuccess
                    )
                    else -> Triple(
                        Color.Transparent,
                        GlassBorder,
                        TextTertiary
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(cardBg)
                        .border(1.dp, cardBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) cardTint else Color.Transparent)
                                    .border(1.5.dp, cardTint.copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(CosmicBlack)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = choice.choiceText,
                                fontSize = 13.sp,
                                color = if (isSelected || isAnswerKey) TextPrimary else TextSecondary,
                                fontWeight = if (isSelected || isAnswerKey) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(cardTint.copy(alpha = 0.18f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isGraded) {
                                        if (isCorrect == true) "Pilihan Kamu (Benar)" else "Pilihan Kamu (Salah)"
                                    } else "Jawaban Kamu",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cardTint
                                )
                            }
                        } else if (isAnswerKey) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonSuccess.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Kunci Jawaban",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonSuccess
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubmittedEssayCard(
    index: Int,
    question: AssignmentQuestion,
    answer: SubmissionAnswer?,
    fallbackContent: String?,
    isGraded: Boolean,
) {
    val submittedText = answer?.textAnswer?.takeIf { it.isNotBlank() } ?: fallbackContent
    val pointsEarned = answer?.pointsEarned
    val maxPoints = question.points ?: 20

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CosmicNavy)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(NeonInfo.copy(alpha = 0.35f), GlassBorder)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Question header
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(NeonInfo.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$index", fontSize = 11.sp, fontWeight = FontWeight.Black, color = NeonInfo)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    QuestionPromptWithDiagram(
                        rawText = question.questionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$maxPoints poin · Esai / Uraian",
                            fontSize = 10.sp,
                            color = TextTertiary
                        )
                        if (isGraded && pointsEarned != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonSuccess.copy(alpha = 0.15f))
                                    .border(0.5.dp, NeonSuccess.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Nilai: $pointsEarned / $maxPoints",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonSuccess
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)

            // Submitted essay text
            Column {
                Text(
                    text = "JAWABAN YANG DIKUMPULKAN",
                    fontSize = 10.sp,
                    color = TextTertiary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CosmicBlack)
                        .border(1.dp, GlassBorder2, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = submittedText ?: "(Tidak ada jawaban yang dikirim)",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                }
            }

            // Teacher Feedback (if any)
            val feedback = answer?.teacherFeedback
            if (!feedback.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(TeacherNeon.copy(alpha = 0.08f))
                        .border(1.dp, TeacherNeon.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Grade,
                                contentDescription = null,
                                tint = TeacherNeon,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Evaluasi & Catatan Guru:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TeacherNeon
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = feedback,
                            fontSize = 12.sp,
                            color = TextPrimary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

// ── QUESTIONS SUBMISSION ACTION CARD (BEFORE SUBMISSION) ─────────────────────
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun QuestionsSubmissionCard(
    isParent: Boolean,
    isSubmitting: Boolean,
    isActive: Boolean,
    totalQuestions: Int,
    answeredCount: Int,
    allAnswered: Boolean,
    content: String,
    onContentChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    allowsFileSubmission: Boolean = false,
    attachedFileUrl: String? = null,
    attachedFileName: String? = null,
    isUploadingFile: Boolean = false,
    onPickAttachment: (() -> Unit)? = null,
    onClearAttachment: (() -> Unit)? = null,
) {
    var showNoteAndSubmitSheet by remember { mutableStateOf(false) }

    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val studentAccent = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val submitBtnBg = if (isDark) Color(0xFF6366F1) else Color(0xFF4F46E5)
    val submitBtnFg = Color.White
    val disabledBtnBg = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val disabledBtnFg = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val successColor = if (isDark) Color(0xFF10B981) else Color(0xFF16A34A)
    val warningColor = if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706)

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
            // Header: Icon + Title + Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (allAnswered) successColor.copy(alpha = if (isDark) 0.20f else 0.12f) else studentAccent.copy(alpha = if (isDark) 0.20f else 0.12f))
                            .border(1.dp, if (allAnswered) successColor.copy(alpha = 0.35f) else studentAccent.copy(alpha = 0.30f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (allAnswered) Icons.Default.CheckCircle else Icons.Default.Edit,
                            contentDescription = null,
                            tint = if (allAnswered) successColor else studentAccent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Pengumpulan Tugas",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = if (allAnswered) "Semua soal telah dijawab" else "$answeredCount dari $totalQuestions soal telah dijawab",
                            fontSize = 11.sp,
                            color = if (allAnswered) successColor else warningColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (allAnswered) successColor.copy(alpha = if (isDark) 0.18f else 0.10f) else innerCardBg,
                    border = BorderStroke(1.dp, if (allAnswered) successColor.copy(alpha = 0.4f) else innerCardBorder)
                ) {
                    Text(
                        text = "$answeredCount / $totalQuestions",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (allAnswered) successColor else textSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = cardBorder, thickness = 0.5.dp)

            if (!isParent && isActive) {
                // Clickable note row that opens the Bottom Sheet
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showNoteAndSubmitSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    color = innerCardBg,
                    border = BorderStroke(
                        1.dp,
                        if (content.isNotBlank()) studentAccent.copy(alpha = 0.45f) else innerCardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (content.isNotBlank()) "Catatan untuk Guru:" else "Tambah Catatan untuk Guru (Opsional)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (content.isNotBlank()) studentAccent else textSecondary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (content.isNotBlank()) content else "Ketuk untuk menulis pesan atau catatan tambahan...",
                                fontSize = 12.sp,
                                color = if (content.isNotBlank()) textPrimary else textTertiary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Tambah Catatan",
                            tint = studentAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Submit Button
            if (isParent) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = innerCardBg,
                    border = BorderStroke(1.dp, innerCardBorder)
                ) {
                    Text(
                        text = "Mode Pratinjau Orang Tua (Hanya siswa yang dapat mengumpulkan tugas)",
                        fontSize = 11.sp,
                        color = textTertiary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else if (!isActive) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = innerCardBg,
                    border = BorderStroke(1.dp, innerCardBorder)
                ) {
                    Text(
                        text = "Tugas ini telah ditutup dan tidak menerima pengumpulan baru.",
                        fontSize = 11.sp,
                        color = textTertiary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Button(
                    onClick = { showNoteAndSubmitSheet = true },
                    enabled = allAnswered && !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = submitBtnBg,
                        contentColor = submitBtnFg,
                        disabledContainerColor = disabledBtnBg,
                        disabledContentColor = disabledBtnFg
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = submitBtnFg,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Mengirimkan...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            tint = if (allAnswered) submitBtnFg else disabledBtnFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (allAnswered) "Kumpulkan Tugas" else "Lengkapi Jawaban (${totalQuestions - answeredCount} soal lagi)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showNoteAndSubmitSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showNoteAndSubmitSheet = false },
            sheetState = sheetState,
            containerColor = cardBg,
            contentColor = textPrimary,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pengumpulan Lembar Tugas",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "$answeredCount dari $totalQuestions soal telah terjawab",
                            fontSize = 11.5.sp,
                            color = if (allAnswered) successColor else warningColor
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (allAnswered) successColor.copy(alpha = if (isDark) 0.18f else 0.10f) else innerCardBg,
                        border = BorderStroke(1.dp, if (allAnswered) successColor.copy(alpha = 0.4f) else innerCardBorder)
                    ) {
                        Text(
                            text = "$answeredCount / $totalQuestions",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (allAnswered) successColor else textSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (allowsFileSubmission) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "LAMPIRAN BERKAS TAMBAHAN (OPSIONAL)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textTertiary,
                            letterSpacing = 0.5.sp
                        )
                        AssignmentAttachmentBox(
                            attachedFileUrl = attachedFileUrl,
                            attachedFileName = attachedFileName,
                            isUploadingFile = isUploadingFile,
                            enabled = !isSubmitting,
                            onPickAttachment = onPickAttachment,
                            onClearAttachment = onClearAttachment,
                            optionalLabel = true,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "CATATAN TAMBAHAN UNTUK GURU (OPSIONAL)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textTertiary,
                        letterSpacing = 0.5.sp
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = onContentChange,
                        placeholder = {
                            Text(
                                "Tulis catatan atau pesan tambahan untuk guru...",
                                fontSize = 12.5.sp,
                                color = textTertiary
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp),
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = studentAccent,
                            unfocusedBorderColor = innerCardBorder,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedContainerColor = innerCardBg,
                            unfocusedContainerColor = innerCardBg,
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showNoteAndSubmitSheet = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, innerCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = textPrimary)
                    ) {
                        Text("Simpan Catatan", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }

                    Button(
                        onClick = {
                            showNoteAndSubmitSheet = false
                            onSubmitClick()
                        },
                        enabled = allAnswered && !isSubmitting,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = submitBtnBg,
                            contentColor = submitBtnFg,
                            disabledContainerColor = disabledBtnBg,
                            disabledContentColor = disabledBtnFg
                        )
                    ) {
                        Icon(Icons.Default.Send, null, tint = submitBtnFg, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (allAnswered) "Kumpulkan Tugas" else "Belum Lengkap",
                            fontWeight = FontWeight.Bold,
                            color = submitBtnFg,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
