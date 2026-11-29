package com.schoolos.android.feature.notifications

import com.schoolos.android.core.designsystem.LocalIsDarkTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.schoolos.android.core.designsystem.CosmicBlack
import com.schoolos.android.core.designsystem.CosmicNavy
import com.schoolos.android.core.designsystem.CosmicSurface
import com.schoolos.android.core.designsystem.CosmicSurface2
import com.schoolos.android.core.designsystem.CustomBackButton
import com.schoolos.android.core.designsystem.EmptyState
import com.schoolos.android.core.designsystem.ErrorState
import com.schoolos.android.core.designsystem.ExecutiveHeroSurface
import com.schoolos.android.core.designsystem.ExecutiveTopBar
import com.schoolos.android.core.designsystem.GlassBorder
import com.schoolos.android.core.designsystem.GlassBorder2
import com.schoolos.android.core.designsystem.LoadingState
import com.schoolos.android.core.designsystem.NeonBlue
import com.schoolos.android.core.designsystem.NeonError
import com.schoolos.android.core.designsystem.NeonSuccess
import com.schoolos.android.core.designsystem.NeonWarning
import com.schoolos.android.core.designsystem.ParentNeon
import com.schoolos.android.core.designsystem.PullRefreshContainer
import com.schoolos.android.core.designsystem.StudentNeon
import com.schoolos.android.core.designsystem.TeacherNeon
import com.schoolos.android.core.designsystem.TextPrimary
import com.schoolos.android.core.designsystem.TextSecondary
import com.schoolos.android.core.designsystem.TextTertiary
import com.schoolos.android.domain.model.Notification
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationListScreen(
    onBack: (() -> Unit)? = null,
    onNotificationClick: (Notification) -> Unit = {},
    viewModel: NotificationListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val isParent  = com.schoolos.android.core.auth.isParentRole(state.userRole)
    val isTeacher = com.schoolos.android.core.auth.isTeacherRole(state.userRole)
    val child = if (state.childName.isNotBlank()) state.childName else "Anak"

    var selectedFilter by remember { mutableStateOf("Semua") }

    val filterOptions = listOf("Semua", "Tugas & Kuis", "Nilai Akademik", "Materi & Kelas", "Pengumuman")

    val filteredNotifications = remember(state.notifications, selectedFilter) {
        when (selectedFilter) {
            "Tugas & Kuis" -> state.notifications.filter {
                val t = it.notificationType.lowercase()
                t.contains("assignment") || t.contains("quiz") || t.contains("tugas") || t.contains("kuis")
            }
            "Nilai Akademik" -> state.notifications.filter {
                val t = it.notificationType.lowercase()
                t.contains("grade") || t.contains("assessment") || t.contains("nilai")
            }
            "Materi & Kelas" -> state.notifications.filter {
                val t = it.notificationType.lowercase()
                t.contains("lesson") || t.contains("session") || t.contains("material") || t.contains("progress")
            }
            "Pengumuman" -> state.notifications.filter {
                val t = it.notificationType.lowercase()
                !t.contains("assignment") && !t.contains("quiz") && !t.contains("grade") &&
                        !t.contains("assessment") && !t.contains("lesson") && !t.contains("session")
            }
            else -> state.notifications
        }
    }

    Scaffold(
        containerColor = CosmicBlack,
        topBar = {
            ExecutiveTopBar(
                title = "Pusat Notifikasi",
                subtitle = if (state.unreadCount > 0) "${state.unreadCount} belum dibaca" else "Semua notifikasi dibaca",
                onBack = onBack,
                actions = {
                    if (state.unreadCount > 0) {
                        IconButton(
                            onClick = { viewModel.markAllRead() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.DoneAll,
                                contentDescription = "Tandai Semua Dibaca",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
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
                    ErrorState(message = state.error!!, onRetry = viewModel::refresh)
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {

                        // ── 2. ROLE SUMMARY BANNER ───────────────────────────
                        item {
                            NotificationHeroCard(
                                isTeacher = isTeacher,
                                isParent = isParent,
                                childName = child,
                                unreadCount = state.unreadCount,
                                totalCount = state.notifications.size
                            )
                        }

                        // ── 3. CATEGORY FILTER CHIPS ─────────────────────────
                        item {
                            val isDark = LocalIsDarkTheme.current
                            val accentColor = when {
                                isTeacher -> TeacherNeon
                                isParent -> ParentNeon
                                else -> StudentNeon
                            }
                            val textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF64748B)

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                items(filterOptions) { filter ->
                                    val isSelected = filter == selectedFilter
                                    val count = remember(state.notifications, filter) {
                                        when (filter) {
                                            "Tugas & Kuis" -> state.notifications.count {
                                                val t = it.notificationType.lowercase()
                                                t.contains("assignment") || t.contains("quiz") || t.contains("tugas") || t.contains("kuis")
                                            }
                                            "Nilai Akademik" -> state.notifications.count {
                                                val t = it.notificationType.lowercase()
                                                t.contains("grade") || t.contains("assessment") || t.contains("nilai")
                                            }
                                            "Materi & Kelas" -> state.notifications.count {
                                                val t = it.notificationType.lowercase()
                                                t.contains("lesson") || t.contains("session") || t.contains("material") || t.contains("progress")
                                            }
                                            "Pengumuman" -> state.notifications.count {
                                                val t = it.notificationType.lowercase()
                                                !t.contains("assignment") && !t.contains("quiz") && !t.contains("grade") &&
                                                        !t.contains("assessment") && !t.contains("lesson") && !t.contains("session")
                                            }
                                            else -> state.notifications.size
                                        }
                                    }

                                    val chipBg = if (isSelected) accentColor else (if (isDark) Color(0xFF141417) else Color.White)
                                    val chipBorder = if (isSelected) accentColor else (if (isDark) Color(0xFF232326) else Color(0xFFE2E8F0))
                                    val chipTextColor = if (isSelected) Color.White else textSecondary
                                    val badgeBg = if (isSelected) Color.White.copy(alpha = 0.22f) else (if (isDark) Color(0xFF1F1F23) else Color(0xFFF1F5F9))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(chipBg)
                                            .border(
                                                1.dp,
                                                chipBorder,
                                                RoundedCornerShape(12.dp),
                                            )
                                            .clickable { selectedFilter = filter }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                filter,
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = chipTextColor,
                                            )
                                            if (count > 0) {
                                                Spacer(Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(badgeBg)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        count.toString(),
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = chipTextColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ── 4. NOTIFICATION LIST OR EMPTY STATE ───────────────
                        if (filteredNotifications.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 40.dp),
                                        contentAlignment = Alignment.Center
                                ) {
                                    EmptyState(
                                        message = if (selectedFilter != "Semua") "Tidak ada notifikasi dalam kategori $selectedFilter"
                                        else if (isTeacher) "Belum ada aktivitas baru dari kelas"
                                        else if (isParent) "Belum ada notifikasi untuk $child"
                                        else "Belum ada notifikasi baru",
                                        icon = Icons.Default.Notifications
                                    )
                                }
                            }
                        } else {
                            items(filteredNotifications, key = { it.id }) { notification ->
                                CosmicNotificationCard(
                                    notification = notification,
                                    onClick = {
                                        viewModel.markRead(notification.id)
                                        onNotificationClick(notification)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CosmicNotificationTopBar(
    onBack: (() -> Unit)?,
    unreadCount: Int,
    markingAll: Boolean,
    onMarkAllRead: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                CustomBackButton(onClick = onBack)
                Spacer(Modifier.width(12.dp))
            }
            Column {
                Text(
                    "Pusat Notifikasi",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = TextPrimary,
                    letterSpacing = (-0.5).sp
                )            
            }
        }
    }
}

@Composable
private fun NotificationHeroCard(
    isTeacher: Boolean,
    isParent: Boolean,
    childName: String,
    unreadCount: Int,
    totalCount: Int,
) {
    val isDark = LocalIsDarkTheme.current
    val heroAccent = when {
        isTeacher -> TeacherNeon
        isParent -> ParentNeon
        else -> StudentNeon
    }
    val lightGradient = when {
        isTeacher -> listOf(Color(0xFFFFFFFF), Color(0xFFF0FDF4), Color(0xFFDCFCE7))
        isParent -> listOf(Color(0xFFFFFFFF), Color(0xFFFFF1F2), Color(0xFFFFE4E6))
        else -> listOf(Color(0xFFFFFFFF), Color(0xFFF1F6FF), Color(0xFFE3ECFF))
    }
    val lightBorder = when {
        isTeacher -> Color(0xFFBBF7D0)
        isParent -> Color(0xFFFECDD3)
        else -> Color(0xFFDCE8FF)
    }

    ExecutiveHeroSurface(
        modifier = Modifier.fillMaxWidth(),
        accentColor = heroAccent,
        lightGradientColors = lightGradient,
        lightBorderColor = lightBorder,
        cornerRadius = 24.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF1B1D24) else Color.White,
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) Color(0xFF2A2D37) else (if (unreadCount > 0) NeonWarning else NeonSuccess).copy(alpha = 0.25f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (unreadCount > 0) NeonWarning else NeonSuccess)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (unreadCount > 0) "$unreadCount BELUM DIBACA" else "SEMUA SUDAH DIBACA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (unreadCount > 0) NeonWarning else NeonSuccess,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (isTeacher) "Pantau Seluruh Aktivitas Akademik & Pengumpulan Siswa"
                    else if (isParent) "Pemberitahuan Tugas, Nilai, & Kehadiran $childName"
                    else "Pantau Tugas, Materi, dan Hasil Penilaian Belajarmu",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    lineHeight = 19.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF1B1D24) else Color.White)
                    .border(0.8.dp, if (isDark) Color(0xFF2A2D37) else lightBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (unreadCount > 0) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                    contentDescription = null,
                    tint = if (unreadCount > 0) NeonWarning else heroAccent,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun CosmicNotificationCard(notification: Notification, onClick: () -> Unit) {
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) Color(0xFF111113) else Color.White
    val cardBorder = if (isDark) Color(0xFF1F1F23) else Color(0xFFE2E8F0)
    val innerIconBg = if (isDark) Color(0xFF16171C) else Color(0xFFF8FAFC)
    val innerIconBorder = if (isDark) Color(0xFF262830) else Color(0xFFE2E8F0)
    val icon = iconForType(notification.notificationType)
    val accentColor = colorForType(notification.notificationType)
    val isUnread = !notification.isRead
    val categoryLabel = labelForType(notification.notificationType)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            1.dp,
            if (isUnread) StudentNeon.copy(alpha = 0.42f) else cardBorder,
        ),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(innerIconBg)
                    .border(0.8.dp, innerIconBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor.copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            categoryLabel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            formatRelative(notification.createdAt),
                            fontSize = 10.sp,
                            color = TextTertiary,
                            fontWeight = FontWeight.Medium
                        )
                        if (isUnread) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(NeonError)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = notification.title,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = if (isUnread) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (notification.body.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = notification.body,
                        fontSize = 12.sp,
                        color = TextTertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 17.sp,
                    )
                }
            }
        }
    }
}



private fun labelForType(type: String): String = when {
    type.contains("assignment") || type.contains("tugas") -> "TUGAS"
    type.contains("quiz") || type.contains("kuis") -> "KUIS"
    type.contains("grade") || type.contains("assessment") || type.contains("nilai") -> "NILAI"
    type.contains("lesson") || type.contains("session") || type.contains("materi") -> "MATERI"
    type.contains("progress") -> "PROGRES"
    type.contains("achievement") -> "PENGHARGAAN"
    else -> "PENGUMUMAN"
}

private fun iconForType(type: String): ImageVector = when {
    type.contains("assignment") || type.contains("tugas") -> Icons.AutoMirrored.Filled.Assignment
    type.contains("quiz") || type.contains("kuis") -> Icons.Default.Quiz
    type.contains("grade") || type.contains("assessment") || type.contains("nilai") -> Icons.Default.Grade
    type.contains("lesson") || type.contains("session") || type.contains("materi") -> Icons.Default.Book
    type.contains("progress") -> Icons.AutoMirrored.Filled.TrendingUp
    type.contains("achievement") -> Icons.Default.EmojiEvents
    else -> Icons.Default.Notifications
}

@Composable
private fun colorForType(type: String): Color = when {
    type.contains("assignment") || type.contains("tugas") -> StudentNeon
    type.contains("quiz") || type.contains("kuis") -> NeonWarning
    type.contains("grade") || type.contains("assessment") || type.contains("nilai") -> NeonSuccess
    type.contains("lesson") || type.contains("session") || type.contains("materi") -> NeonBlue
    type.contains("progress") -> NeonBlue
    type.contains("achievement") -> StudentNeon
    else -> NeonError
}

private fun formatRelative(iso: String): String {
    return try {
        val instant = Instant.parse(iso)
        val now = Instant.now()
        val minutes = ChronoUnit.MINUTES.between(instant, now)
        val hours = ChronoUnit.HOURS.between(instant, now)
        val days = ChronoUnit.DAYS.between(instant, now)
        when {
            minutes < 1 -> "Baru saja"
            minutes < 60 -> "${minutes}m lalu"
            hours < 24 -> "${hours}j lalu"
            days < 7 -> "${days}h lalu"
            else -> {
                val zdt = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault())
                zdt.format(DateTimeFormatter.ofPattern("dd MMM"))
            }
        }
    } catch (_: Exception) {
        iso.substringBefore("T")
    }
}

private fun formatFullDate(iso: String): String {
    return try {
        val instant = Instant.parse(iso)
        val zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("Asia/Jakarta"))
        zdt.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy • HH:mm 'WIB'", Locale.forLanguageTag("id-ID")))
    } catch (_: Exception) {
        iso
    }
}
