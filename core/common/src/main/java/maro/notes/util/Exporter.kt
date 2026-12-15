package maro.notes.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** One line of a note flattened for export. */
data class ExportLine(val text: String, val bold: Boolean = false, val size: Float = 11f, val indent: Float = 0f)

/**
 * Turns a note into a file the user can hand to someone else: a PDF laid out
 * with the platform text engine, or a minimal DOCX that Word and Google Docs
 * both open.
 */
object Exporter {

    private fun dir(context: Context): File = File(context.filesDir, "exports").apply { mkdirs() }

    private fun safeName(title: String): String =
        title.ifBlank { "Note" }.replace(Regex("[^A-Za-z0-9 \\u0600-\\u06FF_-]"), "_").take(48).trim()

    fun writePdf(context: Context, title: String, lines: List<ExportLine>): File? = try {
        val out = File(dir(context), "${safeName(title)}.pdf")
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 48f
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 11f
        }
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin

        fun newPage() {
            document.finishPage(page)
            pageNumber += 1
            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            canvas = page.canvas
            y = margin
        }

        lines.forEach { line ->
            paint.textSize = line.size
            paint.typeface = if (line.bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            val width = (pageWidth - margin * 2 - line.indent).toInt().coerceAtLeast(80)
            val layout = StaticLayout.Builder
                .obtain(line.text.ifBlank { " " }, 0, line.text.ifBlank { " " }.length, paint, width)
                .setLineSpacing(2f, 1f)
                .build()
            if (y + layout.height > pageHeight - margin) newPage()
            canvas.save()
            canvas.translate(margin + line.indent, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 4f
        }
        document.finishPage(page)
        out.outputStream().use { document.writeTo(it) }
        document.close()
        out
    } catch (_: Throwable) {
        null
    }

    fun writeDocx(context: Context, title: String, lines: List<ExportLine>): File? = try {
        val out = File(dir(context), "${safeName(title)}.docx")
        ZipOutputStream(out.outputStream().buffered()).use { zip ->
            fun entry(name: String, body: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(body.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            entry(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>""",
            )
            entry(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>""",
            )
            val body = buildString {
                append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                append("""<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>""")
                lines.forEach { line ->
                    val escaped = line.text
                        .replace("&", "&amp;")
                        .replace("<", "&lt;")
                        .replace(">", "&gt;")
                    val props = buildString {
                        if (line.bold) append("<w:b/>")
                        append("<w:sz w:val=\"${(line.size * 2).toInt()}\"/>")
                    }
                    append("<w:p><w:pPr><w:spacing w:after=\"80\"/></w:pPr><w:r><w:rPr>$props</w:rPr>")
                    append("<w:t xml:space=\"preserve\">").append(escaped).append("</w:t></w:r></w:p>")
                }
                append("</w:body></w:document>")
            }
            entry("word/document.xml", body)
        }
        out
    } catch (_: Throwable) {
        null
    }
}
