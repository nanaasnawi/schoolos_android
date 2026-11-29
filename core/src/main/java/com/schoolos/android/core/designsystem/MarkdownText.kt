package com.schoolos.android.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.decode.DecodeResult
import coil.decode.Decoder
import coil.decode.ImageSource
import coil.decode.SvgDecoder
import coil.fetch.SourceResult
import coil.request.ImageRequest
import coil.request.Options
import coil.size.Scale
import okio.Buffer

/**
 * SVG-1.1 compatibility decoder wrapping Coil's [SvgDecoder].
 * Rewrites SVG 2 attributes such as `orient="auto-start-reverse"` (which crashes AndroidSVG 1.4
 * with `SVGParseException` when rendering marker arrows) into `orient="auto"` before decoding.
 */
class CompatSvgDecoder(
    private val source: SourceResult,
    private val options: Options,
) : Decoder {

    override suspend fun decode(): DecodeResult? {
        val rawUtf8 = source.source.source().use { it.readUtf8() }
        val sanitized = if (rawUtf8.contains("auto-start-reverse", ignoreCase = true)) {
            rawUtf8
                .replace("""orient="auto-start-reverse"""", """orient="auto"""")
                .replace("""orient='auto-start-reverse'""", """orient='auto'""")
        } else {
            rawUtf8
        }
        val buffer = Buffer().writeUtf8(sanitized)
        val wrappedSource = ImageSource(buffer, options.context)
        return SvgDecoder(
            source = wrappedSource,
            options = options,
            useViewBoundsAsIntrinsicSize = true,
        ).decode()
    }

    class Factory : Decoder.Factory {
        override fun create(
            result: SourceResult,
            options: Options,
            imageLoader: ImageLoader,
        ): Decoder? {
            val mime = result.mimeType.orEmpty()
            val isSvgMime = mime.contains("svg", ignoreCase = true)
            if (!isSvgMime) {
                val headerSnippet = runCatching {
                    val peek = result.source.source().peek()
                    val toRead = if (peek.request(4096L)) 4096L else peek.buffer.size
                    peek.readUtf8(toRead)
                }.getOrDefault("")
                if (!headerSnippet.contains("<svg", ignoreCase = true)) return null
            }
            return CompatSvgDecoder(result, options)
        }

        override fun equals(other: Any?): Boolean = other is Factory
        override fun hashCode(): Int = javaClass.hashCode()
    }
}

/**
 * Resolves relative `/uploads/...` media paths from the SchoolOS backend into absolute URLs
 * while keeping full URLs, `data:`, `content://`, and `file://` URIs untouched.
 */
fun resolveServerMediaUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank()) return ""
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("data:", ignoreCase = true) ||
        trimmed.startsWith("content://", ignoreCase = true) ||
        trimmed.startsWith("file://", ignoreCase = true)
    ) {
        return trimmed
    }
    val rawApi = com.schoolos.android.core.common.BuildConfig.API_BASE_URL.trimEnd('/')
    val rootBase = when {
        rawApi.endsWith("/api/v1") -> rawApi.removeSuffix("/api/v1").trimEnd('/')
        rawApi.endsWith("/api") -> rawApi.removeSuffix("/api").trimEnd('/')
        else -> rawApi
    }
    return when {
        trimmed.startsWith("/") -> "$rootBase$trimmed"
        trimmed.startsWith("uploads/", ignoreCase = true) -> "$rootBase/$trimmed"
        else -> "$rootBase/uploads/$trimmed"
    }
}

private val QUESTION_MD_IMAGE_REGEX = Regex("""!\[[^\]\n]*\]\(([^)\s]+)\)""")
private val QUESTION_DIAGRAM_TAG_REGEX = Regex("""\[(?:Diagram|Grafik|Bagan|Gambar|Chart):\s*[^\]\n]+\]""", RegexOption.IGNORE_CASE)

/**
 * Extracts a safe diagram/image URL embedded in question text (`![Diagram Soal](...)`)
 * and returns `(resolvedImageUrlOrNull, cleanedQuestionText)`.
 */
fun extractQuestionDiagramAndText(rawText: String, explicitImageUrl: String? = null): Pair<String?, String> {
    val firstMdUrl = QUESTION_MD_IMAGE_REGEX.find(rawText)?.groupValues?.getOrNull(1)?.trim()
    val chosenRaw = explicitImageUrl?.trim()?.takeIf { it.isNotBlank() } ?: firstMdUrl
    val resolved = chosenRaw
        ?.takeIf { !it.contains("unsplash.com", ignoreCase = true) }
        ?.let { resolveServerMediaUrl(it) }
        ?.takeIf { it.isNotBlank() }
    var cleanedText = QUESTION_MD_IMAGE_REGEX.replace(rawText, "").trim()
    if (!resolved.isNullOrBlank()) {
        cleanedText = QUESTION_DIAGRAM_TAG_REGEX.replace(cleanedText, "").replace(Regex("""\n{3,}"""), "\n\n").trim()
    }
    return resolved to cleanedText
}

/**
 * Cardless, natural-aspect question image/diagram renderer with unboxed full-screen pinch/pan zoom
 * and automatic high-resolution vector rendering inside the lightbox.
 */
@Composable
fun QuestionDiagramCard(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    maxHeight: Dp = 320.dp,
) {
    val resolved = remember(imageUrl) {
        imageUrl?.trim()?.takeIf { it.isNotBlank() }?.let { resolveServerMediaUrl(it) }
    }
    if (resolved.isNullOrBlank()) return

    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    var reloadNonce by remember(resolved) { mutableIntStateOf(0) }
    var isDiagramLoaded by remember(resolved, reloadNonce) { mutableStateOf(false) }
    var showZoomLightbox by remember(resolved) { mutableStateOf(false) }

    val cacheBustedUrl = remember(resolved, reloadNonce) {
        if (reloadNonce == 0) resolved else "$resolved${if (resolved.contains('?')) '&' else '?'}r=$reloadNonce"
    }

    val diagramRequest = remember(cacheBustedUrl) {
        ImageRequest.Builder(context)
            .data(cacheBustedUrl)
            .decoderFactory(CompatSvgDecoder.Factory())
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = isDiagramLoaded) { showZoomLightbox = true },
        contentAlignment = Alignment.Center,
    ) {
        SubcomposeAsyncImage(
            model = diagramRequest,
            contentDescription = "Diagram Soal",
            contentScale = ContentScale.Fit,
            onLoading = { isDiagramLoaded = false },
            onSuccess = { isDiagramLoaded = true },
            onError = { isDiagramLoaded = false },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight),
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 2.5.dp,
                        color = Color(0xFF0284C7),
                        modifier = Modifier.size(26.dp),
                    )
                }
            },
            error = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { reloadNonce++ }
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat ulang diagram",
                        tint = Color(0xFF0284C7),
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = "Diagram belum termuat — ketuk untuk muat ulang",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            },
        )

        // Subtle floating zoom hint tucked in the bottom-right corner without any card frame
        if (isDiagramLoaded) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xA60F172A))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Perbesar diagram",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "Perbesar",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
            }
        }
    }

    if (showZoomLightbox) {
        val zoomDiagramRequest = remember(cacheBustedUrl) {
            ImageRequest.Builder(context)
                .data(cacheBustedUrl)
                .decoderFactory(CompatSvgDecoder.Factory())
                .size(2400, 2400)
                .scale(Scale.FIT)
                .crossfade(false)
                .build()
        }

        Dialog(
            onDismissRequest = { showZoomLightbox = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            var scale by remember { mutableFloatStateOf(1f) }
            var offsetX by remember { mutableFloatStateOf(0f) }
            var offsetY by remember { mutableFloatStateOf(0f) }
            var containerSize by remember { mutableStateOf(IntSize.Zero) }

            fun applyZoom(newScale: Float, newX: Float = offsetX, newY: Float = offsetY) {
                val clampedScale = newScale.coerceIn(1f, 6f)
                scale = clampedScale
                if (clampedScale <= 1.02f) {
                    offsetX = 0f
                    offsetY = 0f
                } else {
                    val maxX = ((containerSize.width * (clampedScale - 1f)) / 2f).coerceAtLeast(0f)
                    val maxY = ((containerSize.height * (clampedScale - 1f)) / 2f).coerceAtLeast(0f)
                    offsetX = newX.coerceIn(-maxX, maxX)
                    offsetY = newY.coerceIn(-maxY, maxY)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF505070C))
                    .onSizeChanged { containerSize = it }
                    .pointerInput(cacheBustedUrl) {
                        detectTapGestures(
                            onTap = {
                                if (scale <= 1.02f) {
                                    showZoomLightbox = false
                                }
                            },
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    applyZoom(1f, 0f, 0f)
                                } else {
                                    applyZoom(2.5f, 0f, 0f)
                                }
                            },
                        )
                    }
                    .pointerInput(cacheBustedUrl) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val event = awaitPointerEvent()
                                val pointerCount = event.changes.count { it.pressed }
                                if (pointerCount >= 2) {
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()
                                    if (zoomChange != 1f || panChange != androidx.compose.ui.geometry.Offset.Zero) {
                                        val nextScale = (scale * zoomChange).coerceIn(1f, 6f)
                                        applyZoom(
                                            nextScale,
                                            offsetX + panChange.x,
                                            offsetY + panChange.y,
                                        )
                                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                                    }
                                } else if (scale > 1.03f && pointerCount == 1) {
                                    val panChange = event.calculatePan()
                                    if (panChange != androidx.compose.ui.geometry.Offset.Zero) {
                                        applyZoom(scale, offsetX + panChange.x, offsetY + panChange.y)
                                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                SubcomposeAsyncImage(
                    model = zoomDiagramRequest,
                    contentDescription = "Perbesar Diagram Soal",
                    contentScale = ContentScale.Fit,
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY,
                        ),
                )

                IconButton(
                    onClick = { showZoomLightbox = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 12.dp, end = 16.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xB30F172A))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = Color.White,
                    )
                }

                // Bottom floating zoom controls for one-handed precision
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 18.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC0F172A))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    IconButton(
                        onClick = { applyZoom(scale - 0.75f) },
                        enabled = scale > 1.02f,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomOut,
                            contentDescription = "Perkecil",
                            tint = if (scale > 1.02f) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    Text(
                        text = if (scale <= 1.02f) "Ketuk 2x / Cubit Zoom" else String.format(java.util.Locale.US, "%.1fx • Reset", scale),
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                if (scale > 1.02f) applyZoom(1f, 0f, 0f)
                                else applyZoom(2.5f, 0f, 0f)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )

                    IconButton(
                        onClick = { applyZoom(scale + 0.75f) },
                        enabled = scale < 5.95f,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = "Perbesar",
                            tint = if (scale < 5.95f) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders optional diagram stimulus card above cleaned question text.
 */
@Composable
fun QuestionPromptWithDiagram(
    rawText: String,
    explicitImageUrl: String? = null,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 13.sp,
    lineHeight: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    modifier: Modifier = Modifier,
) {
    val (diagramUrl, cleanedText) = remember(rawText, explicitImageUrl) {
        extractQuestionDiagramAndText(rawText, explicitImageUrl)
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!diagramUrl.isNullOrBlank()) {
            QuestionDiagramCard(imageUrl = diagramUrl)
        }
        if (cleanedText.isNotBlank()) {
            Text(
                text = cleanedText,
                color = color,
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontWeight = fontWeight,
            )
        }
    }
}

/**
 * Strips raw Markdown syntax cleanly for single-line chat list previews.
 */
fun stripMarkdownForPreview(raw: String): String {
    if (raw.isBlank()) return raw
    return raw
        .replace(Regex("```[\\w-]*\\n?"), "")
        .replace("```", "")
        .replace(Regex("(?m)^\\s{0,3}#{1,6}\\s+"), "")
        .replace(Regex("(?m)^\\s{0,3}>\\s?"), "")
        .replace(Regex("\\[([^\\]]+)]\\([^)]+\\)"), "$1")
        .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
        .replace(Regex("__([^_]+)__"), "$1")
        .replace(Regex("~~([^~]+)~~"), "$1")
        .replace(Regex("`([^`]+)`"), "$1")
        .replace(Regex("(?m)^\\s*[-*]\\s+"), "• ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

/**
 * Recovers leaked `"glossary": [...]` JSON fragments if an older AI article stored one,
 * expands collapsed single-line pipe tables (`| Col | | :--- | | Val |`) onto separate lines,
 * and fixes asymmetrical LLM bold syntax (`*Term:**` -> `**Term:**`).
 */
private val aiTypographyAndBrandReplacements: List<Pair<Regex, String>> = listOf(
    Regex("""\bProdukturnya\b""") to "Produktivitasnya",
    Regex("""\bprodukturnya\b""") to "produktivitasnya",
    Regex("""\bProduktifitasnya\b""") to "Produktivitasnya",
    Regex("""\bproduktifitasnya\b""") to "produktivitasnya",
    Regex("""\bProduktifitas\b""") to "Produktivitas",
    Regex("""\bproduktifitas\b""") to "produktivitas",
    Regex("""\bMemprodukkan\b""") to "Memproduksi",
    Regex("""\bmemprodukkan\b""") to "memproduksi",
    Regex("""\bProdukkan\b""") to "Produksi",
    Regex("""\bprodukkan\b""") to "produksi",
    Regex("""\bKomarasi\b""") to "Kolaborasi",
    Regex("""\bkomarasi\b""") to "kolaborasi",
    Regex("""\bMengklafisikasikan\b""") to "Mengklasifikasikan",
    Regex("""\bmengklafisikasikan\b""") to "mengklasifikasikan",
    Regex("""\bAktifasi\b""") to "Aktivasi",
    Regex("""\baktifasi\b""") to "aktivasi",
    Regex("""\bAktifitas\b""") to "Aktivitas",
    Regex("""\baktifitas\b""") to "aktivitas",
    Regex("""\bEfektifitas\b""") to "Efektivitas",
    Regex("""\befektifitas\b""") to "efektivitas",
    Regex("""\bKwalitas\b""") to "Kualitas",
    Regex("""\bkwalitas\b""") to "kualitas",
    Regex("""\bSistim\b""") to "Sistem",
    Regex("""\bsistim\b""") to "sistem",
    Regex("""\bPELaksanaan\b""") to "PELAKSANAAN",
    Regex("""\bPEMBelajaran\b""") to "PEMBELAJARAN",
    Regex("""\bMenyalurkan motivasi\b""") to "Menumbuhkan motivasi",
    Regex("""\bmenyalurkan motivasi\b""") to "menumbuhkan motivasi",
    Regex("""\bMengerjakan masalah menyelenggarakan operasi hitung\b""") to "Menyelesaikan soal menggunakan operasi hitung",
    Regex("""\bmengerjakan masalah menyelenggarakan operasi hitung\b""") to "menyelesaikan soal menggunakan operasi hitung",
    Regex("""\bmasalah kata \(story problem\)""") to "soal cerita",
    Regex("""\bMasalah kata \(story problem\)""") to "Soal cerita",
    Regex("""\bTata Tertib Analisis Selanjutnya\b""") to "Tindak Lanjut Analisis Selanjutnya",
    Regex("""\bAkselerasi Edu Al\b""") to "Akselerasi Edu AI",
    Regex("""\bPlot/Plot\b""") to "Plot/Alur",
    Regex("""\bplot/plot\b""") to "plot/alur",
    Regex("""\bterhadap intrinsik teks\b""") to "terhadap unsur intrinsik teks",
    Regex("""\bunsur manapun\b""", RegexOption.IGNORE_CASE) to "unsur mana pun",
    Regex("""\bPenyanyi cerita\b""") to "Tokoh cerita",
    Regex("""\bpenyanyi cerita\b""") to "tokoh cerita",
    Regex("""\bKetataman hati\b""") to "Kesiapan belajar",
    Regex("""\bketataman hati\b""") to "kesiapan belajar",
    Regex("""\bUjian Capai\b""") to "Ujian Capaian",
    Regex("""\bPraktek\b""") to "Praktik",
    Regex("""\bpraktek\b""") to "praktik",
    Regex("""\bSeksama\b""") to "Saksama",
    Regex("""\bseksama\b""") to "saksama",
    Regex("""\bKosa kata\b""") to "Kosakata",
    Regex("""\bkosa kata\b""") to "kosakata",
    Regex("""\bbantu buku gambar\b""") to "bantuan buku gambar",
    Regex("""\bBantuans\b""") to "Bantuan",
    Regex("""\bbantuans\b""") to "bantuan",
    Regex("""\bIntrigue\b""") to "Konflik",
    Regex("""\bintrigue\b""") to "konflik",
    Regex("""\bvocab kunci\b""", RegexOption.IGNORE_CASE) to "kosakata kunci",
    Regex("""\bmemahami vocab\b""", RegexOption.IGNORE_CASE) to "memahami kosakata",
    Regex("""\bMembuat Collage\b""") to "Membuat kolase",
    Regex("""\bmembuat Collage\b""") to "membuat kolase",
    Regex("""\bCapaian Pembelajaran CP Tercapai\b""") to "Capaian Pembelajaran (CP) Tercapai",
    Regex("""\(\s+([A-Za-z])""") to "($1",
    Regex("""\bCAPAI PEMBELAJARAN\b""") to "CAPAIAN PEMBELAJARAN",
    Regex("""\bCapai Pembelajaran\b""") to "Capaian Pembelajaran",
    Regex("""\bcapai pembelajaran\b""") to "capaian pembelajaran",
    Regex("""\bASSESMEN\b""") to "ASESMEN",
    Regex("""\bAssesmen\b""") to "Asesmen",
    Regex("""\bassesmen\b""") to "asesmen",
    Regex("""\bSKELETASI SKEMA PEMBELAJARAN\b""") to "KERANGKA SKEMA PEMBELAJARAN",
    Regex("""\bSkeletasi Skema Pembelajaran\b""") to "Kerangka Skema Pembelajaran",
    Regex("""\bSkeletasi\b""") to "Kerangka",
    Regex("""\bskeletasi\b""") to "kerangka",
    Regex("""\bGurunya:""") to "Guru:",
    Regex("""\bgurunya:""") to "guru:",
    Regex("""\bAlat Rumpun Nilai\b""") to "Alat Bantu Nilai Tempat",
    Regex("""\balat rumpun nilai\b""") to "alat bantu nilai tempat",
    Regex("""\bKartu rumpun nilai\b""") to "Kartu nilai tempat",
    Regex("""\bkartu rumpun nilai\b""") to "kartu nilai tempat",
    Regex("""\bRumpun Nilai\b""") to "Nilai Tempat",
    Regex("""\brumpun nilai\b""") to "nilai tempat",
    Regex("""\brangkuman nilai\b""") to "tabel nilai tempat",
    Regex("""\bLMS SchoolOS\b""", RegexOption.IGNORE_CASE) to "LMS Akselerasi Edu",
    Regex("""SchoolOS \(Akselerasi Edu\)""") to "Akselerasi Edu",
)

private val latexFracRe = Regex("""\\frac\{([^{}]+)\}\{([^{}]+)\}""")
private val latexSqrtRe = Regex("""\\sqrt\{([^{}]+)\}""")
private val latexDotsRe = Regex("""\\(?:ldots|dots|cdots)\b""")
private val mathBlockDelimiterRe = Regex("""\$\$([^$]+)\$\$""")
private val mathInlineDelimiterRe = Regex("""\$([^$\n]{1,120}?)\$""")
private val mathOperatorHintRe = Regex("""[=+\-×÷<>≤≥≠≈^\\]""")
private val emojiNoSpacePrefixRe = Regex("""(\p{So}\uFE0F?)(?=[A-Za-z0-9*_`])""")
private val rubricLowerStartRe = Regex(
    """^(\s*(?:[-*•]\s+)?(?:\*\*)?(?:Skor\s+)?\d{1,2}(?:\*\*)?\s*:\s*)([a-z])""",
    RegexOption.MULTILINE
)
private val strayLeadingNarrativeQuoteRe = Regex(
    """^(\s*)"((?:Guru|Tutor|Siswa|Peserta didik)\b[^"\n]*)$""",
    RegexOption.MULTILINE
)

private val leakedMetaNoteRe = Regex(
    """\n*\*?Catatan:\s*Semua komponen di atas telah diverifikasi[\s\S]*$""",
    RegexOption.IGNORE_CASE
)
private val duplicateSourceHeaderRe = Regex("""(📚\s*(?:\*\*)?Sumber:(?:\*\*)?\s*)\n+(?:📚\s*(?:\*\*)?Sumber:(?:\*\*)?\s*)""")

fun normalizeAiTypographyAndMath(rawInput: String): String {
    if (rawInput.isBlank()) return rawInput
    var out = emojiNoSpacePrefixRe.replace(rawInput, "$1 ")
    out = leakedMetaNoteRe.replace(out, "").trimEnd()
    out = duplicateSourceHeaderRe.replace(out, "$1")

    for ((re, good) in aiTypographyAndBrandReplacements) {
        out = re.replace(out, good)
    }

    out = rubricLowerStartRe.replace(out) { m ->
        "${m.groupValues[1]}${m.groupValues[2].uppercase()}"
    }
    out = strayLeadingNarrativeQuoteRe.replace(out, "$1$2")

    out = latexFracRe.replace(out) { m ->
        val num = m.groupValues[1].trim()
        val den = m.groupValues[2].trim()
        if (num.length <= 4 && den.length <= 4 && !num.contains(' ') && !den.contains(' ')) {
            "$num/$den"
        } else {
            "($num)/($den)"
        }
    }
    out = latexSqrtRe.replace(out, "√($1)")
    out = latexDotsRe.replace(out, "...")
    out = out
        .replace("\\times", "×")
        .replace("\\cdot", "·")
        .replace("\\div", "÷")
        .replace("\\leq", "≤")
        .replace("\\le", "≤")
        .replace("\\geq", "≥")
        .replace("\\ge", "≥")
        .replace("\\neq", "≠")
        .replace("\\approx", "≈")
        .replace("\\pm", "±")
        .replace("\\degree", "°")
        .replace("^\\circ", "°")
        .replace("^{\\circ}", "°")
        .replace("\\rightarrow", "→")
        .replace("\\to", "→")
        .replace("\\leftarrow", "←")
        .replace("\\pi", "π")
        .replace("\\alpha", "α")
        .replace("\\beta", "β")
        .replace("\\theta", "θ")
        .replace("^{2}", "²")
        .replace("^2", "²")
        .replace("^{3}", "³")
        .replace("^3", "³")
    out = mathBlockDelimiterRe.replace(out) { m -> m.groupValues[1].trim() }
    out = mathInlineDelimiterRe.replace(out) { m ->
        val inner = m.groupValues[1]
        if (mathOperatorHintRe.containsMatchIn(inner)) inner.trim() else m.value
    }
    return out
}

fun normalizeMarkdownContent(rawInput: String): String {
    if (rawInput.isBlank()) return rawInput
    var text = normalizeAiTypographyAndMath(rawInput).replace("\r\n", "\n")

    val siblingJsonLeakRe = Regex(
        pattern = """(?:(?:^|\n)\s*["'],\s*(?:\n\s*)+|\n\s*[•*\-]?\s*)"(?:glossary|soal_essay|soal_pilihan_ganda|soal_pg|questions|quiz|exercises|practice_questions|rubric|tasks)"\s*:\s*(?:\[|\{|")[\s\S]*$|(?:^|\n)\s*["'],\s*\n+\s*"[a-zA-Z_][a-zA-Z0-9_]*"\s*:\s*(?:\[|\{|")[\s\S]*$""",
        options = setOf(RegexOption.IGNORE_CASE)
    )
    val leakMatch = siblingJsonLeakRe.find(text)
    if (leakMatch != null) {
        val before = text.substring(0, leakMatch.range.first)
            .replace(Regex("""["'],?\s*$"""), "")
            .trimEnd()
        val matchedTail = leakMatch.value
        if (Regex(""""glossary"\s*:""", RegexOption.IGNORE_CASE).containsMatchIn(matchedTail)) {
            val pairRe = Regex(""""term"\s*:\s*"([^"]+)"[\s\S]*?"definition"\s*:\s*"([^"\r\n]+)(?:"|$)""")
            val extractedPairs = pairRe.findAll(matchedTail)
                .map { "- **${it.groupValues[1]}:** ${it.groupValues[2]}" }
                .toList()
            text = if (extractedPairs.isNotEmpty()) {
                "$before\n\n${extractedPairs.joinToString("\n")}"
            } else {
                before
            }
        } else {
            text = before
        }
    }

    text = text.replace(Regex("""",\s*$"""), "").trimEnd()

    val rawLines = text.split('\n')
    val expandedLines = ArrayList<String>(rawLines.size + 8)
    val sepPattern = Regex("""((?:\|\s*:?-{2,}:?\s*)+\|)""")

    for (line in rawLines) {
        val sepMatch = sepPattern.find(line)
        if (sepMatch != null) {
            val sepText = sepMatch.groupValues[1]
            val colCount = sepText.split('|').map { it.trim() }.count { it.isNotEmpty() }
            val beforeSep = line.substring(0, sepMatch.range.first)
            val pipeIndices = ArrayList<Int>()
            for (idx in beforeSep.indices) {
                if (beforeSep[idx] == '|') pipeIndices.add(idx)
            }
            if (colCount >= 2 && pipeIndices.size >= colCount + 1) {
                val tailAfterLast = beforeSep.substring(pipeIndices.last() + 1).trim()
                val headerPipeOffset = if (tailAfterLast.isEmpty()) 1 else 0
                val startPipePos = (pipeIndices.size - (colCount + headerPipeOffset)).coerceAtLeast(0)
                val headerStartIdx = pipeIndices[startPipePos]
                val prefix = beforeSep.substring(0, headerStartIdx).trim()
                val tablePart = line.substring(headerStartIdx).trim()

                if (prefix.isNotEmpty()) {
                    expandedLines.add(prefix)
                    expandedLines.add("")
                }
                if (Regex("""\|\s+\|""").containsMatchIn(tablePart)) {
                    tablePart.replace(Regex("""\|\s+\|"""), "|\n|")
                        .split('\n')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .forEach { expandedLines.add(it) }
                    continue
                }
            }
        }
        expandedLines.add(line)
    }

    val asymBoldOpenSingleRe = Regex("""(^|\s)\*([^*\n]+)\*\*(?=\s|$|[.,:;!?])""")
    val asymBoldCloseSingleRe = Regex("""(^|\s)\*\*([^*\n]+)\*(?!\*)(?=\s|$|[.,:;!?])""")
    val unclosedBoldLineRe = Regex("""^(\s*[-*•]\s+|\s*\d+[.)]\s+)?\*\*[^*\n]+$""")
    val labelColonRe = Regex("""^(\s*(?:[-*•]\s+|\d+[.)]\s+)?\*\*[^*\n:]{1,65}:)(\s+.+)$""")

    return expandedLines.joinToString("\n") { line ->
        var l = asymBoldOpenSingleRe.replace(line, "$1**$2**")
        l = asymBoldCloseSingleRe.replace(l, "$1**$2**")

        val trimmed = l.trim()
        val boldPairsCount = Regex("""\*\*""").findAll(trimmed).count()
        if (boldPairsCount % 2 == 1 && unclosedBoldLineRe.matches(l)) {
            val labelColonMatch = labelColonRe.matchEntire(l)
            l = if (labelColonMatch != null && labelColonMatch.groupValues[2].trim().length > 25) {
                "${labelColonMatch.groupValues[1]}**${labelColonMatch.groupValues[2]}"
            } else {
                "${l.trimEnd()}**"
            }
        }
        if (!l.trimStart().startsWith("|")) {
            l = l.replace(Regex("""\s*<br\s*/?>\s*""", RegexOption.IGNORE_CASE), "\n")
        }
        l
    }
}

private sealed interface MdRenderBlock {
    data class TextChunk(val rawLines: List<String>) : MdRenderBlock
    data class Table(
        val headers: List<String>,
        val alignments: List<TextAlign>,
        val rows: List<List<String>>,
    ) : MdRenderBlock
}

private fun splitTableCells(line: String): List<String> {
    var trimmed = line.trim()
    if (trimmed.startsWith('|')) trimmed = trimmed.substring(1)
    if (trimmed.endsWith('|')) trimmed = trimmed.substring(0, trimmed.length - 1)
    return trimmed.split('|').map {
        it.trim().replace(Regex("""\s*<br\s*/?>\s*""", RegexOption.IGNORE_CASE), "\n")
    }
}

private fun parseTableSeparatorRow(line: String): List<TextAlign>? {
    val trimmed = line.trim()
    if (!trimmed.contains('|') || !trimmed.contains('-')) return null
    val cells = splitTableCells(trimmed)
    if (cells.isEmpty()) return null
    val aligns = ArrayList<TextAlign>(cells.size)
    val sepCellRe = Regex("""^:?-{2,}:?$""")
    for (c in cells) {
        if (!sepCellRe.matches(c)) return null
        aligns.add(
            when {
                c.startsWith(':') && c.endsWith(':') -> TextAlign.Center
                c.endsWith(':') -> TextAlign.End
                else -> TextAlign.Start
            }
        )
    }
    return aligns
}

private fun parseMarkdownBlocks(rawText: String): List<MdRenderBlock> {
    val lines = normalizeMarkdownContent(rawText).split('\n')
    val blocks = ArrayList<MdRenderBlock>()
    val textBuffer = ArrayList<String>()

    fun flushTextBuffer() {
        if (textBuffer.isNotEmpty()) {
            blocks.add(MdRenderBlock.TextChunk(textBuffer.toList()))
            textBuffer.clear()
        }
    }

    var i = 0
    var inCodeBlock = false
    while (i < lines.size) {
        val trimmed = lines[i].trim()
        if (trimmed.startsWith("```")) {
            inCodeBlock = !inCodeBlock
            textBuffer.add(lines[i])
            i++
            continue
        }
        if (!inCodeBlock && trimmed.contains('|') && i + 1 < lines.size) {
            val aligns = parseTableSeparatorRow(lines[i + 1])
            if (aligns != null && aligns.isNotEmpty()) {
                flushTextBuffer()
                val headers = splitTableCells(trimmed)
                val rows = ArrayList<List<String>>()
                i += 2
                while (i < lines.size) {
                    val rowTrim = lines[i].trim()
                    if (rowTrim.isEmpty() || !rowTrim.contains('|') || rowTrim.startsWith("#")) break
                    rows.add(splitTableCells(rowTrim))
                    i++
                }
                blocks.add(MdRenderBlock.Table(headers = headers, alignments = aligns, rows = rows))
                continue
            }
        }
        textBuffer.add(lines[i])
        i++
    }
    flushTextBuffer()
    return blocks
}

private fun AnnotatedString.Builder.appendMarkdownInline(
    line: String,
    codeBg: Color,
    codeColor: Color,
    linkColor: Color,
) {
    var i = 0
    val n = line.length
    while (i < n) {
        // 1. Bold: **text** or __text__
        if (i + 1 < n && ((line[i] == '*' && line[i + 1] == '*') || (line[i] == '_' && line[i + 1] == '_'))) {
            val delim = line.substring(i, i + 2)
            val close = line.indexOf(delim, i + 2)
            if (close > i + 2) {
                val inner = line.substring(i + 2, close)
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    appendMarkdownInline(inner, codeBg, codeColor, linkColor)
                }
                i = close + 2
                continue
            }
        }

        // 2. Strikethrough: ~~text~~
        if (i + 1 < n && line[i] == '~' && line[i + 1] == '~') {
            val close = line.indexOf("~~", i + 2)
            if (close > i + 2) {
                val inner = line.substring(i + 2, close)
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    appendMarkdownInline(inner, codeBg, codeColor, linkColor)
                }
                i = close + 2
                continue
            }
        }

        // 3. Inline code: `code`
        if (line[i] == '`') {
            val close = line.indexOf('`', i + 1)
            if (close > i + 1) {
                val inner = line.substring(i + 1, close)
                withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = codeBg,
                        color = codeColor,
                    )
                ) {
                    append(" $inner ")
                }
                i = close + 1
                continue
            }
        }

        // 4. Markdown Link: [label](url)
        if (line[i] == '[') {
            val closeBracket = line.indexOf(']', i + 1)
            if (closeBracket > i + 1 && closeBracket + 1 < n && line[closeBracket + 1] == '(') {
                val closeParen = line.indexOf(')', closeBracket + 2)
                if (closeParen > closeBracket + 2) {
                    val label = line.substring(i + 1, closeBracket)
                    withStyle(
                        SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.Medium,
                        )
                    ) {
                        append(label)
                    }
                    i = closeParen + 1
                    continue
                }
            }
        }

        // 5. Italic: *text* or _text_
        if ((line[i] == '*' || line[i] == '_') && i + 1 < n && !line[i + 1].isWhitespace()) {
            val delimChar = line[i]
            val prevIsWord = i > 0 && (line[i - 1].isLetterOrDigit() || line[i - 1] == '_')
            if (!(delimChar == '_' && prevIsWord)) {
                val close = line.indexOf(delimChar, i + 1)
                if (close > i + 1 && !line[close - 1].isWhitespace()) {
                    val inner = line.substring(i + 1, close)
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        appendMarkdownInline(inner, codeBg, codeColor, linkColor)
                    }
                    i = close + 1
                    continue
                }
            }
        }

        append(line[i])
        i++
    }
}

