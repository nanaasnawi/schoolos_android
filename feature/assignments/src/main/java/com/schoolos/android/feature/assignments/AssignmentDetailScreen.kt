package com.schoolos.android.feature.assignments

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import com.schoolos.android.core.designsystem.SchoolOsConfirmationDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.designsystem.CosmicBlack
import com.schoolos.android.core.designsystem.CosmicNavy
import com.schoolos.android.core.designsystem.CosmicSurface2
import com.schoolos.android.core.designsystem.ErrorState
import com.schoolos.android.core.designsystem.ExecutiveTopBar
import com.schoolos.android.core.designsystem.GlassBorder
import com.schoolos.android.core.designsystem.LoadingState
import com.schoolos.android.core.designsystem.NeonSuccess
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.core.designsystem.NeonError
import com.schoolos.android.core.designsystem.StatusChip
import com.schoolos.android.core.designsystem.TextPrimary
import com.schoolos.android.core.designsystem.TextSecondary
import com.schoolos.android.core.designsystem.TextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentDetailScreen(
    onBack: (() -> Unit)? = null,
    onOpenMaterial: (String) -> Unit = {},
    onAskTeacher: ((assignmentTitle: String, assignmentId: String, subjectName: String, teacherName: String, customQuestion: String) -> Unit)? = null,
    viewModel: AssignmentDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var content by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }
    var pgAnswers by remember { mutableStateOf(emptyMap<String, String>()) }
    var essayAnswers by remember { mutableStateOf(emptyMap<String, String>()) }
    var interactiveAnswers by remember { mutableStateOf(emptyMap<String, String>()) }

    val attachmentPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            scope.launch {
                runCatching {
                    val maxBytes = 25L * 1024L * 1024L
                    val (fileName, mimeType, bytes) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        var resolvedName: String? = null
                        if (it.scheme == "content") {
                            context.contentResolver.query(
                                it,
                                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME, android.provider.OpenableColumns.SIZE),
                                null,
                                null,
                                null
                            )?.use { cursor ->
                                if (cursor.moveToFirst()) {
                                    val nameIdx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                                        resolvedName = cursor.getString(nameIdx)
                                    }
                                    val sizeIdx = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                                        val size = cursor.getLong(sizeIdx)
                                        if (size > maxBytes) {
                                            throw IllegalArgumentException("Ukuran berkas lampiran melebihi batas maksimal 25 MB.")
                                        }
                                    }
                                }
                            }
                        }
                        val mime = context.contentResolver.getType(it) ?: "application/octet-stream"
                        val inferredExt = android.webkit.MimeTypeMap.getSingleton()
                            .getExtensionFromMimeType(mime)
                            ?.lowercase()
                            ?.takeIf { ext -> ext.isNotBlank() }
                        var name = (resolvedName ?: it.lastPathSegment?.substringAfterLast('/') ?: "lampiran_tugas_${System.currentTimeMillis()}")
                            .trim()
                            .replace(':', '_')
                            .ifBlank { "lampiran_tugas_${System.currentTimeMillis()}" }
                        if (!name.contains('.') && inferredExt != null) {
                            name = "$name.$inferredExt"
                        }
                        val data = context.contentResolver.openInputStream(it)?.use { stream -> stream.readBytes() }
                            ?: throw IllegalArgumentException("Gagal membaca berkas lampiran.")
                        if (data.size > maxBytes) {
                            throw IllegalArgumentException("Ukuran berkas lampiran melebihi batas maksimal 25 MB.")
                        }
                        Triple(name, mime, data)
                    }
                    viewModel.uploadAttachment(bytes, fileName, mimeType)
                }.onFailure { err ->
                    Toast.makeText(context, err.message ?: "Gagal membaca berkas lampiran.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    LaunchedEffect(state.submitSuccess) {
        if (state.submitSuccess) {
            val savedSub = state.submission
            val toastText = if (savedSub != null && savedSub.status.equals("graded", ignoreCase = true) && savedSub.score != null) {
                "Misi selesai! Skor otomatis kamu: ${savedSub.score} / 100"
            } else {
                "Tugas berhasil dikumpulkan!"
            }
            Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
            content = ""
            pgAnswers = emptyMap()
            essayAnswers = emptyMap()
            interactiveAnswers = emptyMap()
            viewModel.dismissSubmitSuccess()
        }
    }

    LaunchedEffect(state.submitError) {
        state.submitError?.let { err ->
            Toast.makeText(context, "Gagal mengumpulkan tugas: $err", Toast.LENGTH_LONG).show()
            viewModel.dismissSubmitError()
        }
    }

    Scaffold(
        containerColor = CosmicBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            when {
                state.assignment != null -> {
                    val a = state.assignment!!
                    val isPrincipal = com.schoolos.android.core.auth.isPrincipalRole(state.userRole)
                    val isTeacher = com.schoolos.android.core.auth.isTeacherRole(state.userRole) || isPrincipal
                    ExecutiveTopBar(
                        title = a.title,
                        subtitle = when {
                            isPrincipal -> "Monitoring Penugasan • ${a.subjectName ?: "Mata Pelajaran"}"
                            isTeacher -> "Tugas & Penilaian • ${a.subjectName ?: "Mata Pelajaran"}"
                            else -> "Detail Tugas • ${a.subjectName ?: "Mata Pelajaran"}"
                        },
                        onBack = onBack,
                        actions = {
                            val isSubmitted = state.submission != null && state.submission?.status != "pending"
                            val isGraded = state.submission?.status == "graded"
                            val topStatus = when {
                                isTeacher -> when (a.status.lowercase()) {
                                    "published" -> "Aktif"
                                    "draft" -> "Draft"
                                    "closed" -> "Ditutup"
                                    else -> a.status.replaceFirstChar { it.uppercase() }
                                }
                                isGraded -> "Dinilai"
                                isSubmitted -> "Dikumpulkan"
                                !a.isActive || a.status.lowercase() in listOf("closed", "archived") -> "Ditutup"
                                else -> "Aktif"
                            }
                            StatusChip(label = topStatus)
                        },
                    )
                }
                else -> ExecutiveTopBar(
                    title = "Detail Tugas",
                    onBack = onBack,
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> LoadingState()
                state.error != null -> ErrorState(message = state.error!!, onRetry = viewModel::load)
                state.assignment != null -> {
                    val a = state.assignment!!
                    val isPrincipal = com.schoolos.android.core.auth.isPrincipalRole(state.userRole)
                    val isTeacher = com.schoolos.android.core.auth.isTeacherRole(state.userRole) || isPrincipal
                    val isParent = com.schoolos.android.core.auth.isParentRole(state.userRole)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 80.dp,
                        ),
                    ) {
                        // ── INFO STRIP ────────────────────────────────────
                        item {
                            AssignmentInfoStrip(
                                dueAt = a.dueAt,
                                subjectName = a.subjectName,
                                teacherName = a.teacherName,
                            )
                            Spacer(Modifier.height(14.dp))
                        }

                        // ── ROLE-SPECIFIC CONTENT ─────────────────────────
                        item {
                            if (isTeacher) {
                                TeacherAssignmentDetailContent(
                                    assignment = a,
                                    allSubmissions = state.allSubmissions,
                                    isGrading = state.isGrading,
                                    gradeSuccess = state.gradeSuccess,
                                    gradeError = state.gradeError,
                                    onGrade = { submissionId, score, feedback, answerPoints ->
                                        viewModel.gradeSubmission(submissionId, score, feedback, answerPoints)
                                    },
                                    onDismissGradeSuccess = viewModel::dismissGradeSuccess,
                                    onDismissGradeError = viewModel::dismissGradeError,
                                )
                            } else {
                                StudentAssignmentDetailContent(
                                    assignment = a,
                                    submission = state.submission,
                                    isParent = isParent,
                                    isSubmitting = state.isSubmitting,
                                    content = content,
                                    onContentChange = { content = it },
                                    onOpenMaterial = onOpenMaterial,
                                    onSubmitClick = { showConfirm = true },
                                    childName = state.childName,
                                    onAskTeacher = { customQuestion ->
                                        val teacher: String = a.teacherName?.takeIf { it.isNotBlank() && !it.equals("Guru Pengampu", ignoreCase = true) } ?: "Guru Mata Pelajaran"
                                        onAskTeacher?.invoke(
                                            a.title,
                                            a.id,
                                            a.subjectName ?: "Tugas",
                                            teacher,
                                            customQuestion,
                                        )
                                    },
                                    pgAnswers = pgAnswers,
                                    essayAnswers = essayAnswers,
                                    interactiveAnswers = interactiveAnswers,
                                    onPgAnswerSelected = { qId, choiceId ->
                                        pgAnswers = pgAnswers + (qId to choiceId)
                                    },
                                    onEssayAnswerChanged = { qId, text ->
                                        essayAnswers = essayAnswers + (qId to text)
                                    },
                                    onInteractiveAnswerChanged = { qId, json ->
                                        interactiveAnswers = interactiveAnswers + (qId to json)
                                    },
                                    attachedFileUrl = if (a.allowsFileSubmission) state.attachedFileUrl else null,
                                    attachedFileName = if (a.allowsFileSubmission) state.attachedFileName else null,
                                    isUploadingFile = if (a.allowsFileSubmission) state.isUploadingFile else false,
                                    onPickAttachment = if (a.allowsFileSubmission) {
                                        { attachmentPickerLauncher.launch("*/*") }
                                    } else {
                                        null
                                    },
                                    onClearAttachment = if (a.allowsFileSubmission) viewModel::clearAttachment else null,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirm) {
        SchoolOsConfirmationDialog(
            title = "Kumpulkan Tugas Mandiri?",
            message = "Pastikan seluruh lembar jawaban kamu sudah benar sebelum dikirimkan ke guru pembimbing.",
            confirmText = "Ya, Kumpulkan",
            dismissText = "Periksa Lagi",
            icon = Icons.Default.Schedule,
            accentColor = Color(0xFF10B981),
            confirmButtonColor = Color(0xFF10B981),
            onConfirm = {
                showConfirm = false
                viewModel.submit(
                    content = content,
                    pgAnswers = pgAnswers,
                    essayAnswers = essayAnswers,
                    interactiveAnswers = interactiveAnswers,
                )
            },
            onDismiss = { showConfirm = false }
        )
    }

    val xpReward by viewModel.xpRewardEvent.collectAsState()
    com.schoolos.android.core.designsystem.XpCelebrationDialog(
        reward = xpReward,
        onDismiss = { viewModel.clearXpReward() },
    )
}

// ── ASSIGNMENT INFO STRIP ─────────────────────────────────────────────────────

@Composable
private fun AssignmentInfoStrip(
    dueAt: String?,
    subjectName: String?,
    teacherName: String?,
) {
    val dueInfo = dueDateInfo(dueAt)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicNavy)
            .border(0.5.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Subject + teacher column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subjectName?.ifBlank { "Mata Pelajaran" } ?: "Mata Pelajaran",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val displayTeacher = teacherName?.takeIf { it.isNotBlank() && !it.equals("Guru Pengampu", ignoreCase = true) } ?: "Guru Mata Pelajaran"
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Person,
                        contentDescription = null,
                        tint = com.schoolos.android.core.designsystem.TeacherNeon,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Guru: $displayTeacher",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Due date pill
            if (dueInfo != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(dueInfo.color.copy(alpha = 0.12f))
                        .border(0.5.dp, dueInfo.color.copy(alpha = 0.30f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = dueInfo.color,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = dueInfo.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = dueInfo.color,
                    )
                }
            }
        }
    }
}