package com.schoolos.android.feature.home.analytics

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.designsystem.*
import com.schoolos.android.feature.home.AtRiskMonitoringScreen
import com.schoolos.android.feature.home.AtRiskMonitoringViewModel

@Composable
fun TeacherAnalyticsHubScreen(
    initialTab: Int = 0,
    isPrincipal: Boolean = false,
    onBack: (() -> Unit)? = null,
    onNavigateToStudentDetail: ((studentId: String, name: String, nisn: String, className: String) -> Unit)? = null,
    onNavigateToAtRiskDetail: ((studentId: String, name: String, nisn: String, className: String) -> Unit)? = onNavigateToStudentDetail,
    readingViewModel: TeacherReadingAnalyticsViewModel = hiltViewModel(),
    atRiskViewModel: AtRiskMonitoringViewModel = hiltViewModel(),
) {
    val isDark = LocalIsDarkTheme.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Strictly 2 tabs: 0 for Literasi & Bacaan, 1 for Early Warning
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    val readingState by readingViewModel.state.collectAsState()
    val atRiskState by atRiskViewModel.state.collectAsState()

    LaunchedEffect(readingState.userMessage) {
        readingState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            readingViewModel.clearUserMessage()
        }
    }

    LaunchedEffect(atRiskState.userMessage) {
        atRiskState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            atRiskViewModel.clearUserMessage()
        }
    }

    Scaffold(
        containerColor = CosmicBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ExecutiveTopBar(
                title = if (isPrincipal) "Analisis & Supervisi Sekolah" else "Analisis & Supervisi Siswa",
                subtitle = if (isPrincipal) "Monitoring Literasi & Early Warning Seluruh Kelas" else "Monitoring Literasi & Early Warning Siswa",
                onBack = onBack,
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            // ── TOP EDITORIAL UNDERLINE TABS ────────────────────────────────
            SegmentedHubTabs(
                selectedTab = selectedTab,
                atRiskCount = atRiskState.stats.total,
                isDark = isDark,
                onSelectTab = { selectedTab = it }
            )

            // ── TAB CONTENT CROSSFADE ────────────────────────────────────────
            Crossfade(
                targetState = selectedTab,
                label = "HubTabTransition",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    0 -> {
                        TeacherReadingAnalyticsContent(
                            state = readingState,
                            isDark = isDark,
                            onRefresh = readingViewModel::refresh,
                            onSelectClassFilter = readingViewModel::onSelectClassFilter,
                            onSelectMaterialFilter = readingViewModel::onSelectMaterialFilter,
                            onSelectStatusFilter = readingViewModel::onSelectStatusFilter,
                            onSearchQueryChange = readingViewModel::onSearchQueryChange,
                            onExportPdf = { readingViewModel.exportPdf(context) },
                            onNavigateToStudentDetail = onNavigateToStudentDetail,
                        )
                    }
                    1 -> {
                        AtRiskMonitoringScreen(
                            showHeader = false,
                            onBack = onBack,
                            onNavigateToStudentDetail = onNavigateToAtRiskDetail ?: onNavigateToStudentDetail,
                            viewModel = atRiskViewModel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedHubTabs(
    selectedTab: Int,
    atRiskCount: Int,
    isDark: Boolean,
    onSelectTab: (Int) -> Unit,
) {
    val dividerColor = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CosmicBlack)
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            HubTabItem(
                title = "Literasi & Bacaan",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                isSelected = selectedTab == 0,
                isDark = isDark,
                onClick = { onSelectTab(0) },
                modifier = Modifier.weight(1f),
            )

            HubTabItem(
                title = "Perlu Perhatian",
                icon = Icons.Default.Warning,
                badgeCount = atRiskCount,
                isSelected = selectedTab == 1,
                isDark = isDark,
                onClick = { onSelectTab(1) },
                modifier = Modifier.weight(1f),
            )
        }
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun HubTabItem(
    title: String,
    icon: ImageVector,
    badgeCount: Int? = null,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val emeraldAccent = TeacherNeon
    val activeAccent = if (title.contains("Perhatian", ignoreCase = true) && (badgeCount ?: 0) > 0) {
        NeonError
    } else {
        emeraldAccent
    }
    val indicatorColor by animateColorAsState(
        targetValue = if (isSelected) activeAccent else Color.Transparent,
        label = "HubTabIndicator",
    )

    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(top = 10.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) activeAccent else textSecondary,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) activeAccent else textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (badgeCount != null && badgeCount > 0) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonError)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = badgeCount.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(indicatorColor),
        )
    }
}
