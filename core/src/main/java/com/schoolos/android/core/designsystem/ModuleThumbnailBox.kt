package com.schoolos.android.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

private fun buildThumbnailCandidates(url: String?): List<String> {
    val normalized = url
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?.let { resolveServerMediaUrl(it) }
        ?.takeIf { it.isNotBlank() }
        ?: return emptyList()

    val ytMatch = Regex("""https?://(?:i\.ytimg\.com|img\.youtube\.com)/vi/([A-Za-z0-9_-]{8,16})/[^/?#]+""")
        .find(normalized)
        ?: return listOf(normalized)

    val vid = ytMatch.groupValues[1]
    return listOf(
        normalized,
        "https://i.ytimg.com/vi/$vid/hqdefault.jpg",
        "https://i.ytimg.com/vi/$vid/mqdefault.jpg",
    ).distinct()
}

/**
 * Shared landscape rounded thumbnail for Learning Material and Assignment list cards.
 * Uses Coil with disk/memory caching against the persisted `thumbnail_url` resolved once at publish
 * time, falling back cleanly to a domain-tinted icon tile when no thumbnail is present yet.
 */
@Composable
fun ModuleThumbnailBox(
    thumbnailUrl: String?,
    fallbackIconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    width: Dp = 112.dp,
    height: Dp = 76.dp,
    cornerRadius: Dp = 12.dp,
    showVideoPlayOverlay: Boolean = false,
) {
    val isDark = LocalIsDarkTheme.current
    val candidates = remember(thumbnailUrl) { buildThumbnailCandidates(thumbnailUrl) }
    var candidateIdx by remember(thumbnailUrl) { mutableIntStateOf(0) }
    val activeUrl = candidates.getOrNull(candidateIdx)

    val fallbackBg = if (isDark) Color(0xFF1A1B1F) else Color(0xFFF1F5F9)
    val fallbackBorder = if (isDark) Color(0xFF27272A) else Color(0xFFE2E8F0)
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(shape),
        shape = shape,
        color = fallbackBg,
        border = BorderStroke(1.dp, fallbackBorder),
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (activeUrl != null) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(activeUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    onError = {
                        if (candidateIdx + 1 < candidates.size) {
                            candidateIdx += 1
                        }
                    },
                    loading = {
                        ShimmerBox(modifier = Modifier.fillMaxSize(), shape = shape)
                    },
                    error = {
                        if (candidateIdx + 1 >= candidates.size) {
                            ThumbnailFallbackContent(
                                fallbackIconRes = fallbackIconRes,
                                accentColor = accentColor,
                                bg = fallbackBg,
                            )
                        } else {
                            ShimmerBox(modifier = Modifier.fillMaxSize(), shape = shape)
                        }
                    },
                )
            } else {
                ThumbnailFallbackContent(
                    fallbackIconRes = fallbackIconRes,
                    accentColor = accentColor,
                    bg = fallbackBg,
                )
            }

            if (showVideoPlayOverlay) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThumbnailFallbackContent(
    fallbackIconRes: Int,
    accentColor: Color,
    bg: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(accentColor.copy(alpha = 0.08f).let { tint ->
                Color(
                    red = bg.red * 0.85f + tint.red * 0.15f,
                    green = bg.green * 0.85f + tint.green * 0.15f,
                    blue = bg.blue * 0.85f + tint.blue * 0.15f,
                    alpha = 1f,
                )
            }),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = fallbackIconRes),
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(26.dp),
        )
    }
}
