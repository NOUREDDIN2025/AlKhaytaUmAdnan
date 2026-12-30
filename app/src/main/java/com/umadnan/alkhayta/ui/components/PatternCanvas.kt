package com.umadnan.alkhayta.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umadnan.alkhayta.domain.model.CanvasGeometry
import com.umadnan.alkhayta.ui.theme.EmeraldDeep
import com.umadnan.alkhayta.ui.theme.GoldChampagne
import com.umadnan.alkhayta.ui.theme.TextSecondary
import kotlin.math.max
import kotlin.math.min

private fun f1(v: Double): String = String.format(java.util.Locale.US, "%.1f", v)

@Composable
fun PatternCanvasPreview(
    geometry: CanvasGeometry,
    seamAllowanceCm: Double,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, GoldChampagne.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "باترونة مقياسية حيّة تتشكل بالقياسات (الصلب = القص | المتقطع = الخياطة)",
            fontSize = 11.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(Color(0xFFFCFBF8), RoundedCornerShape(12.dp))
        ) {
            val w = size.width
            val h = size.height
            val pad = 42f
            val availW = max(80f, w - pad * 2f)
            val availH = max(80f, h - pad * 2f)

            val cutStroke = Stroke(width = 4f)
            val stitchStroke = Stroke(
                width = 2.6f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 7f), 0f)
            )
            val seamPxColor = EmeraldDeep
            val stitchColor = GoldChampagne

            val labelPaint = Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.parseColor("#134E4A")
                textSize = 26f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.parseColor("#9A6B32")
                textSize = 23f
                textAlign = Paint.Align.CENTER
            }

            // شبكة قياس خفيفة في الخلفية
            val gridStep = 28f
            var gx = 0f
            while (gx <= w) {
                drawLine(Color(0xFFEEE9DF), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += gridStep
            }
            var gy = 0f
            while (gy <= h) {
                drawLine(Color(0xFFEEE9DF), Offset(0f, gy), Offset(w, gy), 1f)
                gy += gridStep
            }

            val seamCm = max(0.0, seamAllowanceCm).toFloat()

            when (geometry.shapeKind) {
                "CIRCLE_SKIRT" -> {
                    val outerCm = max(10.0, geometry.widthCm).toFloat()
                    val innerCm = max(1.0, geometry.radiusCm).toFloat().coerceAtMost(outerCm * 0.75f)
                    val totalCm = outerCm + seamCm
                    val scale = min(availW / totalCm, availH / totalCm)

                    val cx = pad + (availW - totalCm * scale) * 0.25f
                    val cy = pad + (availH - totalCm * scale) * 0.25f
                    val rIn = innerCm * scale
                    val rOut = outerCm * scale
                    val rInCut = max(6f, (innerCm - seamCm) * scale)
                    val rOutCut = (outerCm + seamCm) * scale

                    val stitchPath = Path().apply {
                        moveTo(cx + rIn, cy)
                        lineTo(cx + rOut, cy)
                        quadraticBezierTo(cx + rOut * 0.85f, cy + rOut * 0.85f, cx, cy + rOut)
                        lineTo(cx, cy + rIn)
                        quadraticBezierTo(cx + rIn * 0.72f, cy + rIn * 0.72f, cx + rIn, cy)
                        close()
                    }
                    val cutPath = Path().apply {
                        moveTo(cx + rInCut, cy)
                        lineTo(cx + rOutCut, cy)
                        quadraticBezierTo(cx + rOutCut * 0.85f, cy + rOutCut * 0.85f, cx, cy + rOutCut)
                        lineTo(cx, cy + rInCut)
                        quadraticBezierTo(cx + rInCut * 0.72f, cy + rInCut * 0.72f, cx + rInCut, cy)
                        close()
                    }

                    drawPath(cutPath, seamPxColor, style = cutStroke)
                    drawPath(stitchPath, stitchColor, style = stitchStroke)
                    drawCircle(GoldChampagne, radius = 6f, center = Offset(cx, cy))

                    drawContext.canvas.nativeCanvas.drawText(
                        "R = ${f1(geometry.radiusCm)} سم",
                        cx + rIn * 0.9f,
                        cy - 10f,
                        labelPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "الخارجي = ${f1(geometry.widthCm)} سم",
                        cx + rOut * 0.55f,
                        cy + rOut * 0.55f,
                        subPaint
                    )
                }

                "SLEEVE" -> {
                    val bicepCm = max(12.0, geometry.hipHalfCm).toFloat()
                    val cuffCm = max(8.0, geometry.waistHalfCm).toFloat().coerceAtMost(bicepCm * 1.4f)
                    val lenCm = max(15.0, geometry.heightCm).toFloat()
                    val capCm = max(4.0, geometry.armholeDepthCm).toFloat().coerceAtMost(lenCm * 0.5f)
                    val maxWidthCm = max(bicepCm, cuffCm) + seamCm * 2f
                    val totalHCm = lenCm + seamCm * 2f

                    val scale = min(availW / maxWidthCm, availH / totalHCm)
                    val midX = w / 2f
                    val topY = (h - totalHCm * scale) / 2f + seamCm * scale
                    val capY = topY + capCm * scale
                    val botY = topY + lenCm * scale
                    val halfBicep = (bicepCm / 2f) * scale
                    val halfCuff = (cuffCm / 2f) * scale
                    val s = seamCm * scale

                    val stitchPath = Path().apply {
                        moveTo(midX - halfCuff, botY)
                        lineTo(midX - halfBicep, capY)
                        quadraticBezierTo(midX - halfBicep * 0.5f, topY, midX, topY)
                        quadraticBezierTo(midX + halfBicep * 0.5f, topY, midX + halfBicep, capY)
                        lineTo(midX + halfCuff, botY)
                        close()
                    }
                    val cutPath = Path().apply {
                        moveTo(midX - halfCuff - s, botY + s)
                        lineTo(midX - halfBicep - s, capY)
                        quadraticBezierTo(midX - (halfBicep + s) * 0.5f, topY - s, midX, topY - s)
                        quadraticBezierTo(midX + (halfBicep + s) * 0.5f, topY - s, midX + halfBicep + s, capY)
                        lineTo(midX + halfCuff + s, botY + s)
                        close()
                    }

                    drawPath(cutPath, seamPxColor, style = cutStroke)
                    drawPath(stitchPath, stitchColor, style = stitchStroke)
                    drawLine(EmeraldDeep.copy(alpha = 0.5f), Offset(midX, topY), Offset(midX, botY), 2f)

                    drawContext.canvas.nativeCanvas.drawText(
                        "عرض الذند ${f1(geometry.hipHalfCm)} سم",
                        midX,
                        capY - 8f,
                        labelPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "المعصم ${f1(geometry.waistHalfCm)} سم",
                        midX,
                        botY + s + 28f,
                        subPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "الطول ${f1(geometry.heightCm)} سم",
                        midX + halfBicep + s + 44f,
                        (topY + botY) / 2f,
                        labelPaint
                    )
                }

                "COLLAR" -> {
                    val colW = max(20.0, geometry.widthCm).toFloat()
                    val standH = max(1.5, geometry.neckDepthCm).toFloat()
                    val fallH = max(2.0, geometry.armholeDepthCm).toFloat()
                    val colH = standH + fallH
                    val scale = min(availW / (colW + seamCm * 2f), (availH * 0.65f) / (colH + seamCm * 2f))

                    val left = (w - colW * scale) / 2f
                    val right = left + colW * scale
                    val top = (h - colH * scale) / 2f
                    val midY = top + fallH * scale
                    val bottom = top + colH * scale
                    val s = seamCm * scale

                    val stitchPath = Path().apply {
                        moveTo(left, midY)
                        lineTo(left - 6f, top)
                        lineTo(right + 6f, top)
                        lineTo(right, midY)
                        lineTo(right, bottom)
                        lineTo(left, bottom)
                        close()
                    }
                    val cutPath = Path().apply {
                        moveTo(left - s, midY)
                        lineTo(left - 6f - s, top - s)
                        lineTo(right + 6f + s, top - s)
                        lineTo(right + s, midY)
                        lineTo(right + s, bottom + s)
                        lineTo(left - s, bottom + s)
                        close()
                    }

                    drawPath(cutPath, seamPxColor, style = cutStroke)
                    drawPath(stitchPath, stitchColor, style = stitchStroke)
                    drawLine(GoldChampagne, Offset(left, midY), Offset(right, midY), 2f)

                    drawContext.canvas.nativeCanvas.drawText(
                        "طول الياقة ${f1(geometry.widthCm)} سم",
                        w / 2f,
                        top - s - 12f,
                        labelPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "ارتفاع ${f1(geometry.heightCm)} سم",
                        w / 2f,
                        bottom + s + 28f,
                        subPaint
                    )
                }

                "TROUSERS" -> {
                    val thighW = max(15.0, geometry.widthCm).toFloat()
                    val lenCm = max(40.0, geometry.heightCm).toFloat()
                    val riseCm = max(14.0, geometry.armholeDepthCm).toFloat().coerceAtMost(lenCm * 0.45f)
                    val crotchExt = max(2.0, geometry.neckDepthCm).toFloat()
                    val ankleW = max(12.0, geometry.waistHalfCm * 0.72).toFloat()
                    val scale = min(availW / (thighW + seamCm * 2f), availH / (lenCm + seamCm * 2f))

                    val left = (w - thighW * scale) / 2f
                    val top = (h - lenCm * scale) / 2f
                    val riseY = top + riseCm * scale
                    val botY = top + lenCm * scale
                    val hipRight = left + (thighW - crotchExt) * scale
                    val crotchRight = left + thighW * scale
                    val ankleRight = left + ankleW * scale
                    val s = seamCm * scale

                    val stitchPath = Path().apply {
                        moveTo(left, top)
                        lineTo(hipRight, top)
                        lineTo(hipRight, riseY - crotchExt * scale * 0.4f)
                        quadraticBezierTo(hipRight + crotchExt * scale * 0.25f, riseY, crotchRight, riseY)
                        lineTo(ankleRight, botY)
                        lineTo(left, botY)
                        close()
                    }
                    val cutPath = Path().apply {
                        moveTo(left - s, top - s)
                        lineTo(hipRight + s, top - s)
                        lineTo(hipRight + s, riseY - crotchExt * scale * 0.4f)
                        quadraticBezierTo(hipRight + s + crotchExt * scale * 0.25f, riseY + s, crotchRight + s, riseY + s)
                        lineTo(ankleRight + s, botY + s)
                        lineTo(left - s, botY + s)
                        close()
                    }

                    drawPath(cutPath, seamPxColor, style = cutStroke)
                    drawPath(stitchPath, stitchColor, style = stitchStroke)
                    drawContext.canvas.nativeCanvas.drawText(
                        "عرض الفخذ ${f1(geometry.widthCm)} سم",
                        (left + crotchRight) / 2f,
                        riseY - 10f,
                        labelPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "الحجر ${f1(geometry.armholeDepthCm)} سم",
                        left - 34f,
                        (top + riseY) / 2f,
                        subPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "الطول ${f1(geometry.heightCm)} سم",
                        (left + ankleRight) / 2f,
                        botY + s + 28f,
                        labelPaint
                    )
                }

                "SKIRT" -> {
                    val waistQ = max(12.0, geometry.waistHalfCm).toFloat()
                    val hipQ = max(waistQ, geometry.hipHalfCm).toFloat()
                    val lenCm = max(25.0, geometry.heightCm).toFloat()
                    val hipYCm = min(20f, lenCm * 0.35f)
                    val scale = min(availW / (hipQ + seamCm * 2f), availH / (lenCm + seamCm * 2f))

                    val left = (w - hipQ * scale) / 2f
                    val top = (h - lenCm * scale) / 2f
                    val waistRight = left + waistQ * scale
                    val hipY = top + hipYCm * scale
                    val hipRight = left + hipQ * scale
                    val botY = top + lenCm * scale
                    val s = seamCm * scale

                    val stitchPath = Path().apply {
                        moveTo(left, top)
                        lineTo(waistRight, top)
                        quadraticBezierTo(hipRight, (top + hipY) / 2f, hipRight, hipY)
                        lineTo(hipRight, botY)
                        lineTo(left, botY)
                        close()
                    }
                    val cutPath = Path().apply {
                        moveTo(left - s, top - s)
                        lineTo(waistRight + s, top - s)
                        quadraticBezierTo(hipRight + s, (top + hipY) / 2f, hipRight + s, hipY)
                        lineTo(hipRight + s, botY + s)
                        lineTo(left - s, botY + s)
                        close()
                    }

                    drawPath(cutPath, seamPxColor, style = cutStroke)
                    drawPath(stitchPath, stitchColor, style = stitchStroke)
                    drawContext.canvas.nativeCanvas.drawText(
                        "الخصر ${f1(geometry.waistHalfCm)} سم",
                        (left + waistRight) / 2f,
                        top - s - 10f,
                        labelPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "الأرداف ${f1(geometry.hipHalfCm)} سم",
                        (left + hipRight) / 2f,
                        botY + s + 28f,
                        subPaint
                    )
                }

                else -> {
                    // BODICE / DRESS / ABAYA / KAFTAN / KIDS - رسم مقياسي حقيقي كامل
                    val maxWCm = max(15.0, geometry.widthCm).toFloat()
                    val heightCm = max(30.0, geometry.heightCm).toFloat()
                    val neckWCm = geometry.neckWidthCm.toFloat().coerceIn(4f, maxWCm * 0.55f)
                    val neckDCm = geometry.neckDepthCm.toFloat().coerceIn(2f, heightCm * 0.30f)
                    val shoulderCm = geometry.shoulderCm.toFloat().coerceIn(neckWCm + 2f, maxWCm)
                    val armDCm = geometry.armholeDepthCm.toFloat().coerceIn(10f, heightCm * 0.55f)
                    val waistCm = geometry.waistHalfCm.toFloat().coerceIn(10f, maxWCm)
                    val hemCm = geometry.hipHalfCm.toFloat().coerceIn(12f, maxWCm * 1.15f)
                    val waistYCm = min(heightCm * 0.85f, max(armDCm + 8f, 41f))

                    val scale = min(
                        availW / (max(maxWCm, hemCm) + seamCm * 2f),
                        availH / (heightCm + seamCm * 2f)
                    )

                    val left = (w - max(maxWCm, hemCm) * scale) / 2f
                    val top = (h - heightCm * scale) / 2f
                    val s = seamCm * scale

                    val neckX = left + neckWCm * scale
                    val neckY = top + neckDCm * scale
                    val shX = left + shoulderCm * scale
                    val shY = top + 3.2f * scale
                    val armY = top + armDCm * scale
                    val chestX = left + maxWCm * scale
                    val waistY = top + waistYCm * scale
                    val waistX = left + waistCm * scale
                    val botY = top + heightCm * scale
                    val hemX = left + hemCm * scale

                    val stitchPath = Path().apply {
                        moveTo(left, neckY)
                        quadraticBezierTo(left + neckWCm * scale * 0.65f, neckY * 0.35f + top * 0.65f, neckX, top)
                        lineTo(shX, shY)
                        quadraticBezierTo(shX - 6f, armY * 0.85f + shY * 0.15f, chestX, armY)
                        lineTo(waistX, waistY)
                        lineTo(hemX, botY)
                        lineTo(left, botY)
                        close()
                    }

                    val cutPath = Path().apply {
                        moveTo(left - s, neckY - s * 0.4f)
                        quadraticBezierTo(left + neckWCm * scale * 0.65f, neckY * 0.35f + top * 0.65f - s, neckX + s * 0.5f, top - s)
                        lineTo(shX + s, shY - s * 0.6f)
                        quadraticBezierTo(shX + s - 4f, armY * 0.85f + shY * 0.15f, chestX + s, armY)
                        lineTo(waistX + s, waistY)
                        lineTo(hemX + s, botY + s)
                        lineTo(left - s, botY + s)
                        close()
                    }

                    drawPath(cutPath, seamPxColor, style = cutStroke)
                    drawPath(stitchPath, stitchColor, style = stitchStroke)

                    // بنسة الخصر بحجم متناسب فعلياً مع قيمة dartCm
                    if (geometry.dartCm > 0.5) {
                        val dartX = left + waistCm * scale * 0.42f
                        val halfDartPx = (geometry.dartCm.toFloat() * scale) / 2f
                        val dartH = min(40f, (botY - top) * 0.22f)
                        val dartPath = Path().apply {
                            moveTo(dartX, waistY - dartH)
                            lineTo(dartX - halfDartPx, waistY)
                            lineTo(dartX, waistY + dartH * 0.7f)
                            lineTo(dartX + halfDartPx, waistY)
                            close()
                        }
                        drawPath(dartPath, GoldChampagne, style = Stroke(2.2f))
                    }

                    // أرقام القياسات مباشرة على الباترونة
                    drawContext.canvas.nativeCanvas.drawText(
                        "كتف ${f1(geometry.shoulderCm)}",
                        (neckX + shX) / 2f,
                        top - s - 10f,
                        labelPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "خصر ${f1(geometry.waistHalfCm)}",
                        waistX + s + 44f,
                        waistY + 6f,
                        subPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "طول ${f1(geometry.heightCm)} سم",
                        left - 44f,
                        (top + botY) / 2f,
                        labelPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "أسفل ${f1(geometry.hipHalfCm)} سم",
                        (left + hemX) / 2f,
                        botY + s + 28f,
                        labelPaint
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "مقياس حقيقي 1:1 | هامش القص الخارجي: ${f1(seamAllowanceCm)} سم",
            fontSize = 11.sp,
            color = EmeraldDeep,
            fontWeight = FontWeight.SemiBold
        )
    }
}