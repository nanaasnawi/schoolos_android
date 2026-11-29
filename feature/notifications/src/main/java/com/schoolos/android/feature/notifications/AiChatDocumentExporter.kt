package com.schoolos.android.feature.notifications

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import androidx.core.graphics.withTranslation
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

data class ExportedDocumentResult(
    val uri: Uri?,
    val fileName: String,
    val mimeType: String,
)

fun normalizeAiIndonesianText(markdown: String): String =
    com.schoolos.android.core.designsystem.normalizeAiTypographyAndMath(markdown)

fun formatReadableMathAndSymbols(text: String): String =
    com.schoolos.android.core.designsystem.normalizeAiTypographyAndMath(text)

fun suggestAiDocumentTitle(markdown: String, fallback: String = "Jawaban Akselerasi Edu AI"): String {
    val lines = normalizeAiIndonesianText(markdown).replace("\r\n", "\n").split("\n")
    val heading = lines.firstOrNull { it.trim().startsWith("#") }
        ?.replace(Regex("^#{1,6}\\s+"), "")
        ?.replace("**", "")
        ?.trim()
    if (!heading.isNullOrBlank() && heading.length >= 4) {
        return formatReadableMathAndSymbols(heading).take(72)
    }
    val plainFirst = lines.map {
        it.trim()
            .replace(Regex("^[-*•\\d.)#\\s]+"), "")
            .replace("**", "")
            .replace("`", "")
            .trim()
    }.firstOrNull { it.length >= 6 }
    return plainFirst?.let(::formatReadableMathAndSymbols)?.take(64) ?: fallback
}

fun markdownToReadablePlainText(markdown: String): String {
    return formatReadableMathAndSymbols(markdown)
        .replace(Regex("""\s*<br\s*/?>\s*""", RegexOption.IGNORE_CASE), " ")
        .replace("\r\n", "\n")
        .split("\n")
        .joinToString("\n") { line ->
            val trimmed = line.trim()
            when {
                trimmed.startsWith("#") -> trimmed.replace(Regex("^#{1,6}\\s+"), "").replace("**", "").uppercase(Locale.ROOT)
                else -> trimmed
                    .replace(Regex("\\*\\*([^*\\n]+)\\*\\*"), "$1")
                    .replace(Regex("__([^_\\n]+)__"), "$1")
                    .replace(Regex("`([^`\\n]+)`"), "$1")
                    .replace(Regex("\\[([^\\]]+)]\\(([^)]+)\\)"), "$1 ($2)")
            }
        }
        .trim()
}

private fun sanitizeFileSlug(title: String): String {
    val slug = title.lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
        .take(44)
    val stamp = SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.ROOT).format(Date())
    return "${slug.ifBlank { "dokumen-akselerasi-ai" }}-$stamp"
}

private fun escapeHtml(raw: String): String = raw
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")
    .replace("'", "&#39;")

