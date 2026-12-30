package com.umadnan.alkhayta.ui.components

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umadnan.alkhayta.domain.model.CanvasGeometry
import com.umadnan.alkhayta.ui.theme.EmeraldDeep
import com.umadnan.alkhayta.ui.theme.GoldChampagne
import com.umadnan.alkhayta.ui.theme.TextSecondary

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
            text = "معاينة الباترونة الهندسية (الخط الصلب = القص | المتقطع = الخياطة)",
            fontSize = 11.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(Color(0xFFFCFBF8), RoundedCornerShape(12.dp))
        ) {
            val w = size.width
            val h = size.height
            val pad = 28f
            val cutStroke = Stroke(width = 4f)
            val stitchStroke = Stroke(
                width = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )

            // شبكة قياس خفيفة بالخلفية
            val gridStep = 28f
            var gx = 0f
            while (gx <= w) {
                drawLine(Color(0xFFEAE5DC), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += gridStep
            }
            var gy = 0f
            while (gy <= h) {
                drawLine(Color(0xFFEAE5DC), Offset(0f, gy), Offset(w, gy), 1f)
                gy += gridStep
            }

            when (geometry.shapeKind) {
                "CIRCLE_SKIRT" -> {
                    val cx = pad + 20f
                    val cy = pad + 20f
                    val maxR = minOf(w, h) - pad * 2.2f
                    val innerR = (maxR * (geometry.radiusCm / maxOf(geometry.widthCm, 1.0)).toFloat()).coerceIn(28f, maxR * 0.55f)
                    val path = Path().apply {
                        moveTo(cx + innerR, cy)
                        lineTo(cx + maxR, cy)
                        quadraticBezierTo(cx + maxR * 0.85f, cy + maxR * 0.85f, cx, cy + maxR)
                        lineTo(cx, cy + innerR)
                        quadraticBezierTo(cx + innerR * 0.72f, cy + innerR * 0.72f, cx + innerR, cy)
                        close()
                    }
                    drawPath(path, EmeraldDeep, style = cutStroke)
                    drawCircle(GoldChampagne, radius = 6f, center = Offset(cx, cy))
                }

                "SLEEVE" -> {
                    val left = w * 0.2f
                    val right = w * 0.8f
                    val mid = w * 0.5f
                    val top = pad
                    val capY = top + (h - pad * 2) * 0.28f
                    val bottom = h - pad
                    val cuffInset = (right - left) * 0.18f

                    val cutPath = Path().apply {
                        moveTo(left + cuffInset, bottom)
                        lineTo(left, capY)
                        quadraticBezierTo(mid - 35f, top, mid, top)
                        quadraticBezierTo(mid + 35f, top, right, capY)
                        lineTo(right - cuffInset, bottom)
                        close()
                    }
                    drawPath(cutPath, EmeraldDeep, style = cutStroke)
                    drawLine(GoldChampagne, Offset(mid, top + 10f), Offset(mid, bottom - 10f), 2f)
                }

                "COLLAR" -> {
                    val left = pad * 1.4f
                    val right = w - pad * 1.4f
                    val top = h * 0.30f
                    val mid = h * 0.55f
                    val bottom = h * 0.75f
                    val path = Path().apply {
                        moveTo(left, mid)
                        lineTo(left - 8f, top)
                        lineTo(right + 8f, top)
                        lineTo(right, mid)
                        lineTo(right, bottom)
                        lineTo(left, bottom)
                        close()
                    }
                    drawPath(path, EmeraldDeep, style = cutStroke)
                    drawLine(GoldChampagne, Offset(left, mid), Offset(right, mid), 2.5f)
                }

                else -> {
                    // كورساج / فستان / قندورة / تنورة / سروال
                    val left = w * 0.25f
                    val right = w * 0.75f
                    val top = pad
                    val bottom = h - pad
                    val neckX = left + (right - left) * 0.32f
                    val neckY = top + (bottom - top) * 0.16f
                    val armY = top + (bottom - top) * 0.35f
                    val waistY = top + (bottom - top) * 0.55f
                    val waistInset = (right - left) * 0.09f

                    val cutPath = Path().apply {
                        moveTo(left, neckY)
                        quadraticBezierTo(left + 12f, top + 6f, neckX, top)
                        lineTo(right - 14f, top + 14f)
                        quadraticBezierTo(right - 22f, armY, right, armY)
                        lineTo(right - waistInset, waistY)
                        lineTo(right + 10f, bottom)
                        lineTo(left, bottom)
                        close()
                    }

                    val stitchPath = Path().apply {
                        moveTo(left + 7f, neckY + 6f)
                        quadraticBezierTo(left + 18f, top + 14f, neckX + 4f, top + 8f)
                        lineTo(right - 20f, top + 20f)
                        quadraticBezierTo(right - 28f, armY + 2f, right - 8f, armY + 6f)
                        lineTo(right - waistInset - 7f, waistY)
                        lineTo(right + 2f, bottom - 8f)
                        lineTo(left + 7f, bottom - 8f)
                        close()
                    }

                    drawPath(cutPath, EmeraldDeep, style = cutStroke)
                    drawPath(stitchPath, GoldChampagne, style = stitchStroke)

                    // خط النسيج (Grainline)
                    val grainX = left + (right - left) * 0.45f
                    drawLine(
                        Color(0xFF0F766E),
                        Offset(grainX, waistY - 30f),
                        Offset(grainX, bottom - 28f),
                        2.5f
                    )

                    // رمز بنسة الخصر
                    if (geometry.dartCm > 0.5) {
                        val dartX = left + (right - left) * 0.34f
                        val dartPath = Path().apply {
                            moveTo(dartX, waistY - 26f)
                            lineTo(dartX - 7f, waistY)
                            lineTo(dartX, waistY + 26f)
                            lineTo(dartX + 7f, waistY)
                            close()
                        }
                        drawPath(dartPath, GoldChampagne, style = Stroke(2f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "هامش الخياطة المضاف: $seamAllowanceCm سم | خط النسيج الطولي باللون الزمردي",
            fontSize = 11.sp,
            color = EmeraldDeep,
            fontWeight = FontWeight.SemiBold
        )
    }
}
