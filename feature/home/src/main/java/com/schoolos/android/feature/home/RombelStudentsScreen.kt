package com.schoolos.android.feature.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.designsystem.*
import com.schoolos.android.domain.model.ClassStudent

private fun formatClassName(raw: String?): String {
    if (raw.isNullOrBlank() || raw == "-") return "Kelas"
    val clean = raw.trim()
    return if (clean.startsWith("Kelas", ignoreCase = true) ||
        clean.startsWith("Paket", ignoreCase = true) ||
        clean.startsWith("Ruang", ignoreCase = true)
    ) {
        clean
    } else {
        "Kelas $clean"
    }
}

private fun getRombelPackageTier(name: String): String {
    val upper = name.uppercase()
    return when {
        upper.contains("PAKET A") || upper.contains("KELAS 4") || upper.contains("KELAS 5") || upper.contains("KELAS 6") -> "PAKET A (Setara SD • Fase A–C)"
        upper.contains("PAKET B") || upper.contains("KELAS 7") || upper.contains("KELAS 8") || upper.contains("KELAS 9") -> "PAKET B (Setara SMP • Fase D)"
        upper.contains("PAKET C") || upper.contains("KELAS 10") || upper.contains("KELAS 11") || upper.contains("KELAS 12") -> "PAKET C (Setara SMA • Fase E–F)"
        else -> "Rombongan Belajar Kesetaraan"
    }
}

private fun getRombelLevelAndFase(name: String): String {
    val upper = name.uppercase()
    return when {
        upper.contains("PAKET A 4") -> "Tingkat 2 / Derajat Awal 2 • Fase B"
        upper.contains("PAKET A 5") || upper.contains("PAKET A 6") -> "Tingkat 2 / Derajat Awal 2 • Fase C"
        upper.contains("PAKET A") -> "Pendidikan Kesetaraan SD • Fase A–C"
        upper.contains("PAKET B 7") || upper.contains("PAKET B 8") -> "Tingkat 3 / Derajat Dasar 1 • Fase D"
        upper.contains("PAKET B 9") -> "Tingkat 4 / Derajat Dasar 2 • Fase D"
        upper.contains("PAKET B") -> "Pendidikan Kesetaraan SMP • Fase D"
        upper.contains("PAKET C 10") -> "Tingkat 5 / Derajat Mahir 1 • Fase E"
        upper.contains("PAKET C 11") -> "Tingkat 5 / Derajat Mahir 1 • Fase F"
        upper.contains("PAKET C 12") -> "Tingkat 6 / Derajat Mahir 2 • Fase F"
        upper.contains("PAKET C") -> "Pendidikan Kesetaraan SMA • Fase E–F"
        else -> "Program Pendidikan Kesetaraan"
    }
}

