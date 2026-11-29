package com.schoolos.android.feature.grades

import com.schoolos.android.core.R as CoreR
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolos.android.core.common.DapodikPeriod
import com.schoolos.android.core.designsystem.*
import com.schoolos.android.domain.model.SubjectGradeDetail
import com.schoolos.android.domain.model.WeightComponent
import java.util.Locale

@Composable
fun StudentGradeDetailContent(
    detail: SubjectGradeDetail,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerBg = if (isDark) Color(0xFF16171C) else Color(0xFFF8FAFC)
    val innerBorder = if (isDark) Color(0xFF24262E) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val blueAccent = StudentNeon
    val successColor = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val warningColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val dangerColor = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Ringkasan, 1: Komponen, 2: Panduan

    val score = detail.summary.finalScore
    val letter = detail.summary.letterGrade
    val kktp = detail.summary.passingThreshold
    val kktpDiff = score - kktp
    val isPassing = detail.summary.isPassed
    val hasGrades = score > 0.0
    val scoreDisplayColor = when {
        !hasGrades -> blueAccent
        isPassing -> successColor
        else -> warningColor
    }

    val statusCalloutTitle = when {
        !hasGrades -> "Menunggu evaluasi"
        isPassing -> "Kompeten & Tuntas (+${String.format(Locale.US, "%.1f", kktpDiff)} dari KKTP)"
        else -> "Perlu penguatan modul (${String.format(Locale.US, "%.1f", kktpDiff)} dari KKTP)"
    }
    val statusCalloutDesc = when {
        !hasGrades -> "Komponen penilaian sedang dalam proses evaluasi oleh tutor pengampu."
        isPassing -> "Capaian pembelajaran telah memenuhi kriteria ketuntasan tujuan pembelajaran (KKTP)."
        else -> "Capaian saat ini berada di bawah target KKTP (${kktp.toInt()}). Konsultasikan penguatan modul dengan tutor."
    }

    val periodLines = remember {
        DapodikPeriod.getFullPeriodLabel().replace(" • ", "\n")
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // ── 1. EDITORIAL HEADER BLOCK ─────────────────────────────────────────
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "DETAIL NILAI MATA PELAJARAN",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = textTertiary,
            )
            Text(
                text = detail.summary.subjectName,
                fontSize = 27.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                color = blueAccent,
            )
            Text(
                text = periodLines,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = textSecondary,
            )
        }

        // ── 2. 3-TAB UNDERLINE SELECTOR ───────────────────────────────────────
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                listOf("Ringkasan", "Komponen", "Panduan").forEachIndexed { idx, label ->
                    val isSelected = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .clickable { selectedTab = idx }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) blueAccent else textSecondary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isSelected) blueAccent else Color.Transparent),
                        )
                    }
                }
            }
            HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
        }

        // ── 3. SKOR AKHIR BERBOBOT CARD (Ringkasan & Komponen) ────────────────
        if (selectedTab == 0 || selectedTab == 1) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "SKOR AKHIR BERBOBOT",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = textTertiary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = String.format(Locale.US, "%.1f", score).replace('.', ','),
                                    fontSize = 40.sp,
                                    lineHeight = 42.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-1.5).sp,
                                    color = scoreDisplayColor,
                                )
                                Text(
                                    text = " / 100",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textSecondary,
                                    modifier = Modifier.padding(bottom = 5.dp),
                                )
                            }
                            Text(
                                text = if (hasGrades) "${detail.summary.gradedComponentCount} komponen dinilai" else "Belum ada catatan nilai",
                                fontSize = 12.sp,
                                color = textSecondary,
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Predikat",
                                    fontSize = 12.sp,
                                    color = textSecondary,
                                )
                                Text(
                                    text = letter.ifBlank { "—" },
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = blueAccent,
                                )
                            }
                            Text(
                                text = "Target KKTP: ${kktp.toInt()}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = blueAccent,
                            )
                        }
                    }

                    // Progress track + threshold caption
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val fillFrac = (score / 100.0).coerceIn(0.0, 1.0).toFloat()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isDark) Color(0xFF23252E) else Color(0xFFE2E8F0)),
                        ) {
                            if (fillFrac > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fillFrac)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(scoreDisplayColor),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", score).replace('.', ',')} / 100",
                                fontSize = 11.sp,
                                color = textSecondary,
                            )
                            Text(
                                text = "Target ketuntasan ${kktp.toInt()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = blueAccent,
                            )
                        }
                    }

                    // Evaluation Info Callout Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = innerBg,
                        border = BorderStroke(0.8.dp, innerBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = scoreDisplayColor,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(top = 1.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = statusCalloutTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scoreDisplayColor,
                                )
                                Text(
                                    text = statusCalloutDesc,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // ── 4. RINCIAN KOMPONEN NILAI SECTION ─────────────────────────────
            val totalWeight = detail.weightBreakdown.sumOf { it.weightPercentage }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Rincian komponen nilai",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary,
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = innerBg,
                        border = BorderStroke(0.8.dp, innerBorder),
                    ) {
                        Text(
                            text = "Bobot ${totalWeight.toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = textSecondary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = "Bobot kurikulum & kontribusi poin akhir",
                    fontSize = 12.sp,
                    color = textSecondary,
                )

                if (detail.weightBreakdown.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(blueAccent.copy(alpha = if (isDark) 0.14f else 0.10f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(id = CoreR.drawable.ic_modern_tasks),
                                    contentDescription = null,
                                    tint = blueAccent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            Text(
                                text = "Komponen penilaian\nsedang berjalan",
                                fontSize = 19.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = blueAccent,
                            )

                            Text(
                                text = "Guru mata pelajaran sedang mempersiapkan rubrik tugas, kuis, dan ujian untuk periode ini. Rincian nilai dan persentase bobot akan tampil otomatis di sini setelah dipublikasikan.",
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = textSecondary,
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = CoreR.drawable.ic_modern_check_circle),
                                    contentDescription = null,
                                    tint = blueAccent,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "Bobot kurikulum terstandar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = blueAccent,
                                )
                            }
                        }
                    }
                } else {
                    detail.weightBreakdown.forEach { component ->
                        GradeBreakdownCardItem(component = component)
                    }
                }
            }
        }

        // ── 5. ANALISIS PERFORMA BELAJAR (Ringkasan & Panduan) ────────────────
        if (selectedTab == 0 || selectedTab == 2) {
            val gradedCount = detail.summary.gradedComponentCount
            val totalCount = detail.summary.componentCount
            val compText = if (totalCount > 0) "$gradedCount dari $totalCount Dinilai" else "Belum dinilai"
            val pctText = "${detail.summary.completionPercentage.toInt()}% lengkap"
            val kktpStatusText = when {
                !hasGrades -> "Dalam proses"
                isPassing -> "Tuntas KKTP"
                else -> "Perlu penguatan"
            }
            val kktpStatusColor = when {
                !hasGrades -> blueAccent
                isPassing -> successColor
                else -> warningColor
            }
            val tipText = when {
                isPassing -> "Pertahankan konsistensi performa pada tugas mandiri dan penilaian modul untuk mengoptimalkan capaian belajar."
                hasGrades -> "Tingkatkan nilai komponen yang masih belum optimal. Hubungi tutor pengampu modul untuk bimbingan penguatan."
                else -> "Pantau modul pembelajaran dan penugasan secara berkala untuk mempersiapkan evaluasi capaian belajar."
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Analisis performa belajar",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary,
                    )
                    Icon(
                        painter = painterResource(id = CoreR.drawable.ic_modern_grades),
                        contentDescription = null,
                        tint = blueAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = "Ringkasan evaluasi capaian semester aktif",
                    fontSize = 12.sp,
                    color = textSecondary,
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        GradeKeyValueRow("Komponen", compText, blueAccent, textSecondary)
                        HorizontalDivider(color = cardBorder, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))
                        GradeKeyValueRow("Progres", pctText, blueAccent, textSecondary)
                        HorizontalDivider(color = cardBorder, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))
                        GradeKeyValueRow("Ketuntasan", kktpStatusText, kktpStatusColor, textSecondary)

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
                        Spacer(Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = blueAccent,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 1.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Rekomendasi akademik",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blueAccent,
                                )
                                Text(
                                    text = tipText,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // ── 6. PEDOMAN SKALA PENILAIAN ────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pedoman skala penilaian",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                )
                Text(
                    text = "Rentang nilai & target ketuntasan",
                    fontSize = 12.sp,
                    color = textSecondary,
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        GradeScaleListRow("A", "85–100", "Sangat Baik", blueAccent, isDark, textSecondary)
                        HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
                        GradeScaleListRow("B", "75–84", "Baik (KKTP)", successColor, isDark, textSecondary)
                        HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
                        GradeScaleListRow("C", "65–74", "Cukup", warningColor, isDark, textSecondary)
                        HorizontalDivider(color = cardBorder, thickness = 0.8.dp)
                        GradeScaleListRow("D", "<65", "Perlu Penguatan", dangerColor, isDark, textSecondary)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = textTertiary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Nilai akan tampil setelah hasil evaluasi dipublikasikan.",
                        fontSize = 11.sp,
                        color = textTertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun GradeKeyValueRow(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = labelColor,
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
        )
    }
}

