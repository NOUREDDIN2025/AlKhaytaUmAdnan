package com.umadnan.alkhayta.domain.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.umadnan.alkhayta.domain.model.BodyMeasurements
import com.umadnan.alkhayta.domain.model.PatternResult
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    fun exportAndShare(
        context: Context,
        clientName: String,
        measurements: BodyMeasurements,
        result: PatternResult,
        dualDate: DualDate,
        notes: String
    ) {
        val doc = PdfDocument()
        // صفحة A4 قياسية بالنقاط (1 نقطة = 1/72 بوصة)
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        val titlePaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#134E4A")
            textSize = 20f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#1F2933")
            textSize = 11.5f
            textAlign = Paint.Align.RIGHT
        }
        val goldPaint = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#9A6B32")
            textSize = 12f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#C69C6D")
            strokeWidth = 1.5f
        }
        val boxPaint = Paint().apply {
            color = Color.parseColor("#134E4A")
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
        }

        val rightX = 555f
        var y = 50f

        c.drawText("الخيطة ام عدنان — بطاقة باترونة للطباعة", rightX, y, titlePaint)
        y += 22f
        c.drawText("الزبونة / المشروع: ${clientName.ifBlank { "بدون اسم" }}", rightX, y, goldPaint)
        y += 18f
        c.drawText("الموديل: ${result.patternType.titleAr}  |  القماش: ${measurements.fabricType.titleAr} (${result.recommendedFabricMeters} م)", rightX, y, bodyPaint)
        y += 16f
        c.drawText("هجري: ${dualDate.hijri}   |   ميلادي: ${dualDate.gregorian}", rightX, y, bodyPaint)
        y += 14f
        c.drawLine(40f, y, rightX, y, linePaint)
        y += 22f

        // مربع اختبار المقياس الحقيقي 5×5 سم (5 / 2.54 * 72 = 141.73 pt)
        val sq = 141.73f
        c.drawRect(45f, y, 45f + sq, y + sq, boxPaint)
        val sqText = Paint().apply {
            isAntiAlias = true
            color = Color.parseColor("#134E4A")
            textSize = 10f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText("مربع اختبار المقياس", 45f + sq / 2f, y + sq / 2f - 6f, sqText)
        c.drawText("5 × 5 سم (اطبع 100%)", 45f + sq / 2f, y + sq / 2f + 10f, sqText)

        var ly = y + 14f
        c.drawText("القياسات الأساسية (سم):", rightX, ly, goldPaint)
        ly += 18f
        c.drawText("الصدر: ${measurements.bustCm} | الخصر: ${measurements.waistCm} | الأرداف: ${measurements.hipCm}", rightX, ly, bodyPaint)
        ly += 16f
        c.drawText("الكتفين: ${measurements.shoulderWidthCm} | طول الظهر: ${measurements.backLengthCm} | طول الأمام: ${measurements.frontLengthCm}", rightX, ly, bodyPaint)
        ly += 16f
        c.drawText("الطول الكلي: ${measurements.garmentLengthCm} | الكم: ${measurements.sleeveLengthCm} | الرقبة: ${measurements.neckCm}", rightX, ly, bodyPaint)
        ly += 16f
        c.drawText("هامش الخياطة: ${measurements.seamAllowanceCm} | الثنية: ${measurements.hemAllowanceCm} | الوسع: ${measurements.easeLevel.titleAr}", rightX, ly, bodyPaint)

        y = maxOf(y + sq + 24f, ly + 26f)
        c.drawLine(40f, y, rightX, y, linePaint)
        y += 22f

        c.drawText("القياسات المحسوبة للتنفيذ:", rightX, y, goldPaint)
        y += 18f
        for (m in result.metrics) {
            c.drawText("• ${m.label}: ${m.valueCm} سم", rightX, y, bodyPaint)
            y += 16f
            if (y > 760f) break
        }

        y += 10f
        c.drawLine(40f, y, rightX, y, linePaint)
        y += 20f
        c.drawText("خطوات القص:", rightX, y, goldPaint)
        y += 18f
        result.cuttingInstructions.forEachIndexed { idx, step ->
            if (y < 800f) {
                c.drawText("${idx + 1}. $step", rightX, y, bodyPaint)
                y += 16f
            }
        }

        if (notes.isNotBlank() && y < 810f) {
            y += 8f
            c.drawText("ملاحظات: $notes", rightX, y, goldPaint)
        }

        doc.finishPage(page)

        val dir = File(context.cacheDir, "pdfs")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "alkhayta_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "باترونة ${result.patternType.titleAr} - الخيطة ام عدنان")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "طباعة أو مشاركة PDF"))
    }

    fun shareOrderText(
        context: Context,
        clientName: String,
        measurements: BodyMeasurements,
        result: PatternResult,
        dualDate: DualDate,
        notes: String
    ) {
        val sb = StringBuilder()
        sb.appendLine("✦ الخيطة ام عدنان — بطاقة طلبية ✦")
        sb.appendLine("الزبونة: ${clientName.ifBlank { "بدون اسم" }}")
        sb.appendLine("الموديل: ${result.patternType.titleAr}")
        sb.appendLine("التاريخ: ${dualDate.hijri} | ${dualDate.gregorian}")
        sb.appendLine("القماش: ${measurements.fabricType.titleAr} — المطلوب: ${result.recommendedFabricMeters} متر")
        sb.appendLine("القياسات: صدر ${measurements.bustCm} | خصر ${measurements.waistCm} | أرداف ${measurements.hipCm} | طول ${measurements.garmentLengthCm} سم")
        if (notes.isNotBlank()) sb.appendLine("ملاحظات: $notes")

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة الطلبية"))
    }
}