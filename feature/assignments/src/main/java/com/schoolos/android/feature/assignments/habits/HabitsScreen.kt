package com.schoolos.android.feature.assignments.habits

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schoolos.android.core.designsystem.*
import com.schoolos.android.domain.model.CanonicalHabit
import com.schoolos.android.domain.model.CanonicalHabitsList
import com.schoolos.android.domain.model.HabitEntry
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private data class HabitVisualConfig(
    val icon: ImageVector,
    val timeBadge: String,
)

private val habitVisuals = mapOf(
    "bangun_pagi" to HabitVisualConfig(
        icon = Icons.Outlined.WbSunny,
        timeBadge = "Sebelum Subuh",
    ),
    "beribadah" to HabitVisualConfig(
        icon = Icons.Outlined.FavoriteBorder,
        timeBadge = "Tepat Waktu",
    ),
    "berolahraga" to HabitVisualConfig(
        icon = Icons.Outlined.MonitorHeart,
        timeBadge = "15–30 Menit",
    ),
    "makan_sehat" to HabitVisualConfig(
        icon = Icons.Outlined.Restaurant,
        timeBadge = "Sayur, Buah & Air",
    ),
    "gemar_belajar" to HabitVisualConfig(
        icon = Icons.Outlined.MenuBook,
        timeBadge = "Membaca & Eksplorasi",
    ),
    "bermasyarakat" to HabitVisualConfig(
        icon = Icons.Outlined.Group,
        timeBadge = "Bantu Ortu & Sesama",
    ),
    "tidur_tepat_waktu" to HabitVisualConfig(
        icon = Icons.Outlined.Bedtime,
        timeBadge = "Sebelum 21.30 WIB",
    ),
)