@Composable
private fun GradeScaleListRow(
    letter: String,
    range: String,
    desc: String,
    accentColor: Color,
    isDark: Boolean,
    textSecondary: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = if (isDark) 0.16f else 0.11f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                )
            }
            Text(
                text = range,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
        }
        Text(
            text = desc,
            fontSize = 12.5.sp,
            color = textSecondary,
        )
    }
}

@Composable
private fun GradeBreakdownCardItem(
    component: WeightComponent,
) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)
    val innerCardBg = if (isDark) Color(0xFF16171C) else Color(0xFFF8FAFC)
    val innerCardBorder = if (isDark) Color(0xFF24262E) else Color(0xFFE2E8F0)

    val name = component.name
    val weight = component.weightPercentage
    val rawScore = component.score ?: 0.0
    val maxRawScore = component.maxScore ?: 100.0
    val pct = if (maxRawScore > 0) (rawScore / maxRawScore).coerceIn(0.0, 1.0).toFloat() else 0f
    val contribution = if (maxRawScore > 0) (rawScore / maxRawScore) * weight else 0.0

    val lower = name.lowercase()
    val (iconRes: Int, accentColor: Color) = when {
        lower.contains("kuis") || lower.contains("quiz") || lower.contains("ulangan") ->
            Pair(CoreR.drawable.ic_modern_quiz, if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706))
        lower.contains("uts") || lower.contains("tengah") || lower.contains("mid") ->
            Pair(CoreR.drawable.ic_modern_grades, if (isDark) Color(0xFF34D399) else Color(0xFF059669))
        lower.contains("uas") || lower.contains("akhir") || lower.contains("pas") || lower.contains("pat") ->
            Pair(CoreR.drawable.ic_modern_graduation, StudentNeon)
        else ->
            Pair(CoreR.drawable.ic_modern_tasks, StudentNeon)
    }

    val successText = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val successBg = if (isDark) Color(0xFF064E3B).copy(alpha = 0.35f) else Color(0xFFECFDF5)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = if (isDark) 0.16f else 0.10f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column {
                        Text(
                            text = name,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Nilai Mentah: ${rawScore.toInt()} / ${maxRawScore.toInt()}",
                            fontSize = 11.5.sp,
                            color = textTertiary,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = if (isDark) 0.15f else 0.10f),
                    border = BorderStroke(0.8.dp, accentColor.copy(alpha = if (isDark) 0.4f else 0.25f)),
                ) {
                    Text(
                        text = "Bobot: ${weight.toInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${(pct * 100).toInt()}%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = textPrimary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "capaian",
                        fontSize = 11.5.sp,
                        color = textTertiary,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = successBg,
                ) {
                    Text(
                        text = "+${String.format(Locale.US, "%.1f", contribution)} Poin Akhir",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = successText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(innerCardBg)
                    .border(0.5.dp, innerCardBorder, CircleShape),
            ) {
                if (pct > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(pct)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(accentColor, accentColor.copy(alpha = 0.8f)),
                                ),
                            ),
                    )
                }
            }
        }
    }
}