private fun markdownToWordHtml(title: String, authorLabel: String, markdown: String): String {
    val dateLabel = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
    val lines = formatReadableMathAndSymbols(normalizeAiIndonesianText(markdown)).replace("\r\n", "\n").split("\n")
    val bodyBuilder = StringBuilder()
    var inList = false

    fun closeList() {
        if (inList) {
            bodyBuilder.append("</ul>\n")
            inList = false
        }
    }

    fun formatInlineHtml(segmentSource: String): String =
        segmentSource
            .split(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE))
            .joinToString("<br />") { part ->
                escapeHtml(part)
                    .replace(Regex("\\*\\*([^*\\n]+)\\*\\*"), "<strong>$1</strong>")
                    .replace(Regex("\\*([^*\\n]+)\\*"), "<em>$1</em>")
                    .replace(Regex("`([^`\\n]+)`"), "<code>$1</code>")
            }

    for (raw in lines) {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) {
            closeList()
            continue
        }
        val formattedInline = formatInlineHtml(trimmed)

        when {
            trimmed.startsWith("### ") -> {
                closeList()
                bodyBuilder.append("<h3>").append(formattedInline.removePrefix("### ")).append("</h3>\n")
            }
            trimmed.startsWith("## ") -> {
                closeList()
                bodyBuilder.append("<h2>").append(formattedInline.removePrefix("## ")).append("</h2>\n")
            }
            trimmed.startsWith("# ") -> {
                closeList()
                bodyBuilder.append("<h1>").append(formattedInline.removePrefix("# ")).append("</h1>\n")
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                if (!inList) {
                    bodyBuilder.append("<ul>\n")
                    inList = true
                }
                val itemText = formattedInline.replaceFirst(Regex("^(-|\\*|•)\\s+"), "")
                bodyBuilder.append("<li>").append(itemText).append("</li>\n")
            }
            else -> {
                closeList()
                bodyBuilder.append("<p>").append(formattedInline).append("</p>\n")
            }
        }
    }
    closeList()

    return """<!DOCTYPE html>
<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word" lang="id">
<head>
<meta charset="utf-8" />
<title>${escapeHtml(title)}</title>
<style>
  body { font-family: Calibri, Arial, sans-serif; font-size: 11pt; line-height: 1.55; color: #0f172a; margin: 20px; }
  .header { border-bottom: 2px solid #0284c7; padding-bottom: 8px; margin-bottom: 14px; }
  .brand { font-size: 9pt; font-weight: bold; color: #0284c7; text-transform: uppercase; }
  h1 { font-size: 15pt; margin: 12px 0 6px; }
  h2 { font-size: 13pt; margin: 10px 0 5px; }
  h3 { font-size: 11.5pt; margin: 8px 0 4px; }
  p { margin: 0 0 8px; }
  ul { margin: 4px 0 10px 20px; }
</style>
</head>
<body>
  <div class="header">
    <div class="brand">${escapeHtml(authorLabel)} • Kurikulum Merdeka</div>
    <h1>${escapeHtml(title)}</h1>
    <div style="font-size:9pt;color:#475569;">Dibuat pada $dateLabel WIB</div>
  </div>
  ${bodyBuilder}
</body>
</html>"""
}

private fun saveBytesToDownloads(
    context: Context,
    fileName: String,
    mimeType: String,
    bytes: ByteArray,
): ExportedDocumentResult {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Gagal membuat file di folder Downloads.")
        resolver.openOutputStream(uri)?.use { out ->
            out.write(bytes)
            out.flush()
        } ?: throw IllegalStateException("Gagal menulis data file ke Downloads.")
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return ExportedDocumentResult(uri = uri, fileName = fileName, mimeType = mimeType)
    } else {
        @Suppress("DEPRECATION")
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            out.write(bytes)
            out.flush()
        }
        return ExportedDocumentResult(uri = Uri.fromFile(file), fileName = fileName, mimeType = mimeType)
    }
}

private sealed interface PdfBlock {
    data class Heading(val level: Int, val text: String) : PdfBlock
    data object Divider : PdfBlock
    data class Quote(val text: String) : PdfBlock
    data class ListItem(val marker: String, val text: String, val indentLevel: Int) : PdfBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : PdfBlock
    data class Paragraph(val text: String) : PdfBlock
}

private fun parseMarkdownTableRow(line: String): List<String> {
    val trimmed = line.trim().trim('|')
    return trimmed.split('|').map {
        it.trim().replace(Regex("""\s*<br\s*/?>\s*""", RegexOption.IGNORE_CASE), "\n")
    }
}

private fun isMarkdownTableSeparator(line: String): Boolean {
    val trimmed = line.trim()
    if (!trimmed.contains('|')) return false
    val stripped = trimmed.replace("|", "").replace("-", "").replace(":", "").replace(" ", "")
    return stripped.isEmpty() && trimmed.contains('-')
}