@Composable
fun RombelStudentsScreen(
    className: String? = null,
    onBack: (() -> Unit)? = null,
    onNavigateToStudentDetail: (ClassStudent) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: RombelStudentsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(className) {
        if (!className.isNullOrBlank() && className != uiState.className) {
            viewModel.loadStudents(className)
        }
    }

    val students = uiState.allStudents
    val isLoading = uiState.isLoading
    val errorMessage = uiState.errorMessage
    val searchQuery = uiState.searchQuery
    val filteredStudents = uiState.filteredStudents
    val selectedFilter = uiState.selectedClassFilter
    val maleCount = uiState.maleCount
    val femaleCount = uiState.femaleCount
    val isPrincipal = uiState.isPrincipal
    val isSupervisionMode = isPrincipal || (className != null && (className.equals("ALL", ignoreCase = true) || className.equals("SUPERVISION", ignoreCase = true)))
    var supervisionTab by remember(className) { mutableStateOf(if (isSupervisionMode) 0 else 1) }

    val isDark = LocalIsDarkTheme.current
    val screenBg = CosmicBlack
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerCardBg = if (isDark) Color(0xFF161618) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)

    val isPkbm = uiState.isPkbm
    val studentLabel = if (isPkbm) "Warga Belajar" else "Siswa"
    val studentShort = if (isPkbm) "WB" else "Siswa"
    val rombelSuffix = if (isPkbm) " Rombel PKBM" else " Rombel"
    val schoolDisplayName = uiState.schoolName.ifBlank { if (isPkbm) "PKBM" else "Sekolah" }

    val rombelCount = uiState.availableClasses.size
    val titleText = if (isSupervisionMode) {
        if (supervisionTab == 0) {
            if (isPrincipal) {
                "Supervisi ${rombelCount.takeIf { it > 0 } ?: 0}$rombelSuffix"
            } else {
                if (rombelCount > 0) "Supervisi $rombelCount Rombel Diampu" else "Supervisi Rombel Diampu"
            }
        } else if (selectedFilter == "ALL" || selectedFilter.isBlank()) {
            if (isPrincipal) "Pengawasan Seluruh $studentLabel" else "$studentLabel Rombel Diampu"
        } else {
            "$studentLabel ${formatClassName(selectedFilter)}"
        }
    } else "Rekap $studentLabel & Presensi"

    val subtitleText = if (isSupervisionMode) {
        if (supervisionTab == 0) {
            if (isPrincipal) {
                "$rombelCount Rombel Belajar • ${students.size} $studentLabel Terdaftar"
            } else {
                "$rombelCount Rombel Diampu • ${students.size} $studentLabel Terdaftar"
            }
        } else if (selectedFilter == "ALL" || selectedFilter.isBlank()) {
            if (isPrincipal) {
                "${students.size} $studentLabel Terdaftar • $schoolDisplayName"
            } else {
                "${students.size} $studentLabel • $rombelCount Rombel Diampu"
            }
        } else {
            "${filteredStudents.size} $studentShort ($maleCount L • $femaleCount P) • ${formatClassName(selectedFilter)}"
        }
    } else if (selectedFilter == "ALL" || selectedFilter.isBlank()) {
        if (filteredStudents.isNotEmpty()) "Semua Rombel Diampu • ${filteredStudents.size} $studentShort ($maleCount L • $femaleCount P)"
        else "Semua Rombel Diampu"
    } else {
        if (filteredStudents.isNotEmpty()) "${formatClassName(selectedFilter)} • ${filteredStudents.size} $studentShort ($maleCount L • $femaleCount P)"
        else formatClassName(selectedFilter)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        // Executive TopBar
        ExecutiveTopBar(
            title = titleText,
            subtitle = subtitleText,
            onBack = onBack,
        )

        // ── EDITORIAL UNDERLINE TAB CONTROL (Supervisi Rombel vs Seluruh WB) ──
        if (isSupervisionMode) {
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
                    val tab0Selected = supervisionTab == 0
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { supervisionTab = 0 }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = if (tab0Selected) TeacherNeon else textTertiary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (isPrincipal) {
                                    "Supervisi ${rombelCount.takeIf { it > 0 } ?: 13} Rombel"
                                } else {
                                    if (rombelCount > 0) "Supervisi $rombelCount Rombel" else "Rombel Diampu"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = if (tab0Selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (tab0Selected) TeacherNeon else textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (tab0Selected) TeacherNeon else Color.Transparent),
                        )
                    }

                    val tab1Selected = supervisionTab == 1
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { supervisionTab = 1 }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = null,
                                tint = if (tab1Selected) TeacherNeon else textTertiary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "$studentLabel (${students.size})",
                                fontSize = 12.5.sp,
                                fontWeight = if (tab1Selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (tab1Selected) TeacherNeon else textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (tab1Selected) TeacherNeon else Color.Transparent),
                        )
                    }
                }
                HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
            }
            Spacer(Modifier.height(6.dp))
        }

        PullRefreshContainer(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadStudents(selectedFilter, isPullRefresh = true) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (isSupervisionMode && supervisionTab == 0) {
                RombelSupervisionView(
                    classes = uiState.availableClasses,
                    students = students,
                    isLoading = isLoading,
                    isPrincipal = isPrincipal,
                    isPkbm = isPkbm,
                    onRombelClick = { rombelName ->
                        viewModel.selectClassFilter(rombelName)
                        supervisionTab = 1
                    }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

            // Active Class Filter Notification Banner
            if (isSupervisionMode && selectedFilter != "ALL" && selectedFilter.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = cardBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, TeacherNeon.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(TeacherNeon)
                            )
                            Text(
                                text = "Menampilkan: ${formatClassName(selectedFilter)} (${filteredStudents.size} $studentShort)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TeacherNeon
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isPrincipal) {
                                    "Ke ${rombelCount.takeIf { it > 0 } ?: 13} Rombel"
                                } else {
                                    if (rombelCount > 0) "Ke $rombelCount Rombel" else "Ke Rombel"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonBlue,
                                modifier = Modifier.clickable { supervisionTab = 0 }
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Reset Filter",
                                tint = TextTertiary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { viewModel.selectClassFilter("ALL") }
                            )
                        }
                    }
                }
            }

            // ── 1. FILTER TABS KELAS DIAMPU ───────────────────────────────────────
        if (uiState.availableClasses.isNotEmpty()) {
            val isDark = LocalIsDarkTheme.current
            val teacherAccent = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
            val classAccent = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
            val inactiveBg = if (isDark) Color(0xFF141417) else Color.White
            val inactiveBorder = if (isDark) Color(0xFF232326) else Color(0xFFE2E8F0)
            val inactiveText = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Chip "Semua Kelas"
                item {
                    val isAllSelected = selectedFilter == "ALL" || selectedFilter.isBlank()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isAllSelected) teacherAccent.copy(alpha = if (isDark) 0.16f else 0.10f) else inactiveBg)
                            .border(
                                width = 1.dp,
                                color = if (isAllSelected) teacherAccent.copy(alpha = if (isDark) 0.55f else 0.45f) else inactiveBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectClassFilter("ALL") }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Semua Kelas (${students.size})",
                            fontSize = 12.sp,
                            fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isAllSelected) teacherAccent else inactiveText
                        )
                    }
                }

                // Chips per kelas
                items(uiState.availableClasses) { cls ->
                    val isSelected = selectedFilter.equals(cls.name, ignoreCase = true)
                    val countForClass = students.count { it.className.equals(cls.name, ignoreCase = true) }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) classAccent.copy(alpha = if (isDark) 0.16f else 0.10f) else inactiveBg)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) classAccent.copy(alpha = if (isDark) 0.55f else 0.45f) else inactiveBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectClassFilter(cls.name) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${formatClassName(cls.name)} ($countForClass)",
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) classAccent else inactiveText
                        )
                    }
                }
            }
        }

        // ── 2. EXECUTIVE METRICS OR ROLL CALL BAR ───────────────────────────
        if (isSupervisionMode) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AttendanceCountPill(
                        label = "Total $studentShort",
                        count = filteredStudents.size,
                        color = NeonBlue,
                        modifier = Modifier.weight(1f)
                    )
                    AttendanceCountPill(
                        label = "Laki-laki",
                        count = maleCount,
                        color = TeacherNeon,
                        modifier = Modifier.weight(1f)
                    )
                    AttendanceCountPill(
                        label = "Perempuan",
                        count = femaleCount,
                        color = AccentNeonPink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Counters
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AttendanceCountPill(label = "H", count = uiState.hadirCount, color = NeonSuccess)
                        AttendanceCountPill(label = "S", count = uiState.sakitCount, color = NeonBlue)
                        AttendanceCountPill(label = "I", count = uiState.izinCount, color = NeonWarning)
                        AttendanceCountPill(label = "A", count = uiState.alpaCount, color = NeonError)
                    }

                    // Right: Batch Action Buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.markAllPresent() },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonSuccess),
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, NeonSuccess.copy(alpha = 0.6f)),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hadir Semua", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.saveAttendance { message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !uiState.isSavingAttendance && filteredStudents.isNotEmpty(),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TeacherNeon, contentColor = Color.White),
                            modifier = Modifier.height(32.dp)
                        ) {
                            if (uiState.isSavingAttendance) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Simpan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // ── 3. MINIMALIST SEARCH BAR ─────────────────────────────────────────
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Cari nama, NISN, atau kelas...",
                        fontSize = 12.sp,
                        color = TextTertiary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = innerCardBg,
                    unfocusedContainerColor = innerCardBg,
                    focusedBorderColor = NeonBlue.copy(alpha = 0.65f),
                    unfocusedBorderColor = innerCardBorder,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )
        }

        // ── 4. CONTENT ───────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                isLoading && students.isEmpty() -> {
                    com.schoolos.android.core.designsystem.ShimmerList(
                        count = 6,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
                errorMessage != null && students.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(NeonError.copy(alpha = 0.1f))
                                    .border(0.5.dp, NeonError.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = NeonError,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "Gagal Memuat Data",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = errorMessage,
                                fontSize = 12.sp,
                                color = TextTertiary,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                            Surface(
                                onClick = { viewModel.loadStudents(selectedFilter) },
                                shape = RoundedCornerShape(8.dp),
                                color = cardBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder)
                            ) {
                                Text(
                                    text = "Coba Lagi",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
                filteredStudents.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(innerCardBg)
                                    .border(1.dp, innerCardBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = TextTertiary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = if (searchQuery.isNotBlank()) "Siswa Tidak Ditemukan" else "Belum Ada Siswa",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (searchQuery.isNotBlank())
                                    "Tidak ada siswa yang cocok dengan \"$searchQuery\"."
                                else
                                    "Belum ada siswa terdaftar di pilihan rombel ini.",
                                fontSize = 12.sp,
                                color = TextTertiary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(filteredStudents, key = { _, s -> s.id }) { _, student ->
                            val currentStatus = uiState.attendanceMap[student.id] ?: "present"
                            StudentAttendanceCard(
                                student = student,
                                currentStatus = currentStatus,
                                isSupervisionMode = isSupervisionMode,
                                onStatusChange = { newStatus ->
                                    viewModel.setStudentAttendance(student.id, newStatus)
                                },
                                onClick = { onNavigateToStudentDetail(student) }
                            )
                        }
                    }
                }
            }
        }
    }
}
}
}
}