/**
 * Converts AI / Markdown-formatted strings (`### Heading`, `**bold**`, `*italic*`,
 * bullet lists, code spans, blockquotes, links) into styled Compose [AnnotatedString].
 */
fun parseMarkdownToAnnotatedString(
    rawText: String,
    baseFontSize: TextUnit,
    headingColor: Color,
    codeBg: Color,
    codeColor: Color,
    linkColor: Color,
    mutedColor: Color,
): AnnotatedString {
    val lines = normalizeMarkdownContent(rawText).split('\n')
    return linesToAnnotatedString(lines, baseFontSize, headingColor, codeBg, codeColor, linkColor, mutedColor)
}

private fun linesToAnnotatedString(
    lines: List<String>,
    baseFontSize: TextUnit,
    headingColor: Color,
    codeBg: Color,
    codeColor: Color,
    linkColor: Color,
    mutedColor: Color,
): AnnotatedString {
    return buildAnnotatedString {
        var inCodeBlock = false
        lines.forEachIndexed { idx, rawLine ->
            val trimmed = rawLine.trim()

            // Fenced code block toggle ```
            if (trimmed.startsWith("```")) {
                inCodeBlock = !inCodeBlock
                if (idx < lines.lastIndex) append('\n')
                return@forEachIndexed
            }

            if (inCodeBlock) {
                withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = (baseFontSize.value * 0.90f).sp,
                        background = codeBg,
                        color = codeColor,
                    )
                ) {
                    append(rawLine)
                }
                if (idx < lines.lastIndex) append('\n')
                return@forEachIndexed
            }

            // Horizontal rule --- or ***
            if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
                withStyle(SpanStyle(color = mutedColor.copy(alpha = 0.55f))) {
                    append("────────────")
                }
                if (idx < lines.lastIndex) append('\n')
                return@forEachIndexed
            }

            // Headings # .. ######
            val headingMatch = Regex("^#{1,6}\\s+(.+)$").matchEntire(trimmed)
            if (headingMatch != null) {
                val hashes = trimmed.takeWhile { it == '#' }.length
                val titleBody = headingMatch.groupValues[1].trim()
                val scale = when (hashes) {
                    1 -> 1.16f
                    2 -> 1.11f
                    3 -> 1.06f
                    else -> 1.02f
                }
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = (baseFontSize.value * scale).sp,
                        color = headingColor,
                    )
                ) {
                    appendMarkdownInline(titleBody, codeBg, codeColor, linkColor)
                }
                if (idx < lines.lastIndex) append('\n')
                return@forEachIndexed
            }

            // Blockquote > ...
            if (trimmed.startsWith(">")) {
                val quoteBody = trimmed.removePrefix(">").trimStart()
                withStyle(SpanStyle(color = linkColor, fontWeight = FontWeight.Bold)) {
                    append("┃ ")
                }
                withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = mutedColor)) {
                    appendMarkdownInline(quoteBody, codeBg, codeColor, linkColor)
                }
                if (idx < lines.lastIndex) append('\n')
                return@forEachIndexed
            }

            // Unordered list - item / * item / • item
            val bulletMatch = Regex("^(\\s*)[-*•]\\s+(.+)$").matchEntire(rawLine)
            if (bulletMatch != null) {
                val indent = if (bulletMatch.groupValues[1].length >= 2) "   " else ""
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = linkColor)) {
                    append("$indent• ")
                }
                appendMarkdownInline(bulletMatch.groupValues[2], codeBg, codeColor, linkColor)
                if (idx < lines.lastIndex) append('\n')
                return@forEachIndexed
            }

            // Ordered list 1. item
            val orderedMatch = Regex("^(\\s*)(\\d+)\\.\\s+(.+)$").matchEntire(rawLine)
            if (orderedMatch != null) {
                val indent = if (orderedMatch.groupValues[1].length >= 2) "   " else ""
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = headingColor)) {
                    append("$indent${orderedMatch.groupValues[2]}. ")
                }
                appendMarkdownInline(orderedMatch.groupValues[3], codeBg, codeColor, linkColor)
                if (idx < lines.lastIndex) append('\n')
                return@forEachIndexed
            }

            appendMarkdownInline(rawLine, codeBg, codeColor, linkColor)
            if (idx < lines.lastIndex) append('\n')
        }
    }
}

