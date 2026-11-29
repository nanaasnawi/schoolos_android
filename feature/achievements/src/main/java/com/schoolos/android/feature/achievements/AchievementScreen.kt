package com.schoolos.android.feature.achievements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.designsystem.CosmicBlack
import com.schoolos.android.core.designsystem.EmptyState
import com.schoolos.android.core.designsystem.ExecutiveHeroSurface
import com.schoolos.android.core.designsystem.ExecutiveTopBar
import com.schoolos.android.core.designsystem.LoadingState
import com.schoolos.android.core.designsystem.LocalIsDarkTheme
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.core.designsystem.PullRefreshContainer
import com.schoolos.android.domain.model.Achievement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementScreen(
    onBack: (() -> Unit)? = null,
    viewModel: AchievementViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val isParent = com.schoolos.android.core.auth.isParentRole(state.userRole)
    val displayName = if (state.childName.isNotBlank()) state.childName else "Saya"

    Scaffold(
        containerColor = CosmicBlack,
        topBar = {
            ExecutiveTopBar(
                title = "Pencapaian",
                subtitle = if (isParent) "Koleksi lencana $displayName" else "Koleksi lencana belajar",
                onBack = onBack,
            )
        }
    ) { padding ->
        PullRefreshContainer(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isLoading -> LoadingState()
                state.error != null -> {
                    com.schoolos.android.core.designsystem.ErrorState(message = state.error!!)
                }
                state.achievements.isEmpty() -> EmptyState("Belum ada pencapaian.", Icons.Default.EmojiEvents)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        CompactAchievementHero(
                            earned = state.achievements.count { it.earnedAt != null }, 
                            total = state.achievements.size,
                            isParent = isParent,
                            childName = displayName
                        )
                    }
                    
                    item {
                        val headerTextColor = if (LocalIsDarkTheme.current) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                        Text(
                            if (isParent) "Koleksi Lencana $displayName" else "Koleksi Lencana Saya",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = headerTextColor,
                            modifier = Modifier.padding(start = 2.dp, top = 4.dp)
                        )
                    }

                    items(state.achievements, key = { it.id }) { achievement ->
                        CompactAchievementCard(achievement)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactAchievementHero(earned: Int, total: Int, isParent: Boolean = false, childName: String = "") {
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val progress = if (total > 0) earned.toFloat() / total.toFloat() else 0f

    ExecutiveHeroSurface(
        modifier = Modifier.fillMaxWidth(),
        accentColor = NeonWarning,
        lightGradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFBEB), Color(0xFFFEF3C7)),
        lightBorderColor = Color(0xFFFDE68A),
        cornerRadius = 24.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF1B1D24) else Color.White,
                    border = BorderStroke(0.8.dp, if (isDark) Color(0xFF2A2D37) else Color(0xFFFDE68A)),
                ) {
                    Text(
                        if (isParent) "PENCAPAIAN ${childName.uppercase()}" else "LENCANA PRESTASI",
                        color = NeonWarning,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF1D1912) else Color.White,
                    border = BorderStroke(0.8.dp, if (isDark) NeonWarning.copy(alpha = 0.30f) else Color(0xFFFDE68A)),
                ) {
                    Text(
                        "${(progress * 100).toInt()}% Lengkap",
                        color = NeonWarning,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "$earned",
                    color = textPrimary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                )
                Text(
                    " / $total Diraih",
                    color = textSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(NeonWarning)
                )
            }
        }
    }
}

@Composable
private fun CompactAchievementCard(achievement: Achievement) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val iconBg = if (isDark) Color(0xFF16171C) else Color(0xFFF8FAFC)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val isEarned = achievement.earnedAt != null

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            1.dp,
            if (isEarned) NeonWarning.copy(alpha = 0.35f) else cardBorder
        ),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isEarned) NeonWarning.copy(alpha = 0.12f) else iconBg)
                    .border(
                        1.dp,
                        if (isEarned) NeonWarning.copy(alpha = 0.30f) else cardBorder,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = if (isEarned) NeonWarning else textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    achievement.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isEarned) textPrimary else textSecondary,
                )
                if (achievement.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        achievement.description,
                        fontSize = 11.5.sp,
                        color = textSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
