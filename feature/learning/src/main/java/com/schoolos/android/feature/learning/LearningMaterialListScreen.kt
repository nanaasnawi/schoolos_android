package com.schoolos.android.feature.learning

import com.schoolos.android.core.R as CoreR
import androidx.compose.ui.res.painterResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.schoolos.android.core.common.formatPublishTimestamp
import com.schoolos.android.core.designsystem.*

@Composable
fun LearningMaterialListScreen(
    onBack: () -> Unit = {},
    onMaterialClick: (String) -> Unit = {},
    onCreateMaterial: () -> Unit = {},
    subjectId: String = "",
    className: String? = null,
    viewModel: LearningViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val materials = state.materials
    val isPrincipal = com.schoolos.android.core.auth.isPrincipalRole(state.userRole)
    val isTeacher = com.schoolos.android.core.auth.isTeacherRole(state.userRole) || isPrincipal
    val isDark = LocalIsDarkTheme.current
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    var isSpeedDialOpen by remember { mutableStateOf(false) }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.refresh(isPullRefresh = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        containerColor = CosmicBlack,
        topBar = {
            ExecutiveTopBar(
                title = if (isPrincipal) "Modul Pembelajaran Sekolah" else "Modul Pembelajaran",
                subtitle = when {
                    isPrincipal -> "Pemantauan bahan ajar seluruh guru & rombel"
                    isTeacher -> "Bahan ajar & modul kelas"
                    else -> "Bahan bacaan & video"
                },
                onBack = onBack,
            )
        },
        floatingActionButton = {
            if (isTeacher) {
                val speedDialCardBg = if (isDark) Color(0xFF141416) else Color.White
                val speedDialBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
                val primaryColor = if (isDark) Color(0xFF059669) else Color(0xFF10B981)
                val primaryBorder = if (isDark) Color(0xFF34D399).copy(alpha = 0.35f) else Color(0xFF059669).copy(alpha = 0.20f)
                val rotation by animateFloatAsState(
                    targetValue = if (isSpeedDialOpen) 135f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "fabRotation"
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.navigationBarsPadding().padding(bottom = 8.dp)
                ) {
                    AnimatedVisibility(
                        visible = isSpeedDialOpen,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 2 },
                        exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 2 },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    isSpeedDialOpen = false
                                    onCreateMaterial()
                                }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = speedDialCardBg,
                                border = BorderStroke(1.dp, speedDialBorder),
                                shadowElevation = 0.dp,
                            ) {
                                Text(
                                    text = "Buat Materi",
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
                                        contentDescription = "Buat Materi",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Main Executive Floating Button
                    Surface(
                        onClick = { isSpeedDialOpen = !isSpeedDialOpen },
                        shape = CircleShape,
                        color = if (isSpeedDialOpen) (if (isDark) Color(0xFF27272A) else Color(0xFFF1F5F9)) else primaryColor,
                        border = BorderStroke(1.dp, if (isSpeedDialOpen) speedDialBorder else primaryBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSpeedDialOpen) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = if (isSpeedDialOpen) "Tutup Menu" else "Buat Materi",
                                tint = if (isSpeedDialOpen) (if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)) else Color.White,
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ── ACTIVE SUBJECT / CLASS / DATE FILTER ─────────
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

                // ── HERO BANNER ──────────────────────────────────────────────────
                item {
                    if (isTeacher) {
                        TeacherLearningHeroBanner(
                            totalMaterials = state.totalMaterials,
                            completedCount = state.totalCompleted
                        )
                    } else {
                        StudentMaterialHeroBanner(
                            totalMaterials = state.totalMaterials,
                            completedCount = state.totalCompleted,
                            pendingCount = state.pendingCount
                        )
                    }
                }

                // ── SEARCH BAR ──────────────────────────────────────────────────
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Color(0xFF141417) else Color.White)
                            .border(1.dp, innerCardBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Search, null, tint = textTertiary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            BasicTextField(
                                value = state.searchQuery,
                                onValueChange = { viewModel.onSearchQueryChanged(it) },
                                modifier = Modifier.weight(1f),
                                textStyle = TextStyle(color = textPrimary, fontSize = 14.sp),
                                singleLine = true,
                                decorationBox = { innerTextField ->
                                    if (state.searchQuery.isEmpty()) {
                                        Text("Cari judul materi, bab, topik...", color = textTertiary, fontSize = 13.5.sp)
                                    }
                                    innerTextField()
                                }
                            )
                            if (state.searchQuery.isNotEmpty()) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Hapus",
                                    tint = textTertiary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { viewModel.onSearchQueryChanged("") }
                                )
                            }
                        }
                    }
                }

                // ── CATEGORY / FORMAT FILTER TABS ────────────────────────────────
                item {
                    MaterialCategoryTabs(
                        selectedCategory = state.selectedCategory,
                        onSelect = { viewModel.onCategorySelected(it) },
                        totalCount = state.totalMaterials,
                        bookPdfCount = state.bookPdfCount,
                        videoCount = state.videoCount,
                        infographicCount = state.infographicCount,
                        articleCount = state.articleCount,
                        pendingCount = state.pendingCount,
                        completedCount = state.totalCompleted,
                        scheduledCount = state.scheduledCount,
                        isTeacher = isTeacher,
                        availableSubjects = state.availableSubjects,
                        selectedSubjectChip = state.selectedSubjectChip,
                        onSubjectChipSelected = { viewModel.onSubjectChipSelected(it) },
                    )
                }

                // ── SECTION HEADER ───────────────────────────────────────────────
                if (!state.isLoading && materials.isNotEmpty()) {
                    item {
                        val headerTextSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isTeacher) "Daftar Modul Ajar" else "Jelajahi Materi",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                            )
                            Text(
                                text = "${materials.size} Materi",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = headerTextSecondary,
                            )
                        }
                    }
                }

                // ── SKELETON SHIMMER LOADING STATE ───────────────────────────────
                if (state.isLoading) {
                    items(4) {
                        LearningMaterialShimmerItem()
                    }
                }

                // ── EMPTY STATE ──────────────────────────────────────────────────
                if (!state.isLoading && materials.isEmpty()) {
                    item {
                        EmptyMaterialState(searchQuery = state.searchQuery)
                    }
                }

                // ── MATERIAL CARDS ───────────────────────────────────────────────
                items(materials, key = { it.id }) { item ->
                    ModernMaterialCard(
                        item = item,
                        isTeacher = isTeacher,
                        onClick = { onMaterialClick(item.id) }
                    )
                }
            }
        }

        // Speed dial scrim
        AnimatedVisibility(
            visible = isSpeedDialOpen,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f))
                    .clickable { isSpeedDialOpen = false }
            )
        }
    }
}
}