private data class DayHabitStat(
    val dayLabelIndo: String,
    val dayFullIndo: String,
    val date: LocalDate,
    val completedCount: Int,
    val complianceRate: Float,
    val isToday: Boolean,
    val isPeak: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onBack: (() -> Unit)? = null,
    onNavigateToAssignments: () -> Unit,
    viewModel: HabitsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isDark = LocalIsDarkTheme.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var selectedMainTab by remember { mutableIntStateOf(0) } // 0: Jurnal, 1: Rekap, 2: Riwayat
    var selectedWeekOffset by remember { mutableIntStateOf(0) } // 0 = Minggu ini, -1 = Minggu lalu, etc.
    var selectedPeriodFilter by remember { mutableStateOf("Mingguan") }

    LaunchedEffect(state.successSnackbar) {
        state.successSnackbar?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSnackbar()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.dismissSnackbar()
        }
    }

    val screenBg = CosmicBlack
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerBg = if (isDark) Color(0xFF16171C) else Color(0xFFF8FAFC)
    val innerBorder = if (isDark) Color(0xFF24262E) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val roleAccent = when {
        state.isParent -> ParentNeon
        state.isTeacher -> TeacherNeon
        else -> StudentNeon
    }
    val successColor = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    val idLocale = remember { Locale.Builder().setLanguage("id").setRegion("ID").build() }
    val todayDate = remember { LocalDate.now() }
    val targetMonday = remember(todayDate, selectedWeekOffset) {
        todayDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(selectedWeekOffset.toLong())
    }
    val targetSunday = remember(targetMonday) { targetMonday.plusDays(6) }
    val weekRangeSubtitle = remember(targetMonday, targetSunday, selectedWeekOffset) {
        val fmt = DateTimeFormatter.ofPattern("d MMM", idLocale)
        if (selectedWeekOffset == 0) {
            "Jelajahi aktivitas · ${targetMonday.format(fmt)} – ${targetSunday.format(fmt)}"
        } else {
            "${targetMonday.format(fmt)} – ${targetSunday.format(fmt)} ${targetSunday.year}"
        }
    }
    val weekHeadingLabel = when (selectedWeekOffset) {
        0 -> "Minggu ini"
        -1 -> "Minggu lalu"
        else -> "${-selectedWeekOffset} minggu lalu"
    }

    val weeklyStats = remember(state.weeklyHistory, state.completedCount, todayDate, targetMonday) {
        calculateWeeklyTrend(
            weeklyHistory = state.weeklyHistory,
            targetMonday = targetMonday,
            todayDate = todayDate,
            todayCompletedCount = state.completedCount,
        )
    }
    val peakStat = weeklyStats.find { it.isPeak && it.completedCount > 0 }

    val pendingCount = (7 - state.completedCount).coerceAtLeast(0)
    val weekHistoryEntries = remember(state.weeklyHistory, targetMonday, targetSunday, selectedPeriodFilter) {
        when (selectedPeriodFilter) {
            "Bulanan" -> {
                val monthStart = todayDate.minusDays(29)
                state.weeklyHistory.filter { entry ->
                    runCatching { LocalDate.parse(entry.entryDate) }.getOrNull()?.let { !it.isBefore(monthStart) } ?: true
                }
            }
            "Semua" -> state.weeklyHistory
            else -> state.weeklyHistory.filter { entry ->
                runCatching { LocalDate.parse(entry.entryDate) }.getOrNull()?.let {
                    !it.isBefore(targetMonday) && !it.isAfter(targetSunday)
                } ?: false
            }
        }
    }

    Scaffold(
        containerColor = screenBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        PullRefreshContainer(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            includeStatusBarPadding = true,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (state.isLoading) {
                LoadingState()
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // ── 1. EDITORIAL HEADER ───────────────────────────────────
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (onBack != null) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Kembali",
                                            tint = textPrimary,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable(onClick = onBack),
                                        )
                                        Spacer(Modifier.width(2.dp))
                                    }
                                    Text(
                                        text = if (state.isParent) "G7KAIH / PANTAUAN ANANDA" else "G7KAIH / JURNAL SISWA",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp,
                                        color = roleAccent,
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(cardBg)
                                        .border(1.dp, cardBorder, CircleShape)
                                        .clickable { selectedMainTab = 2 },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Riwayat Jurnal",
                                        tint = roleAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            Text(
                                text = "Kebiasaan kecil.\nKarakter hebat.",
                                fontSize = 26.sp,
                                lineHeight = 31.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp,
                                color = textPrimary,
                            )

                            Text(
                                text = if (state.isParent) "Pemantauan Pembiasaan Karakter ${state.childName}" else "7 Kebiasaan Anak Indonesia Hebat",
                                fontSize = 13.sp,
                                color = textSecondary,
                            )
                        }
                    }

                    // ── 2. CLEAN UNDERLINE TABS (Jurnal | Rekap | Riwayat) ─────
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                listOf("Jurnal", "Rekap", "Riwayat").forEachIndexed { idx, label ->
                                    val isSelected = selectedMainTab == idx
                                    Column(
                                        modifier = Modifier
                                            .clickable { selectedMainTab = idx }
                                            .padding(horizontal = 4.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) roleAccent else textSecondary,
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(42.dp)
                                                .height(2.5.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(if (isSelected) roleAccent else Color.Transparent),
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
                        }
                    }

                    // ── TAB CONTENT SWITCHER ──────────────────────────────────
                    if (selectedMainTab == 0 || selectedMainTab == 1) {
                        // Week Navigator + Filter Chips
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(roleAccent.copy(alpha = if (isDark) 0.14f else 0.10f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarToday,
                                                contentDescription = null,
                                                tint = roleAccent,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = weekHeadingLabel,
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textPrimary,
                                            )
                                            Text(
                                                text = weekRangeSubtitle,
                                                fontSize = 11.5.sp,
                                                color = textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = { selectedWeekOffset -= 1 },
                                            shape = RoundedCornerShape(10.dp),
                                            color = cardBg,
                                            border = BorderStroke(1.dp, cardBorder),
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                    contentDescription = "Minggu Sebelumnya",
                                                    tint = textPrimary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = { if (selectedWeekOffset < 0) selectedWeekOffset += 1 },
                                            enabled = selectedWeekOffset < 0,
                                            shape = RoundedCornerShape(10.dp),
                                            color = cardBg,
                                            border = BorderStroke(1.dp, cardBorder),
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = "Minggu Berikutnya",
                                                    tint = if (selectedWeekOffset < 0) textPrimary else textSecondary.copy(alpha = 0.4f),
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Mingguan", "Bulanan", "Semua").forEach { chip ->
                                        val isSelected = selectedPeriodFilter == chip
                                        Surface(
                                            onClick = { selectedPeriodFilter = chip },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) roleAccent else cardBg,
                                            border = BorderStroke(1.dp, if (isSelected) roleAccent else cardBorder),
                                        ) {
                                            Text(
                                                text = chip,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else textSecondary,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (selectedMainTab == 0) {
                        // ── TODAY SUMMARY + CTA BUTTON ────────────────────────
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cardBg,
                                border = BorderStroke(1.dp, cardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Text(
                                        text = if (state.selectedDate == todayDate.toString()) "HARI INI" else "TANGGAL ${state.selectedDate}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                        color = textSecondary,
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "${state.completedCount}",
                                                fontSize = 30.sp,
                                                fontWeight = FontWeight.Black,
                                                color = textPrimary,
                                            )
                                            Text(
                                                text = "Selesai",
                                                fontSize = 13.sp,
                                                color = textSecondary,
                                                modifier = Modifier.padding(bottom = 4.dp),
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "$pendingCount",
                                                fontSize = 30.sp,
                                                fontWeight = FontWeight.Black,
                                                color = textPrimary,
                                            )
                                            Text(
                                                text = "Belum diisi",
                                                fontSize = 13.sp,
                                                color = textSecondary,
                                                modifier = Modifier.padding(bottom = 4.dp),
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (state.isParent) {
                                                viewModel.openParentVerifyDialog()
                                            } else {
                                                val targetHabit = CanonicalHabitsList.items.firstOrNull {
                                                    !(state.habitChecks[it.key] ?: false)
                                                } ?: CanonicalHabitsList.items.first()
                                                if (state.expandedNoteKey != targetHabit.key) {
                                                    viewModel.toggleNoteExpanded(targetHabit.key)
                                                }
                                                coroutineScope.launch {
                                                    listState.animateScrollToItem(4)
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = roleAccent,
                                            contentColor = Color.White,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Icon(
                                            imageVector = if (state.isParent) Icons.Default.Verified else Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = when {
                                                state.isParent && state.verificationStatus == "PARENT_VERIFIED" -> "Perbarui verifikasi jurnal"
                                                state.isParent -> "Verifikasi jurnal ananda"
                                                state.completedCount >= 7 -> "Perbarui jurnal hari ini"
                                                else -> "Isi jurnal hari ini"
                                            },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Parent Feedback Card when available
                        if (!state.parentFeedback.isNullOrBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, ParentNeon.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(ParentNeon.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.RateReview,
                                                contentDescription = null,
                                                tint = ParentNeon,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = "Apresiasi Orang Tua",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ParentNeon,
                                            )
                                            Text(
                                                text = "\"${state.parentFeedback}\"",
                                                fontSize = 12.sp,
                                                color = textPrimary,
                                                lineHeight = 17.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ── PROGRES KEBIASAAN HEADER ──────────────────────────
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Progres kebiasaan",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary,
                                )
                                Text(
                                    text = if (selectedPeriodFilter == "Mingguan") weekHeadingLabel else selectedPeriodFilter,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = roleAccent,
                                )
                            }
                        }

                        // ── ALL 7 HABIT PROGRESS CARDS ────────────────────────
                        itemsIndexed(CanonicalHabitsList.items, key = { _, h -> h.key }) { _, habit ->
                            val isChecked = state.habitChecks[habit.key] ?: false
                            val note = state.habitNotes[habit.key] ?: ""
                            val isExpanded = state.expandedNoteKey == habit.key
                            val weeklyFrequency = remember(weekHistoryEntries, isChecked, selectedWeekOffset, selectedPeriodFilter) {
                                calculateHabitFrequency(
                                    habitKey = habit.key,
                                    historyEntries = weekHistoryEntries,
                                    includeLiveToday = selectedWeekOffset == 0,
                                    isCheckedToday = isChecked,
                                )
                            }

                            HabitEditorialProgressCard(
                                habit = habit,
                                isChecked = isChecked,
                                weeklyFrequency = weeklyFrequency,
                                note = note,
                                isExpanded = isExpanded,
                                isParent = state.isParent,
                                isSaving = state.isSaving,
                                accentColor = roleAccent,
                                successColor = successColor,
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                innerBg = innerBg,
                                innerBorder = innerBorder,
                                isDark = isDark,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                onToggleCheck = {
                                    if (!state.isParent) viewModel.toggleHabitAndSave(habit.key)
                                },
                                onToggleExpand = { viewModel.toggleNoteExpanded(habit.key) },
                                onSaveTaskNote = { inputNote -> viewModel.saveHabitTask(habit.key, inputNote) },
                            )
                        }

                        // ── TREN PEMBIASAAN CARD ──────────────────────────────
                        item {
                            EditorialTrendCard(
                                peakStat = peakStat,
                                weeklyStats = weeklyStats,
                                stateComplianceRate = state.complianceRate,
                                streakDays = state.streakDays,
                                accentColor = roleAccent,
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                innerBg = innerBg,
                                innerBorder = innerBorder,
                                isDark = isDark,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                            )
                        }

                        // ── MINGGU SEBELUMNYA SECTION ─────────────────────────
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Minggu sebelumnya",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = textPrimary,
                                    )
                                    Text(
                                        text = "Semua riwayat",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = roleAccent,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedMainTab = 2 }
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, cardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column {
                                        listOf(-1 to "Minggu lalu", -2 to "2 minggu lalu").forEachIndexed { idx, (offset, label) ->
                                            val wStart = todayDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(offset.toLong())
                                            val wEnd = wStart.plusDays(6)
                                            val wEntries = state.weeklyHistory.filter { e ->
                                                runCatching { LocalDate.parse(e.entryDate) }.getOrNull()?.let { !it.isBefore(wStart) && !it.isAfter(wEnd) } ?: false
                                            }
                                            val subLabel = if (wEntries.isNotEmpty()) {
                                                "${wEntries.size} hari tercatat"
                                            } else {
                                                "${wStart.format(DateTimeFormatter.ofPattern("d MMM", idLocale))} – ${wEnd.format(DateTimeFormatter.ofPattern("d MMM", idLocale))}"
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        selectedWeekOffset = offset
                                                        selectedPeriodFilter = "Mingguan"
                                                        coroutineScope.launch { listState.animateScrollToItem(2) }
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.History,
                                                        contentDescription = null,
                                                        tint = textSecondary,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                    Column {
                                                        Text(
                                                            text = label,
                                                            fontSize = 13.5.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = textPrimary,
                                                        )
                                                        Text(
                                                            text = subLabel,
                                                            fontSize = 11.sp,
                                                            color = textSecondary,
                                                        )
                                                    }
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "Lihat jurnal",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = roleAccent,
                                                    )
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                        contentDescription = null,
                                                        tint = roleAccent,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                            if (idx == 0) {
                                                HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (selectedMainTab == 1) {
                        // ── REKAP TAB ─────────────────────────────────────────
                        item {
                            EditorialTrendCard(
                                peakStat = peakStat,
                                weeklyStats = weeklyStats,
                                stateComplianceRate = state.complianceRate,
                                streakDays = state.streakDays,
                                accentColor = roleAccent,
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                innerBg = innerBg,
                                innerBorder = innerBorder,
                                isDark = isDark,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                            )
                        }

                        item {
                            val periodTargetDays = when (selectedPeriodFilter) {
                                "Bulanan" -> 30
                                "Semua" -> maxOf(weekHistoryEntries.size + if (selectedWeekOffset == 0 && state.completedCount > 0) 1 else 0, 7)
                                else -> 7
                            }
                            val periodSubtitle = when (selectedPeriodFilter) {
                                "Bulanan" -> "Akumulasi 30 hari terakhir"
                                "Semua" -> "Akumulasi seluruh riwayat tercatat ($periodTargetDays hari)"
                                else -> "$weekHeadingLabel · Target 7 hari per pilar"
                            }
                            val habitFreqPairs = CanonicalHabitsList.items.map { habit ->
                                val isChecked = state.habitChecks[habit.key] ?: false
                                val freq = calculateHabitFrequency(
                                    habitKey = habit.key,
                                    historyEntries = weekHistoryEntries,
                                    includeLiveToday = selectedWeekOffset == 0,
                                    isCheckedToday = isChecked,
                                    todayDateStr = todayDate.toString(),
                                    maxDays = periodTargetDays,
                                )
                                habit to freq
                            }
                            val totalAchieved = habitFreqPairs.sumOf { it.second }
                            val totalPossible = (periodTargetDays * CanonicalHabitsList.items.size).coerceAtLeast(1)
                            val overallPillarPct = ((totalAchieved.toFloat() / totalPossible.toFloat()) * 100f).toInt().coerceIn(0, 100)
                            val trackBg = if (isDark) Color(0xFF23252E) else Color(0xFFE2E8F0)

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = cardBg,
                                border = BorderStroke(1.dp, cardBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = "Rekap Capaian 7 Pilar",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = textPrimary,
                                            )
                                            Text(
                                                text = periodSubtitle,
                                                fontSize = 11.5.sp,
                                                color = textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = (if (overallPillarPct >= 75) successColor else roleAccent).copy(alpha = if (isDark) 0.16f else 0.10f),
                                            border = BorderStroke(
                                                width = 1.dp,
                                                color = (if (overallPillarPct >= 75) successColor else roleAccent).copy(alpha = 0.25f),
                                            ),
                                        ) {
                                            Text(
                                                text = "$overallPillarPct% Tercapai",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (overallPillarPct >= 75) successColor else roleAccent,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        habitFreqPairs.forEachIndexed { idx, (habit, freq) ->
                                            val visual = habitVisuals[habit.key] ?: HabitVisualConfig(
                                                icon = Icons.Outlined.StarOutline,
                                                timeBadge = "Harian",
                                            )
                                            val pct = ((freq.toFloat() / periodTargetDays.toFloat()) * 100f).toInt().coerceIn(0, 100)
                                            val progress = (freq.toFloat() / periodTargetDays.toFloat()).coerceIn(0f, 1f)
                                            val barTint = if (pct >= 80) successColor else roleAccent

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(innerBg)
                                                    .border(1.dp, innerBorder, RoundedCornerShape(14.dp))
                                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(RoundedCornerShape(11.dp))
                                                        .background(barTint.copy(alpha = if (isDark) 0.16f else 0.10f)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = visual.icon,
                                                        contentDescription = null,
                                                        tint = barTint,
                                                        modifier = Modifier.size(19.dp),
                                                    )
                                                }

                                                Spacer(Modifier.width(12.dp))

                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Text(
                                                            text = habit.title,
                                                            fontSize = 13.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = textPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f),
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(
                                                            text = "$freq/$periodTargetDays hari",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = barTint,
                                                        )
                                                    }

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    ) {
                                                        if (periodTargetDays == 7) {
                                                            Row(
                                                                modifier = Modifier.weight(1f),
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            ) {
                                                                for (seg in 1..7) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .weight(1f)
                                                                            .height(5.dp)
                                                                            .clip(RoundedCornerShape(3.dp))
                                                                            .background(if (seg <= freq) barTint else trackBg),
                                                                    )
                                                                }
                                                            }
                                                        } else {
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(5.dp)
                                                                    .clip(RoundedCornerShape(3.dp))
                                                                    .background(trackBg),
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth(progress)
                                                                        .fillMaxHeight()
                                                                        .clip(RoundedCornerShape(3.dp))
                                                                        .background(barTint),
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = "$pct%",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = textSecondary,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // ── RIWAYAT TAB ───────────────────────────────────────
                        val sortedHistory = state.weeklyHistory.sortedByDescending { it.entryDate }
                        if (sortedHistory.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, cardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = roleAccent,
                                            modifier = Modifier.size(30.dp),
                                        )
                                        Text(
                                            text = "Belum Ada Riwayat Jurnal",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary,
                                        )
                                        Text(
                                            text = "Isi jurnal pembiasaan harian di tab Jurnal untuk melihat catatan historis.",
                                            fontSize = 12.sp,
                                            color = textSecondary,
                                        )
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(sortedHistory, key = { _, e -> e.id.ifBlank { e.entryDate } }) { _, entry ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectDate(entry.entryDate)
                                            selectedMainTab = 0
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = entry.entryDate,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textPrimary,
                                            )
                                            Text(
                                                text = "${entry.completedCount}/7 kebiasaan · ${entry.complianceRate.toInt()}% tercapai",
                                                fontSize = 11.5.sp,
                                                color = textSecondary,
                                            )
                                        }
                                        Text(
                                            text = "Buka ->",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = roleAccent,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.showParentVerifyDialog) {
                ParentVerificationDialog(
                    state = state,
                    onDismiss = viewModel::closeParentVerifyDialog,
                    onFeedbackChange = viewModel::setParentFeedbackInput,
                    onSubmit = viewModel::submitParentVerification,
                )
            }
        }
    }
}

@Composable
private fun HabitEditorialProgressCard(
    habit: CanonicalHabit,
    isChecked: Boolean,
    weeklyFrequency: Int,
    note: String,
    isExpanded: Boolean,
    isParent: Boolean,
    isSaving: Boolean,
    accentColor: Color,
    successColor: Color,
    cardBg: Color,
    cardBorder: Color,
    innerBg: Color,
    innerBorder: Color,
    isDark: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    onToggleCheck: () -> Unit,
    onToggleExpand: () -> Unit,
    onSaveTaskNote: (String) -> Unit,
) {
    val visual = habitVisuals[habit.key] ?: HabitVisualConfig(
        icon = Icons.Outlined.StarOutline,
        timeBadge = "Harian",
    )
    val trackBg = if (isDark) Color(0xFF23252E) else Color(0xFFE2E8F0)
    var currentNoteInput by remember(note) { mutableStateOf(note) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (isChecked) 1.2.dp else 1.dp,
            color = if (isChecked) accentColor.copy(alpha = 0.45f) else cardBorder,
        ),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Soft-tinted Icon Squircle
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = if (isDark) 0.14f else 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(Modifier.width(12.dp))

                // Title + Hint + 7-Segment Horizontal Bar
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = habit.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = visual.timeBadge,
                        fontSize = 11.5.sp,
                        color = textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        for (seg in 1..7) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (seg <= weeklyFrequency) accentColor else trackBg),
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Right counter + Quick Check Circle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$weeklyFrequency/7",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                        )
                        Text(
                            text = "hari",
                            fontSize = 10.5.sp,
                            color = textSecondary,
                        )
                    }

                    if (!isParent) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(if (isChecked) successColor else Color.Transparent)
                                .border(
                                    width = if (isChecked) 0.dp else 1.5.dp,
                                    color = if (isChecked) Color.Transparent else innerBorder,
                                    shape = CircleShape,
                                )
                                .clickable(onClick = onToggleCheck),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isChecked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Tandai Selesai",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Expandable Inline Journal Editor
            AnimatedVisibility(
                visible = isExpanded || note.isNotBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HorizontalDivider(color = innerBorder, thickness = 0.8.dp)
                    Text(
                        text = habit.description,
                        fontSize = 11.5.sp,
                        color = textSecondary,
                        lineHeight = 16.sp,
                    )

                    if (!isParent) {
                        OutlinedTextField(
                            value = currentNoteInput,
                            onValueChange = { currentNoteInput = it },
                            placeholder = {
                                Text(
                                    text = "Catatan jurnal: ${habit.exampleNote}",
                                    fontSize = 11.5.sp,
                                    color = textSecondary,
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = textPrimary),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = cardBorder,
                            ),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isChecked) "✓ Status: Sudah dilaksanakan" else "○ Status: Belum selesai",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isChecked) successColor else Color(0xFFD97706),
                            )

                            Button(
                                onClick = { onSaveTaskNote(currentNoteInput) },
                                enabled = !isSaving,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Simpan Jurnal",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    } else if (note.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = innerBg,
                            border = BorderStroke(1.dp, innerBorder),
                        ) {
                            Text(
                                text = "Catatan Ananda: \"$note\"",
                                fontSize = 11.5.sp,
                                color = textPrimary,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialTrendCard(
    peakStat: DayHabitStat?,
    weeklyStats: List<DayHabitStat>,
    stateComplianceRate: Double,
    streakDays: Int,
    accentColor: Color,
    cardBg: Color,
    cardBorder: Color,
    innerBg: Color,
    innerBorder: Color,
    isDark: Boolean,
    textPrimary: Color,
    textSecondary: Color,
) {
    val peakRate = when {
        peakStat != null && peakStat.complianceRate > 0f -> (peakStat.complianceRate * 100).toInt()
        stateComplianceRate > 0.0 -> stateComplianceRate.toInt()
        else -> 0
    }
    val trendHeadline = when {
        peakStat != null && peakStat.completedCount > 0 -> "Tertinggi hari ${peakStat.dayFullIndo}"
        peakRate > 0 -> "Kepatuhan hari ini"
        else -> "Belum ada aktivitas minggu ini"
    }
    val trackColor = if (isDark) Color(0xFF23252E) else Color(0xFFE2E8F0)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tren pembiasaan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                )
                Icon(
                    imageVector = Icons.Outlined.ShowChart,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "$peakRate%",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = trendHeadline,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                    )
                    Text(
                        text = "Streak: $streakDays hari",
                        fontSize = 11.5.sp,
                        color = textSecondary,
                    )
                }
            }

            // 7-day horizontal bar indicators + day names
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                weeklyStats.forEach { stat ->
                    val isHighlight = stat.isPeak || stat.isToday || stat.completedCount > 0
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    when {
                                        stat.isPeak && stat.completedCount > 0 -> accentColor
                                        stat.completedCount > 0 -> accentColor.copy(alpha = 0.65f)
                                        stat.isToday -> accentColor.copy(alpha = 0.35f)
                                        else -> trackColor
                                    }
                                ),
                        )
                        Text(
                            text = stat.dayLabelIndo,
                            fontSize = 11.sp,
                            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
                            color = if (stat.isPeak || stat.isToday) accentColor else textSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentVerificationDialog(
    state: HabitsUiState,
    onDismiss: () -> Unit,
    onFeedbackChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Verifikasi Karakter Ananda",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Berikan apresiasi dan konfirmasi pembiasaan 7 karakter ananda hari ini (${state.completedCount}/7 Selesai).",
                    fontSize = 12.sp,
                    color = if (isDark) TextSecondary else Color(0xFF64748B),
                )

                OutlinedTextField(
                    value = state.parentFeedbackInput,
                    onValueChange = onFeedbackChange,
                    placeholder = {
                        Text(
                            text = "Contoh: Alhamdulillah ananda konsisten bangun pagi dan beribadah dengan tertib.",
                            fontSize = 12.sp,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = ParentNeon),
            ) {
                Text("Simpan Verifikasi", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextTertiary)
            }
        },
    )
}

private fun calculateWeeklyTrend(
    weeklyHistory: List<HabitEntry>,
    targetMonday: LocalDate,
    todayDate: LocalDate,
    todayCompletedCount: Int,
): List<DayHabitStat> {
    val dayNamesId = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val dayFullId = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

    val stats = (0..6).map { offset ->
        val date = targetMonday.plusDays(offset.toLong())
        val dateStr = date.toString()
        val entry = weeklyHistory.find { it.entryDate == dateStr }
        val isToday = date == todayDate
        val count = if (isToday) todayCompletedCount else (entry?.completedCount ?: 0)
        val rate = if (isToday) {
            (todayCompletedCount.toFloat() / 7f)
        } else {
            (entry?.complianceRate?.toFloat() ?: (count.toFloat() / 7f * 100f)) / 100f
        }

        DayHabitStat(
            dayLabelIndo = dayNamesId[offset],
            dayFullIndo = dayFullId[offset],
            date = date,
            completedCount = count,
            complianceRate = rate.coerceIn(0f, 1f),
            isToday = isToday,
            isPeak = false,
        )
    }

    val maxCount = stats.maxOfOrNull { it.completedCount } ?: 0
    val peakIndex = if (maxCount > 0) stats.indexOfFirst { it.completedCount == maxCount } else -1
    return stats.mapIndexed { idx, s -> s.copy(isPeak = (peakIndex != -1 && idx == peakIndex)) }
}

private fun calculateHabitFrequency(
    habitKey: String,
    historyEntries: List<HabitEntry>,
    includeLiveToday: Boolean,
    isCheckedToday: Boolean,
    todayDateStr: String? = null,
    maxDays: Int = 7,
): Int {
    val pastCompletedDays = historyEntries.count { it.habits[habitKey] == true }
    val todayAlreadyTrue = todayDateStr != null && historyEntries.any { it.entryDate == todayDateStr && it.habits[habitKey] == true }
    val effectiveDays = if (includeLiveToday && isCheckedToday && !todayAlreadyTrue) {
        pastCompletedDays + 1
    } else {
        pastCompletedDays
    }
    return effectiveDays.coerceIn(0, maxDays.coerceAtLeast(1))
}