@Composable
private fun AttendanceCountPill(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(0.5.dp, color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$label: $count",
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Modern interactive student row with class badge and quick attendance toggle (Hadir, Sakit, Izin, Alpa).
 */
@Composable
private fun StudentAttendanceCard(
    student: ClassStudent,
    currentStatus: String,
    isSupervisionMode: Boolean = false,
    onStatusChange: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFemale = student.gender?.trim()?.uppercase() == "P"
    val genderLabel = if (isFemale) "P" else "L"
    val initial = student.fullName.firstOrNull()?.toString()?.uppercase() ?: "?"

    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF232326) else Color(0xFFE2E8F0)
    val innerCardBg = if (isDark) Color(0xFF1B1B1E) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF2E2E32) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textTertiary = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Top Section: Info & Class Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(innerCardBg)
                        .border(1.dp, innerCardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                }

                Spacer(Modifier.width(10.dp))

                // Name & details (takes full available space cleanly)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = student.fullName,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "NISN: ${student.nisn?.takeIf { it.isNotBlank() } ?: "—"} • Jenis Kelamin: $genderLabel",
                        fontSize = 11.sp,
                        color = TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(10.dp))

                // Class Badge Chip (consistently aligned in a neat column on the right)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(TeacherNeon.copy(alpha = 0.12f))
                        .border(0.5.dp, TeacherNeon.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formatClassName(student.className),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonBlue
                    )
                }

                Spacer(Modifier.width(8.dp))

                // Detail indicator
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Detail",
                    tint = TextTertiary,
                    modifier = Modifier.size(14.dp)
                )
            }

            // Bottom Section: Quick Attendance Segmented Selector (H | S | I | A) - Excluded in supervision mode
            if (!isSupervisionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(innerCardBg)
                    .border(1.dp, innerCardBorder, RoundedCornerShape(12.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AttendanceStatusOption(
                    label = "Hadir",
                    shortLabel = "H",
                    isSelected = currentStatus.equals("present", ignoreCase = true) || currentStatus.equals("HADIR", ignoreCase = true),
                    activeColor = NeonSuccess,
                    onClick = { onStatusChange("present") },
                    modifier = Modifier.weight(1f)
                )
                AttendanceStatusOption(
                    label = "Sakit",
                    shortLabel = "S",
                    isSelected = currentStatus.equals("sick", ignoreCase = true) || currentStatus.equals("SAKIT", ignoreCase = true),
                    activeColor = NeonBlue,
                    onClick = { onStatusChange("sick") },
                    modifier = Modifier.weight(1f)
                )
                AttendanceStatusOption(
                    label = "Izin",
                    shortLabel = "I",
                    isSelected = currentStatus.equals("excused", ignoreCase = true) || currentStatus.equals("IZIN", ignoreCase = true),
                    activeColor = NeonWarning,
                    onClick = { onStatusChange("excused") },
                    modifier = Modifier.weight(1f)
                )
                AttendanceStatusOption(
                    label = "Alpa",
                    shortLabel = "A",
                    isSelected = currentStatus.equals("absent", ignoreCase = true) || currentStatus.equals("ALPA", ignoreCase = true),
                    activeColor = NeonError,
                    onClick = { onStatusChange("absent") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
}

@Composable
private fun AttendanceStatusOption(
    label: String,
    shortLabel: String,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = shortLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = if (isSelected) Color.White else TextTertiary
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.White else TextTertiary
            )
        }
    }
}

@Composable
private fun RombelSupervisionView(
    classes: List<com.schoolos.android.domain.model.AcademicClass>,
    students: List<ClassStudent>,
    isLoading: Boolean,
    isPrincipal: Boolean = false,
    isPkbm: Boolean = true,
    onRombelClick: (String) -> Unit,
) {
    val studentShort = if (isPkbm) "WB" else "Siswa"
    val studentLabel = if (isPkbm) "Warga Belajar" else "Siswa"

    if (isLoading && classes.isEmpty()) {
        com.schoolos.android.core.designsystem.ShimmerList(
            count = 6,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
        return
    }

    val tierOrder = listOf(
        "PAKET A (Setara SD • Fase A–C)",
        "PAKET B (Setara SMP • Fase D)",
        "PAKET C (Setara SMA • Fase E–F)",
        "Rombongan Belajar Kesetaraan",
    )
    val grouped = classes.groupBy { getRombelPackageTier(it.name) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Summary Header Hero
        item {
            val isDark = LocalIsDarkTheme.current
            val cardBg = if (isDark) Color(0xFF111113) else Color.White
            val cardBorder = if (isDark) Color(0xFF232326) else Color(0xFFE2E8F0)
            val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(TeacherNeon.copy(alpha = 0.12f))
                                .border(0.5.dp, TeacherNeon.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = if (isPrincipal) "DIREKTORI SUPERVISI ROMBEL" else "DIREKTORI ROMBEL DIAMPU",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = TeacherNeon,
                                letterSpacing = 0.5.sp,
                            )
                        }

                        Text(
                            text = if (isPrincipal) "${classes.size} Rombel Terdaftar" else "${classes.size} Rombel Diampu",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AttendanceCountPill(
                            label = "Total $studentShort",
                            count = students.size,
                            color = NeonBlue,
                            modifier = Modifier.weight(1f),
                        )
                        AttendanceCountPill(
                            label = "Laki-laki",
                            count = students.count { it.gender?.trim()?.uppercase() == "L" },
                            color = TeacherNeon,
                            modifier = Modifier.weight(1f),
                        )
                        AttendanceCountPill(
                            label = "Perempuan",
                            count = students.count { it.gender?.trim()?.uppercase() == "P" },
                            color = AccentNeonPink,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Tiers
        for (tier in tierOrder) {
            val rombelsInTier = grouped[tier] ?: continue
            if (rombelsInTier.isEmpty()) continue

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tier.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TeacherNeon,
                        letterSpacing = 0.5.sp,
                    )
                    Text(
                        text = "${rombelsInTier.size} Rombel",
                        fontSize = 11.sp,
                        color = TextTertiary,
                    )
                }
            }

            items(rombelsInTier, key = { it.id }) { cls ->
                val clsStudents = students.filter { it.className.equals(cls.name, ignoreCase = true) }
                val mCount = clsStudents.count { it.gender?.trim()?.uppercase() == "L" }
                val fCount = clsStudents.count { it.gender?.trim()?.uppercase() == "P" }

                val isDark = LocalIsDarkTheme.current
                val cardBg = if (isDark) Color(0xFF111113) else Color.White
                val cardBorder = if (isDark) Color(0xFF232326) else Color(0xFFE2E8F0)
                val innerCardBg = if (isDark) Color(0xFF1B1B1E) else Color(0xFFF8FAFC)
                val innerCardBorder = if (isDark) Color(0xFF2E2E32) else Color(0xFFE2E8F0)
                val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
                val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                val textTertiary = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRombelClick(cls.name) },
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, cardBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(innerCardBg)
                                    .border(1.dp, innerCardBorder, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = TeacherNeon,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = formatClassName(cls.name),
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = getRombelLevelAndFase(cls.name),
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(NeonBlue.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = "${clsStudents.size} $studentShort",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonBlue,
                                        )
                                    }
                                    Text(
                                        text = "$mCount L • $fCount P",
                                        fontSize = 10.sp,
                                        color = TextTertiary,
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Buka Siswa",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TeacherNeon,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TeacherNeon,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
