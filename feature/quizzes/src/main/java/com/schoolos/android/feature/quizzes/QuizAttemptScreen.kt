package com.schoolos.android.feature.quizzes

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Timer
import com.schoolos.android.core.designsystem.QuestionPromptWithDiagram
import com.schoolos.android.core.designsystem.SchoolOsConfirmationDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.R as CoreR
import com.schoolos.android.core.designsystem.*
import kotlinx.coroutines.delay

private val ChoiceLabels = listOf("A", "B", "C", "D", "E")

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun tryEngageExamLockTask(activity: Activity?) {
    if (activity == null) return
    try {
        val am = activity.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        if (am?.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
            activity.startLockTask()
        }
    } catch (_: Throwable) {
    }
}

private fun tryReleaseExamLockTask(activity: Activity?) {
    if (activity == null) return
    try {
        activity.stopLockTask()
    } catch (_: Throwable) {
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizAttemptScreen(
    onBack: () -> Unit = {},
    onSubmitted: (attemptId: String, score: Int, totalPoints: Int) -> Unit = { _, _, _ -> },
    viewModel: QuizAttemptViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var showConfirm by remember { mutableStateOf(false) }
    var showQuestionMapSheet by remember { mutableStateOf(false) }

    val xpReward by viewModel.xpRewardEvent.collectAsState()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val isExamLocked = !state.isLoading &&
        state.questions.isNotEmpty() &&
        !state.submitSuccess &&
        state.forcedTerminationNotice == null
    var hasShownStartToast by remember { mutableStateOf(false) }
    var examLockStartedAtMs by remember { mutableLongStateOf(0L) }
    val leaveViolationCount = state.leaveViolationsCount
    var showLeaveViolationDialog by remember { mutableStateOf(false) }

    val showBlockedExitToast = remember(context) {
        {
            Toast.makeText(
                context,
                "Ujian sedang dikerjakan! Dilarang keluar dari aplikasi sebelum jawaban dikumpulkan.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Immediate notice toast when the exam session starts + periodic proctor heartbeat
    LaunchedEffect(isExamLocked) {
        if (!isExamLocked) return@LaunchedEffect
        if (!hasShownStartToast) {
            hasShownStartToast = true
            Toast.makeText(
                context,
                "Ujian dimulai! Selama mengerjakan dilarang keluar dari aplikasi sebelum mengumpulkan jawaban.",
                Toast.LENGTH_LONG
            ).show()
        }
        viewModel.sendProctorEvent("HEARTBEAT", "Siswa masuk layar ujian Android CBT")
        while (true) {
            delay(25_000L)
            viewModel.sendProctorEvent("HEARTBEAT", "Siswa aktif di aplikasi Android CBT")
        }
    }

    // Hard-block Android Back button & swipe gesture while exam is active
    BackHandler(enabled = isExamLocked) {
        showBlockedExitToast()
    }

    // Enforce FLAG_SECURE + Screen Pinning while exam is active; release cleanly on finish/dispose
    DisposableEffect(isExamLocked, activity) {
        if (isExamLocked && activity != null) {
            examLockStartedAtMs = System.currentTimeMillis()
            activity.window?.addFlags(
                WindowManager.LayoutParams.FLAG_SECURE or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
            tryEngageExamLockTask(activity)
        }
        onDispose {
            activity?.window?.clearFlags(
                WindowManager.LayoutParams.FLAG_SECURE or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
            tryReleaseExamLockTask(activity)
        }
    }

    // Detect & warn immediately if student switches away from or backgrounds the exam app
    DisposableEffect(lifecycleOwner, isExamLocked, state.isSubmitting, state.violationLimitLocked, state.leaveViolationsCount, state.maxViolations) {
        val observer = LifecycleEventObserver { _, event ->
            if (!isExamLocked) return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    val elapsedSinceLock = System.currentTimeMillis() - examLockStartedAtMs
                    if (!state.isSubmitting && !state.violationLimitLocked && elapsedSinceLock > 2500L) {
                        val nextPreview = state.leaveViolationsCount + 1
                        viewModel.recordLocalLeaveViolation()
                        showLeaveViolationDialog = true
                        val toastMsg = if (nextPreview >= state.maxViolations) {
                            "BATAS PELANGGARAN (${nextPreview}/${state.maxViolations}): Ujian dikumpulkan otomatis!"
                        } else if (nextPreview == state.maxViolations - 1) {
                            "PERINGATAN TERAKHIR (${nextPreview}/${state.maxViolations}): 1 pelanggaran lagi ujian otomatis dikumpulkan!"
                        } else {
                            "PERINGATAN UJIAN (${nextPreview}/${state.maxViolations}): Dilarang keluar dari aplikasi saat ujian!"
                        }
                        Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (state.leaveViolationsCount > 0) {
                        val resumeMsg = if (state.leaveViolationsCount >= state.maxViolations) {
                            "Batas pelanggaran tercapai (${state.leaveViolationsCount}/${state.maxViolations}). Jawaban sedang dikumpulkan."
                        } else if (state.leaveViolationsCount == state.maxViolations - 1) {
                            "PERINGATAN TERAKHIR (${state.leaveViolationsCount}/${state.maxViolations}): Tetap di layar ujian!"
                        } else {
                            "Dilarang meninggalkan layar ujian! Peringatan: ${state.leaveViolationsCount}/${state.maxViolations}."
                        }
                        Toast.makeText(context, resumeMsg, Toast.LENGTH_LONG).show()
                        showLeaveViolationDialog = true
                        if (!state.violationLimitLocked) {
                            tryEngageExamLockTask(activity)
                        }
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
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
    val studentAccent = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)

    LaunchedEffect(state.submitSuccess) {
        if (state.submitSuccess && state.resultAttempt != null && xpReward == null) {
            val attempt = state.resultAttempt!!
            onSubmitted(attempt.id, attempt.score ?: 0, attempt.totalPoints)
        }
    }

    when {
        state.isLoading -> LoadingState()
        state.questions.isEmpty() && !state.isLoading -> {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(CosmicBlack)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        painter = painterResource(id = CoreR.drawable.ic_modern_quiz),
                        contentDescription = null,
                        tint = if (state.error != null) Color(0xFFEF4444) else textTertiary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = state.error ?: "Tidak ada soal tersedia pada kuis ini",
                        color = if (state.error != null) textPrimary else textSecondary,
                        fontSize = 14.sp,
                        fontWeight = if (state.error != null) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = studentAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text("Kembali", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        else -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CosmicBlack)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {

                    // ── 1. TOP BAR WITH LIVE COUNTDOWN TIMER ─────────────────
                    QuizTopBar(
                        currentIndex = state.currentIndex,
                        totalQuestions = state.questions.size,
                        progress = state.progress,
                        answeredCount = state.answeredCount,
                        remainingSeconds = state.remainingSeconds,
                        isExamLocked = isExamLocked,
                        leaveViolationCount = leaveViolationCount,
                        onOpenQuestionMap = { showQuestionMapSheet = true },
                        onClose = {
                            if (isExamLocked) {
                                showBlockedExitToast()
                            } else {
                                onBack()
                            }
                        },
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        innerCardBg = innerCardBg,
                        innerCardBorder = innerCardBorder,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        studentAccent = studentAccent,
                    )

                    // ── 2. QUESTION NAVIGATOR PILLS ──────────────────────────
                    LazyRow(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(state.questions) { index, question ->
                            val isAnswered = isAndroidQuestionAnswerComplete(question, state.answers[question.id])
                            val isFlagged = question.id in state.flaggedIds
                            val isCurrent = index == state.currentIndex
                            val warnAmber = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
                            val pillBg = when {
                                isCurrent  -> studentAccent
                                isFlagged  -> warnAmber.copy(alpha = 0.16f)
                                isAnswered -> if (isDark) Color(0xFF064E3B) else Color(0xFFDCFCE7)
                                else       -> innerCardBg
                            }
                            val pillBorder = when {
                                isCurrent  -> studentAccent
                                isFlagged  -> warnAmber
                                isAnswered -> if (isDark) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFF86EFAC)
                                else       -> innerCardBorder
                            }
                            val pillTextColor = when {
                                isCurrent  -> Color.White
                                isFlagged  -> warnAmber
                                isAnswered -> if (isDark) Color(0xFF34D399) else Color(0xFF15803D)
                                else       -> textTertiary
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(pillBg)
                                    .border(1.dp, pillBorder, RoundedCornerShape(10.dp))
                                    .clickable { viewModel.goToQuestion(index) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${index + 1}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pillTextColor,
                                )
                            }
                        }
                    }

                    // ── 3. RESPONSIVE QUESTION CONTENT (Single-Pane Phone / Two-Pane Tablet) ──
                    val question = state.currentQuestion
                    if (question != null) {
                        AnimatedContent(
                            targetState = state.currentIndex,
                            transitionSpec = {
                                if (targetState > initialState) {
                                    (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { -it } + fadeOut())
                                } else {
                                    (slideInHorizontally { -it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
                                }
                            },
                            label = "questionSlide",
                            modifier = Modifier.weight(1f),
                        ) { _ ->
                            val isFlagged = question.id in state.flaggedIds
                            val warnAmber = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)

                            @Composable
                            fun QuestionStemCard(modifier: Modifier = Modifier) {
                                Surface(
                                    modifier = modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, cardBorder),
                                    shadowElevation = 0.dp,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        val qVariatifType = normalizeAndroidQuestionType(question.questionType)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = studentAccent.copy(alpha = 0.12f),
                                                    border = BorderStroke(1.dp, studentAccent.copy(alpha = 0.35f)),
                                                ) {
                                                    Text(
                                                        text = "SOAL NO. ${state.currentIndex + 1}",
                                                        color = studentAccent,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = innerCardBg,
                                                    border = BorderStroke(1.dp, innerCardBorder),
                                                ) {
                                                    Text(
                                                        text = androidQuestionTypeLabel(qVariatifType),
                                                        color = textSecondary,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    )
                                                }
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { viewModel.toggleFlagQuestion(question.id) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isFlagged) warnAmber.copy(alpha = 0.16f) else innerCardBg,
                                                    border = BorderStroke(1.dp, if (isFlagged) warnAmber else innerCardBorder),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isFlagged) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                            contentDescription = "Ragu-Ragu",
                                                            tint = if (isFlagged) warnAmber else textTertiary,
                                                            modifier = Modifier.size(13.dp),
                                                        )
                                                        Text(
                                                            text = "Ragu",
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isFlagged) warnAmber else textSecondary,
                                                        )
                                                    }
                                                }

                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = innerCardBg,
                                                    border = BorderStroke(1.dp, innerCardBorder),
                                                ) {
                                                    Text(
                                                        text = "+${question.points}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDark) Color(0xFF34D399) else Color(0xFF16A34A),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    )
                                                }
                                            }
                                        }

                                        QuestionPromptWithDiagram(
                                            rawText = question.questionText,
                                            explicitImageUrl = question.imageUrl,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary,
                                            lineHeight = 22.sp,
                                        )
                                    }
                                }
                            }

                            @Composable
                            fun AnswerInputBlock() {
                                when (normalizeAndroidQuestionType(question.questionType)) {
                                    AndroidVariatifQuestionType.MULTIPLE_CHOICE -> {
                                        question.choices.forEachIndexed { idx, choice ->
                                            val choiceKey = "choice_${choice.id}"
                                            val isSelected = state.answers[question.id] == choiceKey
                                            val label = ChoiceLabels.getOrElse(idx) { "${idx + 1}" }
                                            ModernAnswerBubble(
                                                label = label,
                                                text = choice.choiceText,
                                                isSelected = isSelected,
                                                onClick = { viewModel.selectAnswer(question.id, choiceKey) },
                                                isDark = isDark,
                                                cardBg = cardBg,
                                                cardBorder = cardBorder,
                                                innerCardBg = innerCardBg,
                                                innerCardBorder = innerCardBorder,
                                                textPrimary = textPrimary,
                                                studentAccent = studentAccent,
                                            )
                                            Spacer(Modifier.height(10.dp))
                                        }
                                    }
                                    AndroidVariatifQuestionType.TRUE_FALSE_MATRIX -> TrueFalseMatrixSection(
                                        question = question, rawAnswer = state.answers[question.id],
                                        onAnswerChange = { viewModel.setAnswer(question.id, it) },
                                        isDark = isDark, cardBg = cardBg, cardBorder = cardBorder,
                                        innerCardBg = innerCardBg, textPrimary = textPrimary,
                                        textSecondary = textSecondary, studentAccent = studentAccent,
                                    )
                                    AndroidVariatifQuestionType.MULTIPLE_SELECT -> MultipleSelectSection(
                                        question = question, rawAnswer = state.answers[question.id],
                                        onAnswerChange = { viewModel.setAnswer(question.id, it) },
                                        isDark = isDark, cardBg = cardBg, cardBorder = cardBorder,
                                        textPrimary = textPrimary, textSecondary = textSecondary,
                                    )
                                    AndroidVariatifQuestionType.SHORT_ANSWER -> ShortAnswerSection(
                                        question = question, rawAnswer = state.answers[question.id],
                                        onAnswerChange = { viewModel.setAnswer(question.id, it.ifBlank { null }) },
                                        cardBg = cardBg, cardBorder = cardBorder, textPrimary = textPrimary,
                                        textTertiary = textTertiary, studentAccent = studentAccent,
                                    )
                                    AndroidVariatifQuestionType.MATCHING -> MatchingSection(
                                        question = question, rawAnswer = state.answers[question.id],
                                        onAnswerChange = { viewModel.setAnswer(question.id, it) },
                                        isDark = isDark, cardBg = cardBg, cardBorder = cardBorder,
                                        innerCardBg = innerCardBg, textPrimary = textPrimary,
                                        textSecondary = textSecondary, studentAccent = studentAccent,
                                    )
                                    AndroidVariatifQuestionType.ORDERING -> OrderingSection(
                                        question = question, rawAnswer = state.answers[question.id],
                                        onAnswerChange = { viewModel.setAnswer(question.id, it) },
                                        isDark = isDark, cardBg = cardBg, cardBorder = cardBorder,
                                        textPrimary = textPrimary, textSecondary = textSecondary,
                                    )
                                    AndroidVariatifQuestionType.ESSAY -> {
                                        val text = state.answers[question.id] ?: ""
                                        OutlinedTextField(
                                            value = text,
                                            onValueChange = { viewModel.setEssayAnswer(question.id, it) },
                                            placeholder = { Text("Tulis jawaban lengkap kamu di sini...", color = textTertiary, fontSize = 13.sp) },
                                            modifier = Modifier.fillMaxWidth().height(180.dp),
                                            maxLines = 8,
                                            shape = RoundedCornerShape(18.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = cardBg,
                                                unfocusedContainerColor = cardBg,
                                                focusedBorderColor = studentAccent,
                                                unfocusedBorderColor = cardBorder,
                                                focusedTextColor = textPrimary,
                                                unfocusedTextColor = textPrimary,
                                            ),
                                        )
                                    }
                                }
                            }

                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val isWideExamPane = this.maxWidth >= 720.dp
                                if (isWideExamPane) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 20.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(0.52f)
                                                .fillMaxHeight()
                                                .verticalScroll(rememberScrollState()),
                                        ) {
                                            QuestionStemCard()
                                            Spacer(Modifier.height(16.dp))
                                        }
                                        Column(
                                            modifier = Modifier
                                                .weight(0.48f)
                                                .fillMaxHeight()
                                                .verticalScroll(rememberScrollState()),
                                        ) {
                                            AnswerInputBlock()
                                            Spacer(Modifier.height(16.dp))
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                    ) {
                                        QuestionStemCard()
                                        Spacer(Modifier.height(14.dp))
                                        AnswerInputBlock()
                                        Spacer(Modifier.height(24.dp))
                                    }
                                }
                            }
                        }
                    }

                    // ── 4. BOTTOM NAV DOCK ────────────────────────────────────
                    QuizBottomBar(
                        currentIndex = state.currentIndex,
                        isLastQuestion = state.isLastQuestion,
                        isSubmitting = state.isSubmitting,
                        submitError = state.submitError,
                        onPrevious = viewModel::previousQuestion,
                        onNext = viewModel::nextQuestion,
                        onShowConfirm = { showConfirm = true },
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        innerCardBg = innerCardBg,
                        innerCardBorder = innerCardBorder,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        studentAccent = studentAccent,
                    )
                }

                // Five-Minute Time Alert Banner Overlay
                if (state.showFiveMinuteAlert) {
                    AlertDialog(
                        onDismissRequest = viewModel::dismissFiveMinuteAlert,
                        containerColor = cardBg,
                        shape = RoundedCornerShape(20.dp),
                        title = { Text("Sisa Waktu Ujian 5 Menit", fontWeight = FontWeight.Bold, color = Color(0xFFD97706)) },
                        text = { Text("Periksa kembali jawaban dan pastikan soal yang ditandai ragu-ragu telah diperiksa sebelum waktu habis.", fontSize = 13.sp, color = textSecondary) },
                        confirmButton = {
                            Button(onClick = viewModel::dismissFiveMinuteAlert, colors = ButtonDefaults.buttonColors(containerColor = studentAccent, contentColor = Color.White)) {
                                Text("Lanjutkan", fontWeight = FontWeight.Bold)
                            }
                        },
                    )
                }

                // Modal Question Navigator Map BottomSheet
                if (showQuestionMapSheet) {
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { showQuestionMapSheet = false },
                        sheetState = sheetState,
                        containerColor = cardBg,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Peta Nomor Soal (${state.answeredCount}/${state.questions.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                                Text("${state.flaggedIds.size} Ragu", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                            }
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 52.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().height(280.dp),
                            ) {
                                itemsIndexed(state.questions) { idx, q ->
                                    val isAns = isAndroidQuestionAnswerComplete(q, state.answers[q.id])
                                    val isFlg = q.id in state.flaggedIds
                                    val isCur = idx == state.currentIndex
                                    val warnAmber = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
                                    val bg = when {
                                        isCur -> studentAccent
                                        isFlg -> warnAmber.copy(alpha = 0.16f)
                                        isAns -> if (isDark) Color(0xFF064E3B) else Color(0xFFDCFCE7)
                                        else -> innerCardBg
                                    }
                                    val fg = when {
                                        isCur -> Color.White
                                        isFlg -> warnAmber
                                        isAns -> if (isDark) Color(0xFF34D399) else Color(0xFF15803D)
                                        else -> textSecondary
                                    }
                                    Box(
                                        modifier = Modifier
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(bg)
                                            .border(1.dp, if (isCur) studentAccent else innerCardBorder, RoundedCornerShape(10.dp))
                                            .clickable {
                                                viewModel.goToQuestion(idx)
                                                showQuestionMapSheet = false
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("${idx + 1}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = fg)
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    showQuestionMapSheet = false
                                    showConfirm = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF10B981) else Color(0xFF059669), contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                            ) {
                                Text("Selesai & Kumpulkan Ujian", fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog before final submit
    if (showConfirm) {
        val unanswered = state.questions.size - state.answeredCount
        val confirmMsg = if (unanswered > 0) {
            "Kamu telah menjawab ${state.answeredCount} dari ${state.questions.size} soal. Masih ada $unanswered soal yang belum dijawab. Yakin ingin mengumpulkan sekarang?"
        } else {
            "Seluruh ${state.questions.size} soal telah terjawab. Pastikan kembali jawabanmu sebelum mengakhiri sesi ujian CBT."
        }
        SchoolOsConfirmationDialog(
            title = "Selesai & Kumpulkan Ujian?",
            message = confirmMsg,
            confirmText = "Ya, Kumpulkan",
            dismissText = "Periksa Lagi",
            icon = Icons.Outlined.CheckCircle,
            accentColor = if (unanswered > 0) Color(0xFFF59E0B) else Color(0xFF10B981),
            confirmButtonColor = if (isDark) Color(0xFF10B981) else Color(0xFF059669),
            onConfirm = {
                showConfirm = false
                viewModel.submit()
            },
            onDismiss = { showConfirm = false }
        )
    }

    if (state.submitError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearSubmitError() },
            containerColor = cardBg,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text("Gagal Mengumpulkan Ujian", color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626), fontWeight = FontWeight.Bold)
            },
            text = {
                Text(state.submitError ?: "", color = textSecondary, fontSize = 13.sp)
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearSubmitError() }) {
                    Text("Tutup", color = studentAccent, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (state.forcedTerminationNotice != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = cardBg,
            shape = RoundedCornerShape(22.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    "Sesi Ujian Ditutup",
                    color = textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    state.forcedTerminationNotice ?: "",
                    color = textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = studentAccent, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Kembali ke Daftar Ujian", fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if ((showLeaveViolationDialog || state.violationLimitLocked) && isExamLocked) {
        val isLimitReached = state.violationLimitLocked || leaveViolationCount >= state.maxViolations
        val isFinalWarning = !isLimitReached && leaveViolationCount == state.maxViolations - 1
        val alertColor = if (isLimitReached || isFinalWarning) {
            Color(0xFFEF4444)
        } else {
            Color(0xFFF59E0B)
        }
        val titleText = when {
            isLimitReached -> "Batas Pelanggaran (${leaveViolationCount}/${state.maxViolations})!"
            isFinalWarning -> "PERINGATAN TERAKHIR (${leaveViolationCount}/${state.maxViolations})!"
            else -> "Peringatan (${leaveViolationCount}/${state.maxViolations}): Dilarang Keluar!"
        }
        val bodyText = when {
            isLimitReached ->
                "Anda tercatat meninggalkan layar aplikasi sebanyak ${leaveViolationCount}/${state.maxViolations} kali. Sistem secara otomatis mengumpulkan jawaban Anda dan mengunci sesi ujian."
            isFinalWarning ->
                "Anda sudah meninggalkan layar ujian sebanyak ${leaveViolationCount} kali. Jika terjadi 1 pelanggaran lagi (${state.maxViolations}/${state.maxViolations}), ujian akan langsung dikumpulkan otomatis dan sesi Anda dikunci!"
            else ->
                "Anda terdeteksi meninggalkan layar aplikasi (${leaveViolationCount}/${state.maxViolations}). Tetap berada di dalam layar ujian hingga jawaban dikumpulkan."
        }
        AlertDialog(
            onDismissRequest = {
                if (!isLimitReached) {
                    showLeaveViolationDialog = false
                    tryEngageExamLockTask(activity)
                }
            },
            containerColor = cardBg,
            shape = RoundedCornerShape(22.dp),
            icon = {
                Icon(
                    imageVector = if (isLimitReached) Icons.Default.Lock else Icons.Default.Warning,
                    contentDescription = null,
                    tint = alertColor,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    titleText,
                    color = alertColor,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    bodyText,
                    color = textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isLimitReached) {
                            viewModel.submit()
                        } else {
                            showLeaveViolationDialog = false
                            tryEngageExamLockTask(activity)
                        }
                    },
                    enabled = !isLimitReached || !state.isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLimitReached || isFinalWarning) alertColor else studentAccent,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        when {
                            isLimitReached && state.isSubmitting -> "Mengumpulkan Jawaban..."
                            isLimitReached -> "Kirim Ulang Jawaban"
                            else -> "Saya Mengerti, Lanjutkan"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        )
    }

    com.schoolos.android.core.designsystem.XpCelebrationDialog(
        reward = xpReward,
        onDismiss = {
            viewModel.clearXpReward()
            val attempt = state.resultAttempt
            if (attempt != null) {
                onSubmitted(attempt.id, attempt.score ?: 0, attempt.totalPoints)
            }
        },
    )
}

@Composable
private fun QuizTopBar(
    currentIndex: Int,
    totalQuestions: Int,
    progress: Float,
    answeredCount: Int,
    remainingSeconds: Long?,
    isExamLocked: Boolean,
    leaveViolationCount: Int,
    onOpenQuestionMap: () -> Unit,
    onClose: () -> Unit,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    innerCardBg: Color,
    innerCardBorder: Color,
    textPrimary: Color,
    textSecondary: Color,
    studentAccent: Color,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "progressAnim",
    )
    val lockAmber = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val timerColor = when {
        remainingSeconds == null -> if (isExamLocked) lockAmber else studentAccent
        remainingSeconds <= 60L -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
        remainingSeconds <= 300L -> lockAmber
        else -> studentAccent
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardBg)
            .statusBarsPadding()
            .border(width = 1.dp, color = cardBorder, shape = RoundedCornerShape(0.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (isExamLocked) Icons.Default.Lock else Icons.Default.Close,
                    contentDescription = if (isExamLocked) "Ujian Terkunci" else "Keluar",
                    tint = if (isExamLocked) lockAmber else textSecondary,
                    modifier = Modifier.size(19.dp),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenQuestionMap)
                    .padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Soal ${currentIndex + 1} / $totalQuestions",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                    )
                    Icon(Icons.Rounded.GridView, contentDescription = "Peta Soal", tint = studentAccent, modifier = Modifier.size(15.dp))
                }
                Text(
                    text = "$answeredCount terjawab • Ketuk Peta Soal",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = studentAccent,
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = timerColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, timerColor.copy(alpha = 0.45f)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = if (remainingSeconds != null) Icons.Rounded.Timer else Icons.Default.Lock,
                        contentDescription = null,
                        tint = timerColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (remainingSeconds != null) formatDigitalTimer(remainingSeconds)
                        else if (isExamLocked) "TERKUNCI" else "CBT",
                        fontSize = 11.5.sp,
                        color = timerColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        if (isExamLocked) {
            val bannerTint = if (leaveViolationCount >= 2) {
                if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
            } else {
                lockAmber
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(bannerTint.copy(alpha = 0.12f))
                    .border(0.5.dp, bannerTint.copy(alpha = 0.40f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = if (leaveViolationCount > 0) {
                        "Dilarang keluar aplikasi • Peringatan keluar: ${leaveViolationCount}/3"
                    } else {
                        "Mode Anti-Keluar Aktif • Maks. 3x pelanggaran sebelum dikumpulkan otomatis"
                    },
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = bannerTint,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Progress bar track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(innerCardBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(studentAccent)
            )
        }
    }
}

@Composable
private fun ModernAnswerBubble(
    label: String,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    innerCardBg: Color,
    innerCardBorder: Color,
    textPrimary: Color,
    studentAccent: Color,
) {
    val targetBg = if (isSelected) {
        if (isDark) studentAccent.copy(alpha = 0.18f) else studentAccent.copy(alpha = 0.12f)
    } else {
        cardBg
    }

    val targetBorder = if (isSelected) {
        studentAccent
    } else {
        cardBorder
    }

    val targetTextColor = if (isSelected) {
        studentAccent
    } else {
        textPrimary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = targetBg,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, targetBorder),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Letter badge circle
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) studentAccent else innerCardBg)
                    .border(1.dp, if (isSelected) studentAccent else innerCardBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = if (isSelected) Color.White else targetTextColor,
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = targetTextColor,
                lineHeight = 20.sp,
                modifier = Modifier.weight(1f),
            )

            if (isSelected) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(studentAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizBottomBar(
    currentIndex: Int,
    isLastQuestion: Boolean,
    isSubmitting: Boolean,
    submitError: String?,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShowConfirm: () -> Unit,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    innerCardBg: Color,
    innerCardBorder: Color,
    textPrimary: Color,
    textSecondary: Color,
    studentAccent: Color,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = cardBorder, shape = RoundedCornerShape(0.dp)),
        color = cardBg,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (submitError != null) {
                Text(
                    text = submitError,
                    color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Previous Button
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = currentIndex > 0, onClick = onPrevious),
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentIndex > 0) innerCardBg else innerCardBg.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, innerCardBorder),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Sebelumnya",
                            tint = if (currentIndex > 0) textPrimary else textSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Sebelumnya",
                            fontWeight = FontWeight.SemiBold,
                            color = if (currentIndex > 0) textPrimary else textSecondary.copy(alpha = 0.4f),
                            fontSize = 13.sp
                        )
                    }
                }

                // Next or Submit Button
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isSubmitting) {
                            if (isLastQuestion) onShowConfirm() else onNext()
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isLastQuestion) (if (isDark) Color(0xFF10B981) else Color(0xFF059669)) else studentAccent,
                    shadowElevation = 0.dp,
                ) {
                    if (isSubmitting) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isLastQuestion) "Kumpulkan" else "Berikutnya",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = if (isLastQuestion) Icons.AutoMirrored.Filled.Send else Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