private fun parseMarkdownBlocks(rawMarkdown: String): List<PdfBlock> {
    val normalized = formatReadableMathAndSymbols(normalizeAiIndonesianText(rawMarkdown))
        .replace("\r\n", "\n")
    val lines = normalized.split("\n")
    val blocks = mutableListOf<PdfBlock>()
    var i = 0

    while (i < lines.size) {
        val raw = lines[i]
        val trimmed = raw.trim()

        if (trimmed.isEmpty()) {
            i++
            continue
        }

        // Markdown table
        if (trimmed.startsWith("|") && trimmed.endsWith("|") && i + 1 < lines.size && isMarkdownTableSeparator(lines[i + 1])) {
            val headers = parseMarkdownTableRow(trimmed)
            val rows = mutableListOf<List<String>>()
            i += 2
            while (i < lines.size) {
                val rTrim = lines[i].trim()
                if (!rTrim.contains('|') || rTrim.isEmpty()) break
                if (!isMarkdownTableSeparator(rTrim)) {
                    val cells = parseMarkdownTableRow(rTrim)
                    val padded = if (cells.size < headers.size) {
                        cells + List(headers.size - cells.size) { "" }
                    } else {
                        cells.take(headers.size)
                    }
                    rows.add(padded)
                }
                i++
            }
            if (headers.isNotEmpty()) {
                blocks.add(PdfBlock.Table(headers, rows))
            }
            continue
        }

        // Code block fence -> render lines cleanly as Quote/Code block
        if (trimmed.startsWith("```")) {
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeLines.add(lines[i])
                i++
            }
            if (i < lines.size) i++
            if (codeLines.isNotEmpty()) {
                blocks.add(PdfBlock.Quote(codeLines.joinToString("\n")))
            }
            continue
        }

        if (Regex("^[-*_]{3,}$").matches(trimmed)) {
            blocks.add(PdfBlock.Divider)
            i++
            continue
        }

        when {
            trimmed.startsWith("### ") -> {
                blocks.add(PdfBlock.Heading(3, trimmed.removePrefix("### ").trim()))
                i++
                continue
            }
            trimmed.startsWith("## ") -> {
                blocks.add(PdfBlock.Heading(2, trimmed.removePrefix("## ").trim()))
                i++
                continue
            }
            trimmed.startsWith("# ") -> {
                blocks.add(PdfBlock.Heading(1, trimmed.removePrefix("# ").trim()))
                i++
                continue
            }
        }

        if (trimmed.startsWith(">")) {
            val quoteLines = mutableListOf<String>()
            while (i < lines.size && lines[i].trim().startsWith(">")) {
                quoteLines.add(lines[i].trim().removePrefix(">").trimStart())
                i++
            }
            blocks.add(PdfBlock.Quote(quoteLines.joinToString("\n")))
            continue
        }

        // MCQ option inside AI output (e.g. A. ... / B) ...)
        val optionMatch = Regex("^([A-Ea-e][.)])\\s+(.+)$").matchEntire(trimmed)
        if (optionMatch != null) {
            blocks.add(
                PdfBlock.ListItem(
                    marker = optionMatch.groupValues[1].uppercase(Locale.ROOT),
                    text = optionMatch.groupValues[2].trim(),
                    indentLevel = 1,
                )
            )
            i++
            continue
        }

        // Numbered item (e.g. 1. ... / 2) ...)
        val numberedMatch = Regex("^(\\d{1,3}[.)])\\s+(.+)$").matchEntire(trimmed)
        if (numberedMatch != null) {
            blocks.add(
                PdfBlock.ListItem(
                    marker = numberedMatch.groupValues[1],
                    text = numberedMatch.groupValues[2].trim(),
                    indentLevel = 0,
                )
            )
            i++
            continue
        }

        // Bullet item (- / * / •)
        val leadingSpaces = raw.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
        val bulletMatch = Regex("^[-*•]\\s+(.+)$").matchEntire(trimmed)
        if (bulletMatch != null) {
            blocks.add(
                PdfBlock.ListItem(
                    marker = "•",
                    text = bulletMatch.groupValues[1].trim(),
                    indentLevel = if (leadingSpaces >= 2) 1 else 0,
                )
            )
            i++
            continue
        }

        // Group consecutive plain paragraph lines until blank or structural marker
        val paraLines = mutableListOf(trimmed)
        i++
        while (i < lines.size) {
            val nextTrim = lines[i].trim()
            if (
                nextTrim.isEmpty() ||
                nextTrim.startsWith("#") ||
                nextTrim.startsWith(">") ||
                nextTrim.startsWith("```") ||
                (nextTrim.startsWith("|") && nextTrim.endsWith("|")) ||
                Regex("^[-*_]{3,}$").matches(nextTrim) ||
                Regex("^[-*•]\\s+.+$").matches(nextTrim) ||
                Regex("^\\d{1,3}[.)]\\s+.+$").matches(nextTrim) ||
                Regex("^[A-Ea-e][.)]\\s+.+$").matches(nextTrim)
            ) {
                break
            }
            paraLines.add(nextTrim)
            i++
        }
        blocks.add(PdfBlock.Paragraph(paraLines.joinToString(" ")))
    }

    return blocks
}

