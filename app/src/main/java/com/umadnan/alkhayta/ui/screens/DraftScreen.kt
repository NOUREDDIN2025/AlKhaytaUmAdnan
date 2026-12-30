package com.umadnan.alkhayta.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umadnan.alkhayta.data.local.PatternRecordEntity
import com.umadnan.alkhayta.domain.engine.PatternMathEngine
import com.umadnan.alkhayta.domain.model.*
import com.umadnan.alkhayta.domain.util.DateHelper
import com.umadnan.alkhayta.domain.util.PdfExporter
import com.umadnan.alkhayta.ui.components.PatternCanvasPreview
import com.umadnan.alkhayta.ui.theme.*

@Composable
fun DraftScreen(
    selectedType: PatternType,
    onTypeChange: (PatternType) -> Unit,
    prefillRecord: PatternRecordEntity? = null,
    onPrefillConsumed: () -> Unit = {},
    onSaveRecord: (
        clientName: String,
        type: PatternType,
        measurements: BodyMeasurements,
        result: PatternResult,
        notes: String
    ) -> Unit
) {
    val context = LocalContext.current
    var clientName by remember { mutableStateOf("") }
    var bust by remember { mutableStateOf("96") }
    var waist by remember { mutableStateOf("76") }
    var hip by remember { mutableStateOf("102") }
    var shoulder by remember { mutableStateOf("40") }
    var backLen by remember { mutableStateOf("41") }
    var frontLen by remember { mutableStateOf("43") }
    var length by remember { mutableStateOf("115") }
    var sleeveLen by remember { mutableStateOf("58") }
    var bicep by remember { mutableStateOf("32") }
    var wrist by remember { mutableStateOf("20") }
    var neck by remember { mutableStateOf("36") }
    var rise by remember { mutableStateOf("26") }
    var seam by remember { mutableStateOf("1.5") }
    var hem by remember { mutableStateOf("3.0") }
    var fabricWidth by remember { mutableStateOf("150") }
    var notes by remember { mutableStateOf("") }
    var ease by remember { mutableStateOf(EaseLevel.STANDARD) }
    var neckline by remember { mutableStateOf(NecklineType.ROUND) }
    var fabric by remember { mutableStateOf(FabricType.CREPE) }
    var showBackPiece by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(prefillRecord) {
        prefillRecord?.let { r ->
            clientName = r.clientName
            bust = r.bustCm.toString()
            waist = r.waistCm.toString()
            hip = r.hipCm.toString()
            shoulder = r.shoulderWidthCm.toString()
            length = r.garmentLengthCm.toString()
            sleeveLen = r.sleeveLengthCm.toString()
            neck = r.neckCm.toString()
            seam = r.seamAllowanceCm.toString()
            notes = r.notes
            PatternType.entries.find { it.name == r.patternTypeName }?.let { onTypeChange(it) }
            onPrefillConsumed()
        }
    }

    val measurements = BodyMeasurements(
        bustCm = bust.toDoubleOrNull() ?: 0.0,
        waistCm = waist.toDoubleOrNull() ?: 0.0,
        hipCm = hip.toDoubleOrNull() ?: 0.0,
        shoulderWidthCm = shoulder.toDoubleOrNull() ?: 0.0,
        backLengthCm = backLen.toDoubleOrNull() ?: 41.0,
        frontLengthCm = frontLen.toDoubleOrNull() ?: 43.0,
        garmentLengthCm = length.toDoubleOrNull() ?: 110.0,
        sleeveLengthCm = sleeveLen.toDoubleOrNull() ?: 58.0,
        bicepCm = bicep.toDoubleOrNull() ?: 32.0,
        wristCm = wrist.toDoubleOrNull() ?: 20.0,
        neckCm = neck.toDoubleOrNull() ?: 36.0,
        riseDepthCm = rise.toDoubleOrNull() ?: 26.0,
        seamAllowanceCm = seam.toDoubleOrNull() ?: 1.5,
        hemAllowanceCm = hem.toDoubleOrNull() ?: 3.0,
        fabricWidthCm = fabricWidth.toDoubleOrNull() ?: 150.0,
        easeLevel = ease,
        necklineType = neckline,
        fabricType = fabric
    )

    val result = remember(selectedType, measurements) {
        PatternMathEngine.calculate(selectedType, measurements)
    }

    // تعديل هندسة العرض عند اختيار قطعة الخلف (رقبة أعلى 2 سم وإبط أخف عمقاً)
    val displayGeometry = remember(result.canvasPoints, showBackPiece) {
        if (showBackPiece && result.canvasPoints.shapeKind == "BODICE") {
            result.canvasPoints.copy(
                neckDepthCm = 2.0,
                armholeDepthCm = (result.canvasPoints.armholeDepthCm - 1.0).coerceAtLeast(10.0)
            )
        } else {
            result.canvasPoints
        }
    }

    val today = remember { DateHelper.now() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "تصميم باترونة: ${selectedType.titleAr}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldDeep
            )
            Text(
                text = "تاريخ اليوم: ${today.hijri}  |  ${today.gregorian}",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PatternType.entries) { type ->
                    FilterChip(
                        selected = type == selectedType,
                        onClick = { onTypeChange(type) },
                        label = { Text(type.titleAr, fontSize = 12.sp) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it; savedBanner = false },
                label = { Text("اسم الزبونة / المشروع") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("القياسات الأساسية (بالسنتيمتر سم)", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("الصدر", bust, { bust = it; savedBanner = false }, Modifier.weight(1f))
                        NumField("الخصر", waist, { waist = it; savedBanner = false }, Modifier.weight(1f))
                        NumField("الأرداف", hip, { hip = it; savedBanner = false }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("الكتفين", shoulder, { shoulder = it }, Modifier.weight(1f))
                        NumField("طول الظهر", backLen, { backLen = it }, Modifier.weight(1f))
                        NumField("طول الأمام", frontLen, { frontLen = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("الطول الكلي", length, { length = it }, Modifier.weight(1f))
                        NumField("طول الكم", sleeveLen, { sleeveLen = it }, Modifier.weight(1f))
                        NumField("الذند", bicep, { bicep = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("الرقبة", neck, { neck = it }, Modifier.weight(1f))
                        NumField("المعصم", wrist, { wrist = it }, Modifier.weight(1f))
                        NumField("عمق الحجر", rise, { rise = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("هامش خياطة", seam, { seam = it }, Modifier.weight(1f))
                        NumField("هامش ثنية", hem, { hem = it }, Modifier.weight(1f))
                        NumField("عرض القماش", fabricWidth, { fabricWidth = it }, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("خيارات القصة والقماش", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    Text("مقدار الوسع (الراحة):", fontSize = 12.sp, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EaseLevel.entries) { e ->
                            FilterChip(selected = ease == e, onClick = { ease = e }, label = { Text(e.titleAr, fontSize = 11.sp) })
                        }
                    }
                    Text("شكل الرقبة:", fontSize = 12.sp, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NecklineType.entries) { n ->
                            FilterChip(selected = neckline == n, onClick = { neckline = n }, label = { Text(n.titleAr, fontSize = 11.sp) })
                        }
                    }
                    Text("نوع القماش (لحساب الانكماش):", fontSize = 12.sp, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FabricType.entries) { f ->
                            FilterChip(selected = fabric == f, onClick = { fabric = f }, label = { Text(f.titleAr, fontSize = 11.sp) })
                        }
                    }
                }
            }
        }

        if (result.warnings.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        result.warnings.forEach { w ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(w, color = TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        if (result.canvasPoints.shapeKind == "BODICE") {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showBackPiece,
                        onClick = { showBackPiece = false },
                        label = { Text("قطعة الأمام") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = showBackPiece,
                        onClick = { showBackPiece = true },
                        label = { Text("قطعة الخلف") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            PatternCanvasPreview(
                geometry = displayGeometry,
                seamAllowanceCm = measurements.seamAllowanceCm
            )
        }

        // أزرار تصدير PDF ومشاركة الطلبية عبر WhatsApp
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        PdfExporter.exportAndShare(context, clientName, measurements, result, today, notes)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    enabled = result.isValid
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تصدير PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        PdfExporter.shareOrderText(context, clientName, measurements, result, today, notes)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("مشاركة الطلبية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("النتائج المحسوبة بدقة", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                        Text(
                            "القماش: ${result.recommendedFabricMeters} م",
                            color = GoldChampagne,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider()
                    result.metrics.forEach { metric ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(metric.label, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                                if (metric.note.isNotEmpty()) {
                                    Text(metric.note, fontSize = 11.sp, color = TextSecondary)
                                }
                            }
                            Text("${metric.valueCm} سم", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GoldSoft),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("خطوات القص والتنفيذ", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    result.cuttingInstructions.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", fontSize = 12.sp, color = TextPrimary)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات إضافية (لون القماش، التعديلات، الموعد)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )
        }

        item {
            Button(
                onClick = {
                    val safeName = clientName.trim().ifEmpty { "عمل بدون اسم" }
                    onSaveRecord(safeName, selectedType, measurements, result, notes.trim())
                    savedBanner = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                enabled = result.isValid
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("تسجيل العمل في السجل الدائم", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            if (savedBanner) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تم الحفظ بنجاح بالتاريخ الهجري والميلادي!", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun NumField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d*$"))) {
                onValueChange(input)
            }
        },
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
        shape = RoundedCornerShape(10.dp)
    )
}