@Composable
private fun MarkdownTableBlockView(
    table: MdRenderBlock.Table,
    baseFontSize: TextUnit,
    lineHeight: TextUnit,
    textColor: Color,
    headingColor: Color,
    codeBg: Color,
    codeColor: Color,
    linkColor: Color,
) {
    val borderColor = headingColor.copy(alpha = 0.24f)
    val headerBg = codeBg.copy(alpha = (codeBg.alpha * 1.4f).coerceIn(0.14f, 0.35f))
    val stripeBg = headingColor.copy(alpha = 0.05f)

    val colWidths: List<Dp> = remember(table) {
        table.headers.indices.map { colIdx ->
            val maxChars = maxOf(
                table.headers.getOrNull(colIdx)?.length ?: 0,
                table.rows.maxOfOrNull { it.getOrNull(colIdx)?.length ?: 0 } ?: 0
            )
            (maxChars * 7.5f + 24f).coerceIn(92f, 220f).dp
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .horizontalScroll(rememberScrollState())
    ) {
        Column {
            // Header row
            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .background(headerBg)
            ) {
                table.headers.forEachIndexed { colIdx, header ->
                    val cellText = remember(header, codeBg, codeColor, linkColor) {
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                appendMarkdownInline(header, codeBg, codeColor, linkColor)
                            }
                        }
                    }
                    Text(
                        text = cellText,
                        color = headingColor,
                        fontSize = (baseFontSize.value * 0.92f).sp,
                        lineHeight = (lineHeight.value * 0.90f).sp,
                        textAlign = table.alignments.getOrNull(colIdx) ?: TextAlign.Start,
                        modifier = Modifier
                            .width(colWidths.getOrElse(colIdx) { 110.dp })
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                    if (colIdx < table.headers.lastIndex) {
                        VerticalDivider(
                            color = borderColor,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }
            }

            HorizontalDivider(color = borderColor)

            // Body rows
            table.rows.forEachIndexed { rowIdx, row ->
                Row(
                    modifier = Modifier
                        .height(IntrinsicSize.Min)
                        .background(if (rowIdx % 2 == 1) stripeBg else Color.Transparent)
                ) {
                    table.headers.indices.forEach { colIdx ->
                        val rawCell = row.getOrNull(colIdx).orEmpty()
                        val cellAnnotated = remember(rawCell, codeBg, codeColor, linkColor) {
                            buildAnnotatedString {
                                appendMarkdownInline(rawCell, codeBg, codeColor, linkColor)
                            }
                        }
                        Text(
                            text = cellAnnotated,
                            color = textColor,
                            fontSize = (baseFontSize.value * 0.90f).sp,
                            lineHeight = (lineHeight.value * 0.90f).sp,
                            textAlign = table.alignments.getOrNull(colIdx) ?: TextAlign.Start,
                            modifier = Modifier
                                .width(colWidths.getOrElse(colIdx) { 110.dp })
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                        if (colIdx < table.headers.lastIndex) {
                            VerticalDivider(
                                color = borderColor.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxHeight()
                            )
                        }
                    }
                }
                if (rowIdx < table.rows.lastIndex) {
                    HorizontalDivider(color = borderColor.copy(alpha = 0.6f))
                }
            }
        }
    }
}

/**
 * Pure-Compose Markdown text + GFM table component tailored for SchoolOS AI tutor, articles,
 * infographics, and teacher workstation responses.
 */
@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 13.5.sp,
    lineHeight: TextUnit = 20.sp,
    style: TextStyle = LocalTextStyle.current,
    headingColor: Color = color,
    codeBackground: Color = Color(0x2638BDF8),
    codeColor: Color = Color(0xFF38BDF8),
    linkColor: Color = Color(0xFF38BDF8),
    mutedColor: Color = color.copy(alpha = 0.78f),
    selectable: Boolean = false,
) {
    val resolvedColor = if (color != Color.Unspecified) color else style.color
    val resolvedHeading = if (headingColor != Color.Unspecified) headingColor else resolvedColor
    val resolvedMuted = if (mutedColor != Color.Unspecified) mutedColor else resolvedColor.copy(alpha = 0.78f)

    val blocks = remember(text) { parseMarkdownBlocks(text) }

    val content: @Composable () -> Unit = {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            blocks.forEach { block ->
                when (block) {
                    is MdRenderBlock.TextChunk -> {
                        val trimmedLines = block.rawLines
                            .dropWhile { it.isBlank() }
                            .dropLastWhile { it.isBlank() }
                        if (trimmedLines.isNotEmpty()) {
                            val parsed = remember(
                                trimmedLines,
                                fontSize,
                                resolvedHeading,
                                codeBackground,
                                codeColor,
                                linkColor,
                                resolvedMuted
                            ) {
                                linesToAnnotatedString(
                                    lines = trimmedLines,
                                    baseFontSize = fontSize,
                                    headingColor = resolvedHeading,
                                    codeBg = codeBackground,
                                    codeColor = codeColor,
                                    linkColor = linkColor,
                                    mutedColor = resolvedMuted,
                                )
                            }
                            Text(
                                text = parsed,
                                color = resolvedColor,
                                fontSize = fontSize,
                                lineHeight = lineHeight,
                                style = style,
                            )
                        }
                    }

                    is MdRenderBlock.Table -> {
                        MarkdownTableBlockView(
                            table = block,
                            baseFontSize = fontSize,
                            lineHeight = lineHeight,
                            textColor = resolvedColor,
                            headingColor = resolvedHeading,
                            codeBg = codeBackground,
                            codeColor = codeColor,
                            linkColor = linkColor,
                        )
                    }
                }
            }
        }
    }

    if (selectable) {
        SelectionContainer {
            content()
        }
    } else {
        content()
    }
}
