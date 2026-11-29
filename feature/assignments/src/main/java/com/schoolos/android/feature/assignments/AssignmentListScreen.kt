package com.schoolos.android.feature.assignments

import com.schoolos.android.core.R as CoreR
import androidx.compose.ui.res.painterResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.designsystem.*
import com.schoolos.android.domain.model.Assignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentListScreen(
    onBack: (() -> Unit)? = null,
    onAssignmentClick: (String) -> Unit = {},
    onCreateAssignment: () -> Unit = {},
    onCreateQuiz: () -> Unit = {},
    subjectId: String = "",
    className: String? = null,
    viewModel: AssignmentListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableStateOf("Semua") }
    var speedDialExpanded by remember { mutableStateOf(false) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    val isDark = LocalIsDarkTheme.current

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isParent  = com.schoolos.android.core.auth.isParentRole(state.userRole)
    val isPrincipal = com.schoolos.android.core.auth.isPrincipalRole(state.userRole)
    val isTeacher = com.schoolos.android.core.auth.isTeacherRole(state.userRole) || isPrincipal
    val activeGameMissions = remember(state.active, state.dueSoon) {
        (state.dueSoon + state.active).filter { it.hasAnyGame }
    }
    val hasGameMissions = !isTeacher && activeGameMissions.isNotEmpty()

    androidx.compose.runtime.LaunchedEffect(hasGameMissions) {
        if (!hasGameMissions && selectedTab == "Misi Game") {
            selectedTab = "Semua"
        }
    }

    val tabCounts = if (isTeacher) {
        mapOf(
            "Semua" to (state.active.size + state.dueSoon.size + state.scheduled.size + state.completed.size),
            "Terjadwal" to state.scheduled.size,
            "Aktif" to state.active.size,
            "Perlu Dinilai" to state.dueSoon.size,
            "Berakhir" to state.completed.size
        )
    } else {
        val uncompletedAll = state.active + state.dueSoon
        val openActiveCount = uncompletedAll.count { !it.isExpiredOrClosed }
        buildMap {
            put("Semua", uncompletedAll.size + state.completed.size)
            if (hasGameMissions) put("Misi Game", activeGameMissions.size)
            put("Aktif", openActiveCount)
            put("Selesai", state.completed.size)
            put("Belum", uncompletedAll.size)
            put("Segera", state.dueSoon.size)
        }
    }

    Scaffold(
        containerColor = CosmicBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ExecutiveTopBar(
                title = if (subjectId.isNotBlank()) "Tugas • $subjectId"
                    else if (isPrincipal) "Pemantauan Tugas Sekolah"
                    else if (isTeacher) "Tugas & Evaluasi"
                    else "Daftar Tugas",
                subtitle = if (subjectId.isNotBlank()) "Mata Pelajaran Aktif"
                    else if (isPrincipal) "Rekapitulasi penugasan seluruh guru & rombel"
                    else if (isTeacher) "Kelola penugasan siswa"
                    else "PR & latihan mandiri",
                onBack = onBack,
                actions = {
                    val searchBtnBg = if (isSearchExpanded) {
                        if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
                    } else {
                        if (isDark) Color(0xFF18181B) else Color.White
                    }
                    val searchBtnBorder = if (isSearchExpanded) {
                        searchBtnBg
                    } else {
                        if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
                    }
                    val searchIconTint = if (isSearchExpanded) Color.White else if (isDark) Color(0xFFE4E4E7) else Color(0xFF334155)
                    Surface(
                        onClick = {
                            if (isSearchExpanded && state.searchQuery.isNotEmpty()) {
                                viewModel.onSearchQueryChanged("")
                            }
                            isSearchExpanded = !isSearchExpanded
                        },
                        shape = CircleShape,
                        color = searchBtnBg,
                        border = BorderStroke(1.dp, searchBtnBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (isSearchExpanded) "Tutup pencarian" else "Cari tugas",
                                tint = searchIconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isTeacher) {
                val isDark = LocalIsDarkTheme.current
                val speedDialCardBg = if (isDark) Color(0xFF141416) else Color.White
                val speedDialBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
                val primaryColor = if (isDark) Color(0xFF059669) else Color(0xFF10B981)
                val primaryBorder = if (isDark) Color(0xFF34D399).copy(alpha = 0.35f) else Color(0xFF059669).copy(alpha = 0.20f)
                val rotation by animateFloatAsState(
                    targetValue = if (speedDialExpanded) 135f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "fabRotation"
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.navigationBarsPadding().padding(bottom = 8.dp)
                ) {
                    AnimatedVisibility(
                        visible = speedDialExpanded,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 2 },
                        exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 2 },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    speedDialExpanded = false
                                    onCreateAssignment()
                                }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = speedDialCardBg,
                                border = BorderStroke(1.dp, speedDialBorder),
                                shadowElevation = 0.dp,
                            ) {
                                Text(
                                    text = "Buat Tugas",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF34D399) else Color(0xFF047857),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Buat Tugas",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Main Executive Floating Button
                    Surface(
                        onClick = { speedDialExpanded = !speedDialExpanded },
                        shape = CircleShape,
                        color = if (speedDialExpanded) (if (isDark) Color(0xFF27272A) else Color(0xFFF1F5F9)) else primaryColor,
                        border = BorderStroke(1.dp, if (speedDialExpanded) speedDialBorder else primaryBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (speedDialExpanded) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = if (speedDialExpanded) "Tutup Menu" else "Buat Tugas",
                                tint = if (speedDialExpanded) (if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)) else Color.White,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { rotationZ = rotation }
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            PullRefreshContainer(
                isRefreshing = state.isRefreshing,
                onRefresh = { viewModel.refresh(isPullRefresh = true) },
                modifier = Modifier.fillMaxSize(),
            ) {
                if (state.isLoading) {
                    LoadingState()
                } else if (state.error != null) {
                    ErrorState(message = state.error!!, onRetry = viewModel::refresh)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 10.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // ── EXPANDABLE SEARCH INPUT ──────────────────────────
                        if (isSearchExpanded || state.searchQuery.isNotEmpty()) {
                            item {
                                val searchCardBg = if (isDark) Color(0xFF141417) else Color.White
                                val searchBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
                                val searchPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
                                val searchHint = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(searchCardBg)
                                        .border(1.dp, searchBorder, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Search, null, tint = searchHint, modifier = Modifier.size(19.dp))
                                        Spacer(Modifier.width(10.dp))
                                        BasicTextField(
                                            value = state.searchQuery,
                                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                                            modifier = Modifier.weight(1f),
                                            textStyle = TextStyle(color = searchPrimary, fontSize = 14.sp),
                                            singleLine = true,
                                            decorationBox = { inner ->
                                                if (state.searchQuery.isEmpty()) {
                                                    Text("Cari judul tugas, mapel, kelas...", color = searchHint, fontSize = 13.5.sp)
                                                }
                                                inner()
                                            }
                                        )
                                        if (state.searchQuery.isNotEmpty()) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Hapus",
                                                tint = searchHint,
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clickable { viewModel.onSearchQueryChanged("") }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ── IMMERSIVE HERO HEADER ────────────────────────────
                        item {
                            if (isTeacher) {
                                TeacherAssignmentHeroHeader(
                                    activeCount = state.active.size,
                                    scheduledCount = state.scheduled.size,
                                    pendingGradeCount = state.dueSoon.size,
                                )
                            } else {
                                StudentAssignmentHeroHeader(
                                    activeCount = state.active.size,
                                    dueSoonCount = state.dueSoon.size,
                                    completedCount = state.completed.size,
                                    isParent = isParent,
                                    childName = state.childName
                                )
                            }
                        }

                        // ── STANDALONE AMBER DEADLINE ALERT BANNER ───────────
                        if (!isTeacher && state.dueSoon.isNotEmpty()) {
                            item {
                                val warningBg = if (isDark) Color(0xFF31220A) else Color(0xFFFEF3C7)
                                val warningBorder = if (isDark) Color(0xFFFBBF24).copy(alpha = 0.35f) else Color(0xFFFDE68A)
                                val warningText = if (isDark) Color(0xFFFBBF24) else Color(0xFF92400E)
                                Surface(
                                    onClick = {
                                        selectedTab = if (selectedTab == "Segera") "Semua" else "Segera"
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = warningBg,
                                    border = BorderStroke(1.dp, warningBorder),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = CoreR.drawable.ic_modern_clock),
                                            contentDescription = null,
                                            tint = warningText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${state.dueSoon.size} tugas mendekati batas waktu pengumpulan",
                                            color = warningText,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // ── MISI GAME DARI GURU BANNER (Only when teacher assigned active game missions) ──
                        if (hasGameMissions) {
                            item {
                                val isGameTabActive = selectedTab == "Misi Game"
                                val isDark = LocalIsDarkTheme.current
                                val gameAccent = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
                                val bannerBg = if (isGameTabActive) {
                                    gameAccent.copy(alpha = if (isDark) 0.18f else 0.12f)
                                } else {
                                    if (isDark) Color(0xFF111113) else Color.White
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            selectedTab = if (isGameTabActive) "Semua" else "Misi Game"
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = bannerBg,
                                    border = BorderStroke(
                                        width = if (isGameTabActive) 1.5.dp else 1.dp,
                                        color = gameAccent.copy(alpha = if (isGameTabActive) 0.8f else 0.45f)
                                    ),
                                    shadowElevation = 0.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(gameAccent.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("🎮", fontSize = 18.sp)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "Misi Game dari Guru",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(gameAccent)
                                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "${activeGameMissions.size} Aktif",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = if (isGameTabActive) {
                                                    "Menampilkan tugas dengan mini-game interaktif (ketuk untuk tampilkan semua)"
                                                } else {
                                                    "Ada ${activeGameMissions.size} tugas berisi game interaktif — ketuk untuk mengerjakan!"
                                                },
                                                fontSize = 11.5.sp,
                                                color = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ── ACTIVE SUBJECT / CLASS / DATE FILTER ──────────────
                        if (state.subjectFilter != null || state.classFilter != null || state.dateFilter != null) {
                            item {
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
                                            onShowAllArchive = { viewModel.clearDateFilter() }
                                        )
                                    }
                                }
                            }
                        }

                        // ── PREMIUM TAB FILTER CHIPS ─────────────────────────
                        item {
                            AssignmentTabFilter(
                                isTeacher = isTeacher,
                                hasGameMissions = hasGameMissions,
                                selectedTab = selectedTab,
                                onTabSelected = { selectedTab = it },
                                counts = tabCounts,
                                availableSubjects = state.availableSubjects,
                                selectedSubjectChip = state.selectedSubjectChip,
                                onSubjectChipSelected = { viewModel.onSubjectChipSelected(it) },
                            )
                        }

                        // ── DELEGATE TO MODULAR CONTENT ──────────────────────
                        if (isTeacher) {
                            teacherAssignmentListContent(
                                activeItems = state.active,
                                dueSoonItems = state.dueSoon,
                                scheduledItems = state.scheduled,
                                closedItems = state.completed,
                                selectedTab = selectedTab,
                                onAssignmentClick = onAssignmentClick
                            )
                        } else {
                            studentAssignmentListContent(
                                activeItems = state.active,
                                dueSoonItems = state.dueSoon,
                                completedItems = state.completed,
                                selectedTab = selectedTab,
                                onAssignmentClick = onAssignmentClick
                            )
                        }
                    }
                }
            }

            // Speed dial scrim
            AnimatedVisibility(
                visible = speedDialExpanded,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.32f))
                        .clickable { speedDialExpanded = false }
                )
            }
        }
    }
}

// ── STUDENT HERO HEADER (ADAPTIVE LIGHT / DARK & 22.dp ROUNDED) ──────────────

@Composable
private fun StudentAssignmentHeroHeader(
    activeCount: Int,
    dueSoonCount: Int,
    completedCount: Int,
    isParent: Boolean,
    childName: String = ""
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val successColor = if (isDark) Color(0xFF10B981) else Color(0xFF16A34A)
    val studentAccentColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val urgentAccentColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)

    val uncompletedCount = activeCount + dueSoonCount
    val totalCount = uncompletedCount + completedCount
    val completionPercent = if (totalCount > 0) (completedCount * 100) / totalCount else 100
    val animatedProgress by animateFloatAsState(
        targetValue = if (totalCount > 0) (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 1f,
        label = "assignmentProgress"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val child = if (childName.isNotBlank()) childName else "Anak"
                Text(
                    text = if (isParent) "Status Tugas $child" else "Daftar Tugas Mandiri",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (totalCount > 0) "$completionPercent% Selesai" else "Bebas Tugas",
                    color = successColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (totalCount > 0 && completionPercent < 100) studentAccentColor else successColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InlineHeroCountLabel(
                    count = uncompletedCount,
                    label = "Belum selesai",
                    countColor = textPrimary,
                    labelColor = textSecondary,
                )
                InlineHeroCountLabel(
                    count = dueSoonCount,
                    label = "Mendesak",
                    countColor = if (dueSoonCount > 0) urgentAccentColor else textPrimary,
                    labelColor = textSecondary,
                )
                InlineHeroCountLabel(
                    count = completedCount,
                    label = "Selesai",
                    countColor = successColor,
                    labelColor = textSecondary,
                )
            }
        }
    }
}

@Composable
private fun InlineHeroCountLabel(
    count: Int,
    label: String,
    countColor: Color,
    labelColor: Color,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = countColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)) {
                append("$count ")
            }
            withStyle(SpanStyle(color = labelColor, fontWeight = FontWeight.Normal, fontSize = 12.sp)) {
                append(label)
            }
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

// ── TEACHER HERO HEADER (ADAPTIVE LIGHT / DARK & 22.dp ROUNDED) ──────────────

@Composable
private fun TeacherAssignmentHeroHeader(
    activeCount: Int,
    scheduledCount: Int = 0,
    pendingGradeCount: Int = 0,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val teacherAccentColor = if (isDark) Color(0xFF10B981) else Color(0xFF059669)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val tagText = when {
                activeCount > 0 && scheduledCount > 0 -> "$activeCount Berjalan • $scheduledCount Draf"
                scheduledCount > 0 -> "$scheduledCount Draf Terjadwal"
                activeCount > 0 -> "$activeCount Berjalan"
                pendingGradeCount > 0 -> "$pendingGradeCount Perlu Nilai"
                else -> "0 Berjalan"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFFA7F3D0))
                ) {
                    Text(
                        text = "PORTAL EVALUASI PENGAJAR",
                        color = teacherAccentColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = innerCardBg,
                    border = BorderStroke(1.dp, innerCardBorder)
                ) {
                    Text(
                        text = tagText,
                        color = if (activeCount > 0 || scheduledCount > 0) teacherAccentColor else textTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5))
                        .border(1.dp, if (isDark) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFFA7F3D0), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = CoreR.drawable.ic_modern_tasks),
                        contentDescription = null,
                        tint = teacherAccentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "Penugasan & Evaluasi Siswa",
                        fontSize = 15.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Kelola penugasan, kuis, dan review hasil kerja siswa.",
                        fontSize = 11.sp,
                        color = textSecondary,
                        lineHeight = 14.sp
                    )
                }
            }

            // 3 Metric Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroMetricCard(
                    label = "TUGAS AKTIF",
                    value = "$activeCount",
                    subtitle = "Berjalan",
                    accent = if (activeCount > 0) teacherAccentColor else textPrimary,
                    cardBg = innerCardBg,
                    cardBorder = innerCardBorder,
                    textTertiary = textTertiary,
                    modifier = Modifier.weight(1f)
                )
                HeroMetricCard(
                    label = "DRAF TERJADWAL",
                    value = "$scheduledCount",
                    subtitle = "Terjadwal",
                    accent = if (scheduledCount > 0) AccentNeonAmber else textPrimary,
                    cardBg = innerCardBg,
                    cardBorder = innerCardBorder,
                    textTertiary = textTertiary,
                    modifier = Modifier.weight(1f)
                )
                HeroMetricCard(
                    label = "PERLU NILAI",
                    value = "$pendingGradeCount",
                    subtitle = "Menunggu",
                    accent = if (pendingGradeCount > 0) NeonWarning else textPrimary,
                    cardBg = innerCardBg,
                    cardBorder = innerCardBorder,
                    textTertiary = textTertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ── HERO METRIC CARD (14.dp ROUNDED, ADAPTIVE) ───────────────────────────────

@Composable
private fun HeroMetricCard(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    cardBg: Color,
    cardBorder: Color,
    textTertiary: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = value,
            color = accent,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = textTertiary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ── TEACHER EMPTY STATE (22.dp ROUNDED, ADAPTIVE) ────────────────────────────

@Composable
private fun TeacherEmptyState() {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(innerCardBg)
                    .border(1.dp, innerCardBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = CoreR.drawable.ic_modern_tasks),
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Belum Ada Penugasan",
                color = textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Gunakan tombol '+ Buat Tugas' di pojok bawah untuk merancang tugas atau latihan bagi siswa Anda.",
                color = textTertiary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── ASSIGNMENT TAB FILTER (12.dp ROUNDED, ADAPTIVE) ──────────────────────────

@Composable
private fun AssignmentTabFilter(
    isTeacher: Boolean,
    hasGameMissions: Boolean = false,
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    counts: Map<String, Int> = emptyMap(),
    availableSubjects: List<String> = emptyList(),
    selectedSubjectChip: String? = null,
    onSubjectChipSelected: (String?) -> Unit = {},
) {
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color(0xFFE4E4E7) else Color(0xFF334155)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val accentColor = if (isTeacher) {
        if (isDark) Color(0xFF10B981) else Color(0xFF059669)
    } else {
        if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    }

    var filterSheetVisible by remember { mutableStateOf(false) }

    val tabs = if (isTeacher) {
        listOf("Semua", "Terjadwal", "Aktif", "Perlu Dinilai", "Berakhir")
    } else {
        buildList {
            add("Semua")
            if (hasGameMissions) add("Misi Game")
            add("Aktif")
            add("Selesai")
            add("Belum")
            add("Segera")
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(tabs) { tab ->
                    val isSelected = tab == selectedTab
                    val count = counts[tab] ?: 0

                    val chipBg = when {
                        isSelected -> accentColor
                        else -> if (isDark) Color(0xFF141417) else Color.White
                    }
                    val chipBorder = when {
                        isSelected -> accentColor
                        else -> if (isDark) Color(0xFF232326) else Color(0xFFE2E8F0)
                    }
                    val chipTextColor = when {
                        isSelected -> Color.White
                        else -> textPrimary
                    }
                    val badgeTextColor = when {
                        isSelected -> Color.White.copy(alpha = 0.88f)
                        else -> textSecondary
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(chipBg)
                            .border(1.dp, chipBorder, RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = tab,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = chipTextColor,
                                maxLines = 1,
                                softWrap = false,
                            )
                            if (count > 0 || tab == "Semua") {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$count",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = badgeTextColor,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            if (availableSubjects.isNotEmpty() || selectedSubjectChip != null) {
                FilterTuneIconButton(
                    hasActiveFilter = !selectedSubjectChip.isNullOrBlank(),
                    accentColor = accentColor,
                    onClick = { filterSheetVisible = true },
                )
            }
        }

        ActiveSubjectFilterBanner(
            selectedSubject = selectedSubjectChip,
            accentColor = accentColor,
            onClear = { onSubjectChipSelected(null) },
        )
    }

    SubjectFilterBottomSheet(
        visible = filterSheetVisible,
        subjects = availableSubjects,
        selectedSubject = selectedSubjectChip,
        accentColor = accentColor,
        title = "Filter Mata Pelajaran",
        subtitle = "Saring daftar tugas berdasarkan mata pelajaran",
        onSelectSubject = onSubjectChipSelected,
        onDismiss = { filterSheetVisible = false },
    )
}
