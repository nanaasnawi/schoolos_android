package com.schoolos.android.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Custom compact slider-tune filter button pinned alongside horizontal filter tabs.
 * Highlights with [accentColor] and an indicator dot when a subject filter is active.
 */
@Composable
fun FilterTuneIconButton(
    hasActiveFilter: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val buttonBg = when {
        hasActiveFilter -> accentColor
        isDark -> Color(0xFF141417)
        else -> Color.White
    }
    val buttonBorder = when {
        hasActiveFilter -> accentColor
        isDark -> Color(0xFF232326)
        else -> Color(0xFFE2E8F0)
    }
    val iconTint = when {
        hasActiveFilter -> Color.White
        isDark -> Color(0xFFE4E4E7)
        else -> Color(0xFF334155)
    }

    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = buttonBg,
            border = BorderStroke(1.dp, buttonBorder),
            shadowElevation = 0.dp,
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val strokeW = 1.8.dp.toPx()
                    val y1 = size.height * 0.30f
                    val y2 = size.height * 0.70f

                    drawLine(
                        color = iconTint,
                        start = Offset(0f, y1),
                        end = Offset(size.width, y1),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = iconTint,
                        start = Offset(0f, y2),
                        end = Offset(size.width, y2),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = buttonBg,
                        radius = 2.6.dp.toPx(),
                        center = Offset(size.width * 0.32f, y1),
                    )
                    drawCircle(
                        color = iconTint,
                        radius = 2.4.dp.toPx(),
                        center = Offset(size.width * 0.32f, y1),
                        style = Stroke(width = strokeW),
                    )
                    drawCircle(
                        color = buttonBg,
                        radius = 2.6.dp.toPx(),
                        center = Offset(size.width * 0.68f, y2),
                    )
                    drawCircle(
                        color = iconTint,
                        radius = 2.4.dp.toPx(),
                        center = Offset(size.width * 0.68f, y2),
                        style = Stroke(width = strokeW),
                    )
                }
            }
        }

        if (hasActiveFilter) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF0A0A0C) else Color.White)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF59E0B))
            )
        }
    }
}

/**
 * Custom bottom-sheet subject filter replacing vanilla Android Material DropdownMenus.
 * Adapts cleanly to Light Slate and Obsidian Dark themes with custom option cards, live search
 * (when there are many subjects), active filter count indicator, and one-tap Reset.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectFilterBottomSheet(
    visible: Boolean,
    subjects: List<String>,
    selectedSubject: String?,
    accentColor: Color,
    title: String = "Filter Mata Pelajaran",
    subtitle: String = "Pilih mata pelajaran untuk menyaring daftar",
    onSelectSubject: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    val isDark = LocalIsDarkTheme.current
    val sheetBg = if (isDark) Color(0xFF111113) else Color.White
    val handleColor = if (isDark) Color(0xFF2E2E35) else Color(0xFFCBD5E1)
    val itemBg = if (isDark) Color(0xFF16161A) else Color(0xFFF8FAFC)
    val itemBorder = if (isDark) Color(0xFF242429) else Color(0xFFE2E8F0)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)
    val textTertiary = if (isDark) Color(0xFF71717A) else Color(0xFF94A3B8)

    var searchQuery by remember(visible) { mutableStateOf("") }
    val filteredSubjects = remember(subjects, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) subjects else subjects.filter { it.contains(q, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(handleColor)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = if (isDark) 0.16f else 0.11f))
                            .border(
                                1.dp,
                                accentColor.copy(alpha = 0.25f),
                                RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (!selectedSubject.isNullOrBlank()) {
                        Surface(
                            onClick = {
                                onSelectSubject(null)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = accentColor.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
                            shadowElevation = 0.dp,
                        ) {
                            Text(
                                text = "Reset",
                                color = accentColor,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = itemBg,
                        border = BorderStroke(1.dp, itemBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            if (subjects.size > 6) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(itemBg)
                        .border(1.dp, itemBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = textTertiary,
                        modifier = Modifier.size(17.dp),
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        cursorBrush = SolidColor(accentColor),
                        textStyle = TextStyle(color = textPrimary, fontSize = 13.5.sp),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Cari mata pelajaran...",
                                    color = textTertiary,
                                    fontSize = 13.sp,
                                )
                            }
                            inner()
                        },
                    )
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Bersihkan",
                            tint = textTertiary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { searchQuery = "" },
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                item(key = "__ALL__") {
                    val isAllSelected = selectedSubject.isNullOrBlank()
                    SubjectSheetOptionCard(
                        label = "Semua Mata Pelajaran",
                        badgeText = "${subjects.size} Mapel",
                        isSelected = isAllSelected,
                        accentColor = accentColor,
                        isDark = isDark,
                        defaultBg = itemBg,
                        defaultBorder = itemBorder,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        leadingIcon = true,
                        onClick = {
                            onSelectSubject(null)
                            onDismiss()
                        },
                    )
                }

                items(filteredSubjects, key = { it }) { subject ->
                    val isSelected = subject.equals(selectedSubject, ignoreCase = true)
                    SubjectSheetOptionCard(
                        label = subject,
                        badgeText = null,
                        isSelected = isSelected,
                        accentColor = accentColor,
                        isDark = isDark,
                        defaultBg = itemBg,
                        defaultBorder = itemBorder,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        leadingIcon = false,
                        onClick = {
                            onSelectSubject(if (isSelected) null else subject)
                            onDismiss()
                        },
                    )
                }

                if (filteredSubjects.isEmpty()) {
                    item(key = "__EMPTY__") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Mata pelajaran \"$searchQuery\" tidak ditemukan.",
                                fontSize = 12.5.sp,
                                color = textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectSheetOptionCard(
    label: String,
    badgeText: String?,
    isSelected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    defaultBg: Color,
    defaultBorder: Color,
    textPrimary: Color,
    textSecondary: Color,
    leadingIcon: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (isSelected) accentColor.copy(alpha = if (isDark) 0.14f else 0.08f) else defaultBg
    val border = if (isSelected) accentColor.copy(alpha = 0.55f) else defaultBorder

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, border),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (leadingIcon) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesomeMosaic,
                        contentDescription = null,
                        tint = if (isSelected) accentColor else textSecondary,
                        modifier = Modifier.size(17.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) accentColor else textSecondary.copy(alpha = 0.35f))
                    )
                }

                Text(
                    text = label,
                    color = if (isSelected) accentColor else textPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!badgeText.isNullOrBlank()) {
                    Text(
                        text = badgeText,
                        color = if (isSelected) accentColor else textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Terpilih",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact dismissible active-subject indicator displayed when the user filters a list screen
 * via [SubjectFilterBottomSheet].
 */
@Composable
fun ActiveSubjectFilterBanner(
    selectedSubject: String?,
    accentColor: Color,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (selectedSubject.isNullOrBlank()) return
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accentColor.copy(alpha = if (isDark) 0.14f else 0.09f))
            .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClear)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.MenuBook,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = "Mapel: $selectedSubject",
            color = accentColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Hapus filter mata pelajaran",
            tint = accentColor,
            modifier = Modifier.size(13.dp),
        )
    }
}