// ── SKELETON SHIMMER ITEM ─────────────────────────────────────────────────────

@Composable
private fun LearningMaterialShimmerItem(modifier: Modifier = Modifier) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)

    ShimmerScope {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBox(modifier = Modifier.width(86.dp).height(18.dp), shape = RoundedCornerShape(7.dp))
                    ShimmerBox(modifier = Modifier.width(58.dp).height(18.dp), shape = RoundedCornerShape(7.dp))
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBox(modifier = Modifier.width(112.dp).height(76.dp), shape = RoundedCornerShape(12.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.88f).height(15.dp), shape = RoundedCornerShape(4.dp))
                        Spacer(Modifier.height(6.dp))
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.65f).height(15.dp), shape = RoundedCornerShape(4.dp))
                        Spacer(Modifier.height(8.dp))
                        ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(11.dp), shape = RoundedCornerShape(4.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBox(modifier = Modifier.width(116.dp).height(12.dp), shape = RoundedCornerShape(4.dp))
                    ShimmerBox(modifier = Modifier.width(92.dp).height(26.dp), shape = RoundedCornerShape(10.dp))
                }
            }
        }
    }
}

// ── STUDENT MATERIAL HERO BANNER (22.dp ROUNDED, ADAPTIVE) ────────────────────

@Composable
private fun StudentMaterialHeroBanner(
    totalMaterials: Int,
    completedCount: Int,
    pendingCount: Int,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val studentAccentColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val successColor = if (isDark) Color(0xFF10B981) else Color(0xFF16A34A)

    val progressFraction = if (totalMaterials > 0) completedCount.toFloat() / totalMaterials.toFloat() else 0f
    val animatedProgress by animateFloatAsState(targetValue = progressFraction.coerceIn(0f, 1f), label = "materialProgress")
    val completionPercent = (progressFraction * 100).toInt()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bahan Bacaan & Materi",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$completionPercent% Selesai",
                    color = successColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = studentAccentColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)) {
                        append("$completedCount dari $totalMaterials")
                    }
                    withStyle(SpanStyle(color = textSecondary, fontWeight = FontWeight.Normal, fontSize = 13.5.sp)) {
                        append(" materi selesai")
                    }
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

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
                        .background(if (completionPercent >= 100) successColor else studentAccentColor)
                )
            }

            Text(
                text = if (pendingCount > 0) {
                    "$pendingCount materi belum selesai · Belajar sesuai ritmemu"
                } else if (totalMaterials > 0) {
                    "Semua materi selesai · Belajar sesuai ritmemu"
                } else {
                    "Belum ada modul diterbitkan · Pantau secara berkala"
                },
                fontSize = 12.sp,
                color = textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatMiniCard(
    title: String,
    value: String,
    cardBg: Color,
    cardBorder: Color,
    textPrimary: Color,
    textSecondary: Color,
    modifier: Modifier = Modifier,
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
            color = textPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            color = textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ── TEACHER LEARNING HERO BANNER (22.dp ROUNDED, ADAPTIVE) ────────────────────

@Composable
private fun TeacherLearningHeroBanner(
    totalMaterials: Int,
    completedCount: Int,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val teacherAccentColor = if (isDark) Color(0xFF10B981) else Color(0xFF059669)

    val avgCompletion = if (totalMaterials > 0) (completedCount * 100) / totalMaterials else 0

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFFA7F3D0))
                ) {
                    Text(
                        text = "MANAJEMEN BAHAN AJAR",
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
                        text = "$totalMaterials Materi Aktif",
                        color = textSecondary,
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
                        painter = painterResource(id = CoreR.drawable.ic_modern_book),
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
                        text = "Modul & Bahan Bacaan",
                        fontSize = 15.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Kelola dan distribusikan bahan ajar untuk siswa.",
                        fontSize = 11.sp,
                        color = textSecondary,
                        lineHeight = 14.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMiniCard(
                    title = "Total Modul",
                    value = "$totalMaterials",
                    cardBg = innerCardBg,
                    cardBorder = innerCardBorder,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    title = "Rata-rata Selesai",
                    value = "$avgCompletion%",
                    cardBg = innerCardBg,
                    cardBorder = innerCardBorder,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ── CATEGORY & FORMAT TABS (12.dp ROUNDED, ADAPTIVE) ──────────────────────────

@Composable
private fun MaterialCategoryTabs(
    selectedCategory: String,
    onSelect: (String) -> Unit,
    totalCount: Int,
    bookPdfCount: Int,
    videoCount: Int,
    infographicCount: Int = 0,
    articleCount: Int = 0,
    pendingCount: Int = 0,
    completedCount: Int = 0,
    scheduledCount: Int = 0,
    isTeacher: Boolean,
    availableSubjects: List<String> = emptyList(),
    selectedSubjectChip: String? = null,
    onSubjectChipSelected: (String?) -> Unit = {},
) {
    val isDark = LocalIsDarkTheme.current
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val accentColor = if (isTeacher) {
        if (isDark) Color(0xFF10B981) else Color(0xFF059669)
    } else {
        if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    }

    var filterSheetVisible by remember { mutableStateOf(false) }

    data class TabDef(val id: String, val label: String, val count: Int)

    val tabs = if (isTeacher) {
        listOf(
            TabDef("Semua", "Semua", totalCount),
            TabDef("Terjadwal", "Terjadwal (Draft)", scheduledCount),
            TabDef("Buku & PDF", "Buku & PDF", bookPdfCount),
            TabDef("Video", "Video", videoCount),
            TabDef("Infografis", "Infografis", infographicCount),
            TabDef("Artikel", "Artikel", articleCount),
        )
    } else {
        listOf(
            TabDef("Semua", "Semua", totalCount),
            TabDef("Buku & PDF", "Buku & PDF", bookPdfCount),
            TabDef("Video", "Video", videoCount),
            TabDef("Artikel", "Artikel", articleCount),
            TabDef("Infografis", "Infografis", infographicCount),
            TabDef("Belum Selesai", "Belum", pendingCount),
            TabDef("Selesai", "Selesai", completedCount),
        )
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
                    val isSelected = tab.id == selectedCategory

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
                        else -> textPrimaryFallback(isDark)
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
                            .clickable { onSelect(tab.id) }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = chipTextColor,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                            if (tab.count > 0 || tab.id == "Semua") {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${tab.count}",
                                    color = badgeTextColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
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
        subtitle = "Saring modul pembelajaran berdasarkan mata pelajaran",
        onSelectSubject = onSubjectChipSelected,
        onDismiss = { filterSheetVisible = false },
    )
}

private fun textPrimaryFallback(isDark: Boolean): Color =
    if (isDark) Color(0xFFE4E4E7) else Color(0xFF334155)

// ── MODERN MATERIAL CARD (22.dp ROUNDED, ADAPTIVE) ───────────────────────────

@Composable
private fun ModernMaterialCard(
    item: MaterialItem,
    isTeacher: Boolean = false,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val studentAccentColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    val teacherAccentColor = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
    val successColor = if (isDark) Color(0xFF10B981) else Color(0xFF16A34A)
    val accent = if (isTeacher) teacherAccentColor else studentAccentColor

    val isLibraryBook = item.startPage != null
    val isVideo = item.type.equals("VIDEO", ignoreCase = true) ||
        item.mediaUrl?.contains("youtube", ignoreCase = true) == true ||
        item.mediaUrl?.contains("youtu.be", ignoreCase = true) == true ||
        item.mediaUrl?.endsWith(".mp4", ignoreCase = true) == true ||
        item.title.contains("video", ignoreCase = true)

    val statusText = when {
        isTeacher && item.isScheduled -> "Terjadwal (Draft)"
        isTeacher -> "Aktif"
        item.isCompleted -> "Selesai"
        else -> "Belum Selesai"
    }
    val statusColor = when {
        isTeacher && item.isScheduled -> NeonWarning
        isTeacher -> successColor
        item.isCompleted -> successColor
        else -> textSecondary
    }

    val ctaBg = when {
        isTeacher -> if (isDark) teacherAccentColor.copy(alpha = 0.16f) else Color(0xFFDCFCE7)
        item.isCompleted -> if (isDark) successColor.copy(alpha = 0.16f) else Color(0xFFDCFCE7)
        else -> if (isDark) studentAccentColor.copy(alpha = 0.16f) else Color(0xFFE0F2FE)
    }
    val ctaTextColor = when {
        isTeacher -> teacherAccentColor
        item.isCompleted -> successColor
        else -> studentAccentColor
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (item.isCompleted) 1.5.dp else 1.dp,
            color = if (item.isCompleted) (if (isDark) successColor.copy(alpha = 0.7f) else successColor) else cardBorder
        ),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ── TOP ROW: SUBJECT LABEL & STATUS ──────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.subject.uppercase(),
                    color = studentAccentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = 11.5.sp,
                    fontWeight = if (item.isCompleted || isTeacher) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(Modifier.height(10.dp))

            // ── MAIN ROW: 112x76dp LANDSCAPE THUMBNAIL + TITLE & META ───────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                ModuleThumbnailBox(
                    thumbnailUrl = item.thumbnailUrl,
                    fallbackIconRes = if (isVideo) CoreR.drawable.ic_modern_video else CoreR.drawable.ic_modern_book,
                    accentColor = if (item.isCompleted) successColor else accent,
                    width = 112.dp,
                    height = 76.dp,
                    cornerRadius = 12.dp,
                    showVideoPlayOverlay = isVideo,
                )

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = textPrimary,
                        lineHeight = 19.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (item.startPage != null && item.endPage != null) {
                        Spacer(Modifier.height(5.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = innerCardBg,
                            border = BorderStroke(1.dp, innerCardBorder)
                        ) {
                            Text(
                                text = "Hal. ${item.startPage} — ${item.endPage}",
                                color = textSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val teacher = item.teacherName?.takeIf { it.isNotBlank() }
                    val rombel = item.className?.takeIf { it.isNotBlank() }?.let { raw ->
                        if (raw.startsWith("Kelas ", ignoreCase = true)) raw else "Kelas $raw"
                    }
                    if (teacher != null || rombel != null) {
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = listOfNotNull(teacher, rombel).joinToString(" · "),
                            color = textSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val targetDate = if (item.isScheduled) {
                        item.releaseAt ?: item.createdAt
                    } else {
                        item.releaseAt?.takeIf { it.isNotBlank() } ?: item.createdAt
                    }
                    if (!targetDate.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (item.isScheduled) {
                                "Tayang: ${formatPublishTimestamp(targetDate)}"
                            } else {
                                "Rilis: ${formatPublishTimestamp(targetDate)}"
                            },
                            color = if (item.isScheduled) NeonWarning else textTertiary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── BOTTOM ROW: FORMAT & DURATION LEFT, CTA PILL BUTTON RIGHT ────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isVideo -> "Video Pelajaran"
                            item.type == "ARTICLE" -> "Artikel Naskah"
                            item.type == "INFOGRAPHIC" || item.type == "IMAGE" -> "Infografis Digital"
                            isLibraryBook -> "Buku SIBI (${item.startPage ?: 1}–${item.endPage ?: ""})"
                            else -> "Buku & PDF"
                        },
                        color = textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(2.dp))

                    val durationLabel = if (isVideo) "${item.readTimeMinutes} mnt tonton" else "${item.readTimeMinutes} mnt baca"
                    val teacherStat = if (isTeacher && item.completedCount >= 0) " · ${item.completedCount} selesai" else ""
                    Text(
                        text = "$durationLabel$teacherStat",
                        color = textSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ctaBg,
                    shadowElevation = 0.dp
                ) {
                    Text(
                        text = when {
                            isTeacher -> "Kelola materi →"
                            item.isCompleted -> "Baca lagi →"
                            else -> "Mulai belajar →"
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ctaTextColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

// ── EMPTY STATE (22.dp ROUNDED, ADAPTIVE) ─────────────────────────────────────

@Composable
private fun EmptyMaterialState(searchQuery: String) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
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
                    painter = painterResource(id = CoreR.drawable.ic_modern_book),
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Materi Tidak Ditemukan",
                color = textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (searchQuery.isNotEmpty()) "Coba kata kunci pencarian yang lain" else "Belum ada materi ajar pada kategori ini.",
                color = textTertiary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
