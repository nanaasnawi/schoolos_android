package com.schoolos.android.feature.grades

import com.schoolos.android.core.R as CoreR
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.auth.isPrincipalRole
import com.schoolos.android.core.auth.isTeacherRole
import com.schoolos.android.core.common.DapodikPeriod
import com.schoolos.android.core.designsystem.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradeDetailScreen(
    onBack: () -> Unit = {},
    viewModel: GradeDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    val detail = state.detail
    val isPrincipal = isPrincipalRole(state.userRole)
    val isTeacher = isTeacherRole(state.userRole) || isPrincipal
    val subjectName = detail?.summary?.subjectName ?: "Detail Akademik"

    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val successBg = if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5)
    val successBorder = if (isDark) Color(0xFF10B981).copy(alpha = 0.45f) else Color(0xFFA7F3D0)
    val successText = if (isDark) Color(0xFF34D399) else Color(0xFF047857)

    Scaffold(
        containerColor = CosmicBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (isTeacher) {
                ExecutiveTopBar(
                    title = subjectName,
                    subtitle = if (isPrincipal) "Leger Nilai & Capaian KKTP • ${DapodikPeriod.getFullPeriodLabel()}"
                    else "Laporan Nilai • ${DapodikPeriod.getFullPeriodLabel()}",
                    onBack = onBack,
                    actions = {
                        val badgeBg = if (isDark) TeacherNeon.copy(alpha = 0.15f) else Color(0xFFECFDF5)
                        val badgeBorder = if (isDark) TeacherNeon.copy(alpha = 0.4f) else Color(0xFFA7F3D0)
                        val badgeText = if (isDark) TeacherNeon else Color(0xFF047857)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeBg)
                                .border(0.5.dp, badgeBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                com.schoolos.android.core.auth.resolveRoleDisplay(state.userRole, isFormalUpper = true),
                                color = badgeText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                )
            } else {
                // Clean Editorial Navigation Row matching Detail Nilai reference
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CosmicBlack)
                        .statusBarsPadding()
                        .padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onBack)
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Kembali",
                            tint = textPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "Akademik",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = successBg,
                        border = BorderStroke(0.8.dp, successBorder),
                    ) {
                        Text(
                            text = "Aktif",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = successText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.isLoading -> LoadingState()
                state.error != null -> {
                    ErrorState(message = state.error!!, onRetry = viewModel::load)
                }
                detail != null -> {
                    val d = detail
                    if (isTeacher) {
                        val gradient = subjectGradient(d.summary.subjectName)
                        val icon = subjectIcon(d.summary.subjectName)

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ExecutiveHeroSurface(
                                modifier = Modifier.fillMaxWidth(),
                                accentColor = TeacherNeon,
                                lightGradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFF0FDF4), Color(0xFFDCFCE7)),
                                lightBorderColor = Color(0xFFBBF7D0),
                                cornerRadius = 24.dp,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.padding(18.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(Brush.linearGradient(gradient)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isPrincipal) "SUPERVISI NILAI KELAS" else "LAPORAN NILAI KELAS",
                                            color = TeacherNeon,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = d.summary.subjectName,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = textPrimary,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                painter = painterResource(id = CoreR.drawable.ic_modern_calendar),
                                                contentDescription = null,
                                                tint = textTertiary,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = DapodikPeriod.getFullPeriodLabel(),
                                                fontSize = 11.5.sp,
                                                color = textSecondary,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                }
                            }

                            TeacherGradeDetailContent(detail = d)
                            Spacer(Modifier.height(40.dp))
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                        ) {
                            StudentGradeDetailContent(detail = d)
                            Spacer(Modifier.height(40.dp))
                        }
                    }
                }
            }
        }
    }
}