private fun buildStyledInlineText(rawText: String, codeColor: Int): CharSequence {
    val text = rawText
        .replace(Regex("""\s*<br\s*/?>\s*""", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("""\[([^]]+)]\(([^)]+)\)"""), "$1 ($2)")
    val ssb = SpannableStringBuilder()
    var i = 0
    while (i < text.length) {
        // Bold **...**
        if (i + 3 < text.length && text[i] == '*' && text[i + 1] == '*') {
            val end = text.indexOf("**", i + 2)
            if (end > i + 2) {
                val startPos = ssb.length
                val inner = text.substring(i + 2, end)
                ssb.append(inner)
                ssb.setSpan(StyleSpan(Typeface.BOLD), startPos, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                i = end + 2
                continue
            }
        }
        // Inline code `...`
        if (text[i] == '`') {
            val end = text.indexOf('`', i + 1)
            if (end > i + 1) {
                val startPos = ssb.length
                ssb.append(text.substring(i + 1, end))
                ssb.setSpan(TypefaceSpan("monospace"), startPos, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(ForegroundColorSpan(codeColor), startPos, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                i = end + 1
                continue
            }
        }
        // Italic *...*
        if (text[i] == '*' && (i + 1 < text.length && text[i + 1] != ' ')) {
            val end = text.indexOf('*', i + 1)
            if (end > i + 1) {
                val startPos = ssb.length
                ssb.append(text.substring(i + 1, end))
                ssb.setSpan(StyleSpan(Typeface.ITALIC), startPos, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                i = end + 1
                continue
            }
        }
        ssb.append(text[i])
        i++
    }
    return ssb
}

private interface DrawCmd {
    val height: Float
    val keepWithNext: Boolean
    fun draw(canvas: Canvas, topY: Float)
}

fun exportAiReplyAsPdfToDownloads(
    context: Context,
    markdownContent: String,
    authorLabel: String,
): Result<ExportedDocumentResult> = runCatching {
    val docTitle = suggestAiDocumentTitle(markdownContent)
    val fileName = "${sanitizeFileSlug(docTitle)}.pdf"
    val dateLabel = SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID")).format(Date())

    val pageWidth = 595
    val pageHeight = 842
    val margin = 40f
    val footerReserve = 30f
    val contentWidth = pageWidth - margin * 2

    val primaryBlue = Color.parseColor("#0284C7")
    val inkDark = Color.parseColor("#0F172A")
    val inkBody = Color.parseColor("#1E293B")
    val inkMuted = Color.parseColor("#475569")
    val borderLight = Color.parseColor("#CBD5E1")
    val tableHeaderFill = Color.parseColor("#F1F5F9")
    val quoteFill = Color.parseColor("#F8FAFC")
    val codeInk = Color.parseColor("#0369A1")

    val headerBrandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = primaryBlue
        textSize = 9f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkDark
        textSize = 14.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkMuted
        textSize = 8.5f
    }
    val dividerBluePaint = Paint().apply {
        color = primaryBlue
        strokeWidth = 1.6f
    }
    val rulePaint = Paint().apply {
        color = borderLight
        strokeWidth = 0.8f
    }
    val quoteBarPaint = Paint().apply {
        color = primaryBlue
        strokeWidth = 2.8f
    }
    val quoteBgPaint = Paint().apply {
        color = quoteFill
        style = Paint.Style.FILL
    }
    val tableBorderPaint = Paint().apply {
        color = borderLight
        style = Paint.Style.STROKE
        strokeWidth = 0.8f
    }
    val tableHeaderBgPaint = Paint().apply {
        color = tableHeaderFill
        style = Paint.Style.FILL
    }
    val tableStripeBgPaint = Paint().apply {
        color = Color.parseColor("#FAFCFF")
        style = Paint.Style.FILL
    }
    val h1Paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkDark
        textSize = 13f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val h2Paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = primaryBlue
        textSize = 11.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val h3Paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkDark
        textSize = 10.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkBody
        textSize = 10f
    }
    val markerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkDark
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val tableHeaderTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkDark
        textSize = 9f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val tableCellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkBody
        textSize = 9f
    }

    val titleLayout = StaticLayout.Builder.obtain(docTitle, 0, docTitle.length, titlePaint, contentWidth.toInt())
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(2f, 1.15f)
        .build()

    val page1HeaderHeight = 18f + titleLayout.height + 6f + 16f + 14f
    val contHeaderHeight = 24f
    val bottomLimit = pageHeight - margin - footerReserve

    val blocks = parseMarkdownBlocks(markdownContent)
    val cmds = mutableListOf<DrawCmd>()

    fun makeStatic(text: CharSequence, paint: TextPaint, widthPx: Int, lineMult: Float = 1.24f): StaticLayout {
        val safeW = widthPx.coerceAtLeast(32)
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, safeW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(1.5f, lineMult)
            .build()
    }

    for (block in blocks) {
        when (block) {
            is PdfBlock.Heading -> {
                val (paint, topPad, bottomPad) = when (block.level) {
                    1 -> Triple(h1Paint, 8f, 4f)
                    2 -> Triple(h2Paint, 7f, 3f)
                    else -> Triple(h3Paint, 5f, 3f)
                }
                val styled = buildStyledInlineText(block.text, codeInk)
                val layout = makeStatic(styled, paint, contentWidth.toInt(), 1.18f)
                val totalH = topPad + layout.height + bottomPad
                cmds.add(object : DrawCmd {
                    override val height = totalH
                    override val keepWithNext = true
                    override fun draw(canvas: Canvas, topY: Float) {
                        canvas.withTranslation(margin, topY + topPad) { layout.draw(this) }
                    }
                })
            }

            is PdfBlock.Divider -> {
                cmds.add(object : DrawCmd {
                    override val height = 12f
                    override val keepWithNext = false
                    override fun draw(canvas: Canvas, topY: Float) {
                        canvas.drawLine(margin, topY + 6f, pageWidth - margin, topY + 6f, rulePaint)
                    }
                })
            }

            is PdfBlock.Quote -> {
                val padH = 10f
                val padV = 7f
                val styled = buildStyledInlineText(block.text, codeInk)
                val layout = makeStatic(styled, bodyPaint, (contentWidth - padH * 2).toInt(), 1.22f)
                val boxH = layout.height + padV * 2
                cmds.add(object : DrawCmd {
                    override val height = boxH + 6f
                    override val keepWithNext = false
                    override fun draw(canvas: Canvas, topY: Float) {
                        canvas.drawRect(margin, topY + 2f, pageWidth - margin, topY + 2f + boxH, quoteBgPaint)
                        canvas.drawLine(margin + 1.4f, topY + 2f, margin + 1.4f, topY + 2f + boxH, quoteBarPaint)
                        canvas.withTranslation(margin + padH, topY + 2f + padV) { layout.draw(this) }
                    }
                })
            }

            is PdfBlock.ListItem -> {
                val baseIndent = margin + (block.indentLevel * 16f)
                val markerWidth = max(20f, markerPaint.measureText(block.marker) + 7f)
                val textWidth = (pageWidth - margin - baseIndent - markerWidth).toInt()
                val styled = buildStyledInlineText(block.text, codeInk)
                val layout = makeStatic(styled, bodyPaint, textWidth, 1.24f)
                val rowH = layout.height + 4f
                cmds.add(object : DrawCmd {
                    override val height = rowH
                    override val keepWithNext = false
                    override fun draw(canvas: Canvas, topY: Float) {
                        val baseline = topY - layout.getLineAscent(0)
                        canvas.drawText(block.marker, baseIndent, baseline, markerPaint)
                        canvas.withTranslation(baseIndent + markerWidth, topY) { layout.draw(this) }
                    }
                })
            }

            is PdfBlock.Table -> {
                val colCount = block.headers.size.coerceAtLeast(1)
                val colWidths = FloatArray(colCount) { contentWidth / colCount }
                if (colCount >= 3 && (block.headers[0].equals("No", ignoreCase = true) || block.headers[0] == "#")) {
                    val narrowW = 32f
                    val restW = (contentWidth - narrowW) / (colCount - 1)
                    colWidths[0] = narrowW
                    for (c in 1 until colCount) colWidths[c] = restW
                }

                fun buildTableRowCmd(cells: List<String>, isHeader: Boolean, rowIndex: Int): DrawCmd {
                    val padX = 5f
                    val padY = 4f
                    val cellPaint = if (isHeader) tableHeaderTextPaint else tableCellPaint
                    val layouts = cells.mapIndexed { idx, txt ->
                        val styled = buildStyledInlineText(txt, codeInk)
                        makeStatic(styled, cellPaint, (colWidths[idx] - padX * 2).toInt(), 1.18f)
                    }
                    val maxContentH = layouts.maxOfOrNull { it.height.toFloat() } ?: 12f
                    val rowH = maxContentH + padY * 2
                    return object : DrawCmd {
                        override val height = rowH
                        override val keepWithNext = isHeader
                        override fun draw(canvas: Canvas, topY: Float) {
                            when {
                                isHeader -> canvas.drawRect(margin, topY, margin + contentWidth, topY + rowH, tableHeaderBgPaint)
                                rowIndex % 2 == 1 -> canvas.drawRect(margin, topY, margin + contentWidth, topY + rowH, tableStripeBgPaint)
                            }
                            var xCursor = margin
                            for (c in 0 until colCount) {
                                val w = colWidths[c]
                                canvas.drawRect(xCursor, topY, xCursor + w, topY + rowH, tableBorderPaint)
                                canvas.withTranslation(xCursor + padX, topY + padY) {
                                    layouts[c].draw(this)
                                }
                                xCursor += w
                            }
                        }
                    }
                }

                cmds.add(buildTableRowCmd(block.headers, isHeader = true, rowIndex = 0))
                block.rows.forEachIndexed { rIdx, rowCells ->
                    cmds.add(buildTableRowCmd(rowCells, isHeader = false, rowIndex = rIdx))
                }
                cmds.add(object : DrawCmd {
                    override val height = 6f
                    override val keepWithNext = false
                    override fun draw(canvas: Canvas, topY: Float) = Unit
                })
            }

            is PdfBlock.Paragraph -> {
                val styled = buildStyledInlineText(block.text, codeInk)
                val layout = makeStatic(styled, bodyPaint, contentWidth.toInt(), 1.26f)
                cmds.add(object : DrawCmd {
                    override val height = layout.height + 6f
                    override val keepWithNext = false
                    override fun draw(canvas: Canvas, topY: Float) {
                        canvas.withTranslation(margin, topY) { layout.draw(this) }
                    }
                })
            }
        }
    }

    // Phase 1: Paginate DrawCmds cleanly into A4 pages without splitting rows or leaving orphan headings
    val pages = mutableListOf<List<DrawCmd>>()
    var currentPageCmds = mutableListOf<DrawCmd>()
    var currentY = margin + page1HeaderHeight

    fun startNewPage() {
        pages.add(currentPageCmds)
        currentPageCmds = mutableListOf()
        currentY = margin + contHeaderHeight
    }

    for (idx in cmds.indices) {
        val cmd = cmds[idx]
        val nextCmd = cmds.getOrNull(idx + 1)
        val neededHeight = if (cmd.keepWithNext && nextCmd != null) cmd.height + minOf(nextCmd.height, 44f) else cmd.height

        if (currentPageCmds.isNotEmpty() && currentY + neededHeight > bottomLimit) {
            startNewPage()
        }
        currentPageCmds.add(cmd)
        currentY += cmd.height
    }
    if (currentPageCmds.isNotEmpty() || pages.isEmpty()) {
        pages.add(currentPageCmds)
    }

    // Phase 2: Render all pages with header + exact "Halaman X dari Y" footer
    val totalPages = pages.size
    val pdf = PdfDocument()
    try {
        pages.forEachIndexed { pageIdx, pageCmds ->
            val pageNum = pageIdx + 1
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            var yCursor = margin

            if (pageNum == 1) {
                canvas.drawText("$authorLabel • Kurikulum Merdeka".uppercase(Locale.ROOT), margin, yCursor + 9f, headerBrandPaint)
                yCursor += 18f
                canvas.withTranslation(margin, yCursor) { titleLayout.draw(this) }
                yCursor += titleLayout.height + 6f
                canvas.drawText("Dibuat pada $dateLabel", margin, yCursor + 8f, metaPaint)
                yCursor += 14f
                canvas.drawLine(margin, yCursor, pageWidth - margin, yCursor, dividerBluePaint)
                yCursor += 14f
            } else {
                canvas.drawText("$docTitle", margin, yCursor + 8f, metaPaint)
                canvas.drawLine(margin, yCursor + 13f, pageWidth - margin, yCursor + 13f, rulePaint)
                yCursor += contHeaderHeight
            }

            for (cmd in pageCmds) {
                cmd.draw(canvas, yCursor)
                yCursor += cmd.height
            }

            // Footer with page total
            val footerTop = pageHeight - margin - 14f
            canvas.drawLine(margin, footerTop, pageWidth - margin, footerTop, rulePaint)
            canvas.drawText("Akselerasi Edu • Dokumen Asisten AI Resmi", margin, footerTop + 12f, metaPaint)
            val pageLabel = "Halaman $pageNum dari $totalPages"
            val pageLabelW = metaPaint.measureText(pageLabel)
            canvas.drawText(pageLabel, pageWidth - margin - pageLabelW, footerTop + 12f, metaPaint)

            pdf.finishPage(page)
        }

        val outStream = ByteArrayOutputStream()
        pdf.writeTo(outStream)
        saveBytesToDownloads(
            context = context,
            fileName = fileName,
            mimeType = "application/pdf",
            bytes = outStream.toByteArray(),
        )
    } finally {
        pdf.close()
    }
}

fun exportAiReplyAsWordToDownloads(
    context: Context,
    markdownContent: String,
    authorLabel: String,
): Result<ExportedDocumentResult> = runCatching {
    val docTitle = suggestAiDocumentTitle(markdownContent)
    val fileName = "${sanitizeFileSlug(docTitle)}.doc"
    val html = markdownToWordHtml(docTitle, authorLabel, markdownContent)
    val bytes = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + html.toByteArray(Charsets.UTF_8)
    saveBytesToDownloads(
        context = context,
        fileName = fileName,
        mimeType = "application/msword",
        bytes = bytes,
    )
}

fun tryOpenExportedDocument(context: Context, exported: ExportedDocumentResult): Boolean {
    val uri = exported.uri ?: return false
    return try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, exported.mimeType)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(intent)
        true
    } catch (_: Throwable) {
        false
    }
}
