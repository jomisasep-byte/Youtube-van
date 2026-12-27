package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.model.ExportFormat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReportPayload(
    val title: String,
    val keyword: String,
    val summaryLines: List<String>,
    val headers: List<String>,
    val rows: List<List<String>>,
    val recommendations: List<String> = emptyList()
)

object ReportExporter {

    fun generateReportFile(
        context: Context,
        payload: ReportPayload,
        format: ExportFormat
    ): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeTitle = payload.title.replace(Regex("[^a-zA-Z0-9]+"), "_").take(24).trim('_').ifEmpty { "shinobi" }
        val file = File(dir, "rivankhand_${safeTitle}_${stamp}.${format.extension}")

        when (format) {
            ExportFormat.CSV -> writeCsv(file, payload)
            ExportFormat.JSON -> writeJson(file, payload)
            ExportFormat.PDF -> writePdf(context, file, payload)
        }
        return file
    }

    fun shareFile(context: Context, file: File, format: ExportFormat) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "YOUTUBE RIVANKHAND — ${file.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share ${format.label}"))
    }

    private fun writeCsv(file: File, payload: ReportPayload) {
        val sb = StringBuilder()
        sb.appendLine("# YOUTUBE RIVANKHAND - SHINOBI RESEARCH SYSTEM")
        sb.appendLine("# Report: ${payload.title}")
        sb.appendLine("# Keyword: ${payload.keyword}")
        sb.appendLine(payload.headers.joinToString(",") { escapeCsv(it) })
        payload.rows.forEach { row ->
            sb.appendLine(row.joinToString(",") { escapeCsv(it) })
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\n", " ").replace("\r", " ")
        return "\"" + clean.replace("\"", "\"\"") + "\""
    }

    private fun writeJson(file: File, payload: ReportPayload) {
        val root = JSONObject().apply {
            put("app", "YOUTUBE RIVANKHAND")
            put("system", "SHINOBI RESEARCH SYSTEM")
            put("generatedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()))
            put("title", payload.title)
            put("keyword", payload.keyword)
            put("summary", JSONArray(payload.summaryLines))
            put("recommendations", JSONArray(payload.recommendations))
            val itemsArray = JSONArray()
            payload.rows.forEach { row ->
                val obj = JSONObject()
                payload.headers.forEachIndexed { idx, key ->
                    obj.put(key, row.getOrElse(idx) { "" })
                }
                itemsArray.put(obj)
            }
            put("data", itemsArray)
        }
        file.writeText(root.toString(2), Charsets.UTF_8)
    }

    private fun writePdf(context: Context, file: File, payload: ReportPayload) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.rgb(8, 10, 18) }
        val orangePaint = Paint().apply { color = Color.rgb(255, 107, 0); isAntiAlias = true }
        val bluePaint = Paint().apply { color = Color.rgb(41, 121, 255); isAntiAlias = true }
        val titlePaint = Paint().apply { color = Color.WHITE; textSize = 18f; isFakeBoldText = true; isAntiAlias = true }
        val subPaint = Paint().apply { color = Color.rgb(255, 160, 0); textSize = 10f; isFakeBoldText = true; isAntiAlias = true }
        val bodyPaint = Paint().apply { color = Color.rgb(218, 226, 245); textSize = 9.5f; isAntiAlias = true }
        val mutedPaint = Paint().apply { color = Color.rgb(145, 158, 184); textSize = 8.5f; isAntiAlias = true }
        val cardPaint = Paint().apply { color = Color.rgb(18, 24, 40) }

        fun drawPageChrome(c: Canvas, isFirst: Boolean) {
            c.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)
            c.drawRect(0f, 0f, pageWidth / 2f, 5f, orangePaint)
            c.drawRect(pageWidth / 2f, 0f, pageWidth.toFloat(), 5f, bluePaint)
            if (isFirst) {
                val logo = runCatching {
                    BitmapFactory.decodeResource(context.resources, R.drawable.img_emblem_ninja)
                }.getOrNull()
                if (logo != null) {
                    c.drawBitmap(logo, null, Rect(32, 22, 74, 64), null)
                    logo.recycle()
                }
                c.drawText("YOUTUBE RIVANKHAND", 86f, 41f, titlePaint)
                c.drawText("SHINOBI RESEARCH SYSTEM  •  POWERED BY YOUTUBE DATA API V3", 86f, 57f, subPaint)
                c.drawRect(32f, 74f, pageWidth - 32f, 76f, orangePaint)
            }
            c.drawText("WhatsApp Official: 083196981791  •  Page $pageNum", 32f, pageHeight - 20f, mutedPaint)
        }

        drawPageChrome(canvas, true)
        var y = 100f

        canvas.drawText(payload.title.take(65), 32f, y, titlePaint)
        y += 18f
        canvas.drawText("Query / Focus: ${payload.keyword.ifBlank { "N/A" }}  •  Generated: ${SimpleDateFormat("dd MMM yyyy HH:mm", Locale.US).format(Date())}", 32f, y, mutedPaint)
        y += 18f

        payload.summaryLines.take(6).forEach { line ->
            canvas.drawRect(32f, y - 11f, pageWidth - 32f, y + 6f, cardPaint)
            canvas.drawText(line.take(92), 40f, y, bodyPaint)
            y += 20f
        }

        y += 10f
        canvas.drawText("DATA ENTRIES (${payload.rows.size})", 32f, y, subPaint)
        y += 14f

        payload.rows.forEachIndexed { idx, row ->
            if (y > pageHeight - 60f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                drawPageChrome(canvas, false)
                y = 36f
            }
            val line = "${idx + 1}. " + row.take(4).joinToString("  |  ") { it.take(36) }
            canvas.drawText(line.take(102), 32f, y, bodyPaint)
            y += 14f
        }

        if (payload.recommendations.isNotEmpty()) {
            y += 12f
            if (y > pageHeight - 90f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                drawPageChrome(canvas, false)
                y = 36f
            }
            canvas.drawText("RECOMMENDATIONS", 32f, y, subPaint)
            y += 14f
            payload.recommendations.forEach { rec ->
                if (y > pageHeight - 40f) {
                    pdf.finishPage(page)
                    pageNum++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    drawPageChrome(canvas, false)
                    y = 36f
                }
                canvas.drawText("• ${rec.take(98)}", 32f, y, bodyPaint)
                y += 13f
            }
        }

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
    }
}
