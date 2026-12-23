package com.example.data.export

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    private fun reportsDir(context: Context): File {
        return File(context.cacheDir, "reports").apply { mkdirs() }
    }

    fun generateCsv(
        context: Context,
        title: String,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<File> = runCatching {
        val safeName = title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").ifBlank { "export" }
        val file = File(reportsDir(context), "${safeName}_report.csv")
        val sb = StringBuilder()
        sb.appendLine(headers.joinToString(",") { csvEscape(it) })
        rows.forEach { row ->
            sb.appendLine(row.joinToString(",") { csvEscape(it) })
        }
        file.writeText(sb.toString())
        file
    }

    fun exportCsvAndShare(
        context: Context,
        title: String,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<File> = generateCsv(context, title, headers, rows).mapCatching { file ->
        shareFile(context, file, "text/csv", "Share $title CSV")
        file
    }

    fun generatePdf(
        context: Context,
        title: String,
        subtitle: String,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<File> = runCatching {
        val safeName = title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").ifBlank { "export" }
        val file = File(reportsDir(context), "${safeName}_report.pdf")

        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val lineHeight = 20f

        val headerBg = Paint().apply { color = Color.rgb(10, 17, 48) }
        val accentPaint = Paint().apply { color = Color.rgb(0, 200, 235) }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = Color.rgb(185, 205, 240)
            textSize = 10f
            isAntiAlias = true
        }
        val thPaint = Paint().apply {
            color = Color.rgb(14, 24, 62)
            textSize = 9.5f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val tdPaint = Paint().apply {
            color = Color.rgb(40, 48, 72)
            textSize = 9f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(218, 226, 242)
            strokeWidth = 1f
        }
        val rowTint = Paint().apply { color = Color.rgb(245, 248, 255) }

        val dateStamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        val colCount = headers.size.coerceAtLeast(1)
        val colWidth = (pageWidth - margin * 2) / colCount

        try {
            var pageNum = 1
            var rowIndex = 0
            while (rowIndex < rows.size || pageNum == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas

                // Banner header
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 86f, headerBg)
                canvas.drawRect(0f, 82f, pageWidth.toFloat(), 86f, accentPaint)
                canvas.drawText("PROGRESSVIEW 3D  |  $title", margin, 38f, titlePaint)
                canvas.drawText("$subtitle  •  Generated: $dateStamp  •  Sample/Demo Data", margin, 60f, subPaint)

                var y = 114f
                headers.forEachIndexed { cIdx, h ->
                    canvas.drawText(h.take(18), margin + cIdx * colWidth, y, thPaint)
                }
                y += 8f
                canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
                y += 16f

                while (rowIndex < rows.size && y < pageHeight - 54f) {
                    if (rowIndex % 2 == 1) {
                        canvas.drawRect(margin - 4f, y - 12f, pageWidth - margin + 4f, y + 6f, rowTint)
                    }
                    val r = rows[rowIndex]
                    r.forEachIndexed { cIdx, cell ->
                        if (cIdx < colCount) {
                            canvas.drawText(cell.take(20), margin + cIdx * colWidth, y, tdPaint)
                        }
                    }
                    y += lineHeight
                    rowIndex++
                }

                if (rows.isEmpty()) {
                    canvas.drawText("No records available for this report.", margin, y, tdPaint)
                }

                canvas.drawText("ProgressView 3D Ultimate • Page $pageNum", margin, pageHeight - 22f, tdPaint)
                pdf.finishPage(page)
                pageNum++
                if (rowIndex >= rows.size) break
            }

            FileOutputStream(file).use { pdf.writeTo(it) }
        } finally {
            pdf.close()
        }
        file
    }

    fun exportPdfAndShare(
        context: Context,
        title: String,
        subtitle: String,
        headers: List<String>,
        rows: List<List<String>>
    ): Result<File> = generatePdf(context, title, subtitle, headers, rows).mapCatching { file ->
        shareFile(context, file, "application/pdf", "Share $title PDF")
        file
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (e: ActivityNotFoundException) {
            throw IllegalStateException("No app available to share this report.", e)
        }
    }
}
