package com.umadnan.alkhayta.domain.engine

import com.umadnan.alkhayta.domain.model.*
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.round

object PatternMathEngine {

    private fun r1(value: Double): Double = round(value * 10.0) / 10.0

    fun validate(type: PatternType, m: BodyMeasurements): List<String> {
        val errors = mutableListOf<String>()
        if (m.bustCm < 45 || m.bustCm > 180) {
            errors.add("دوران الصدر خارج النطاق المنطقي (45 – 180 سم).")
        }
        if (m.waistCm < 40 || m.waistCm > 170) {
            errors.add("دوران الخصر خارج النطاق المنطقي (40 – 170 سم).")
        }
        if (m.hipCm < 50 || m.hipCm > 200) {
            errors.add("دوران الأرداف خارج النطاق المنطقي (50 – 200 سم).")
        }
        if (m.shoulderWidthCm < 20 || m.shoulderWidthCm > 65) {
            errors.add("عرض الكتفين خارج النطاق المنطقي (20 – 65 سم).")
        }
        if (m.seamAllowanceCm < 0.0 || m.seamAllowanceCm > 5.0) {
            errors.add("هامش الخياطة يجب أن يكون بين 0 و 5 سم.")
        }
        if (type != PatternType.SKIRT_STRAIGHT &&
            type != PatternType.SKIRT_FULL_CIRCLE &&
            type != PatternType.SKIRT_HALF_CIRCLE &&
            type != PatternType.SKIRT_QUARTER_CIRCLE &&
            m.waistCm > m.bustCm * 1.25
        ) {
            errors.add("تنبيه دقة: دوران الخصر أكبر بكثير من الصدر، يُرجى إعادة القياس للتأكد.")
        }
        if (m.hipCm < m.waistCm * 0.90) {
            errors.add("تنبيه دقة: دوران الأرداف أقل من الخصر، يُرجى التحقق من شريط القياس.")
        }
        return errors
    }

    fun calculate(type: PatternType, m: BodyMeasurements): PatternResult {
        val warnings = validate(type, m)
        val ease = m.easeLevel.cmAdd
        val bustWithEase = m.bustCm + ease
        val waistWithEase = m.waistCm + (ease * 0.75)
        val hipWithEase = m.hipCm + ease

        val qBust = r1(bustWithEase / 4.0)
        val qWaist = r1(waistWithEase / 4.0)
        val qHip = r1(hipWithEase / 4.0)
        val halfShoulder = r1(m.shoulderWidthCm / 2.0)
        val neckWidth = r1(m.neckCm / 6.0 + 1.0)
        val backNeckDepth = r1(2.0)
        val frontNeckDepth = r1(max(5.0, neckWidth + 1.5 + m.necklineType.extraDepthCm))
        val armholeDepth = r1(m.bustCm / 6.0 + 4.5 + (if (m.easeLevel == EaseLevel.ABAYA) 2.5 else 0.0))
        val waistDart = r1(max(0.0, (qBust - qWaist) * 0.55).coerceAtMost(3.5))
        val bustDart = r1(max(0.0, m.frontLengthCm - m.backLengthCm))

        val metrics = mutableListOf<CalculatedMetric>()
        val steps = mutableListOf<String>()
        val fabricMeters: Double
        val geom: CanvasGeometry

        when (type) {
            PatternType.SKIRT_FULL_CIRCLE,
            PatternType.SKIRT_HALF_CIRCLE,
            PatternType.SKIRT_QUARTER_CIRCLE -> {
                val factor = when (type) {
                    PatternType.SKIRT_FULL_CIRCLE -> 2.0 * PI
                    PatternType.SKIRT_HALF_CIRCLE -> PI
                    else -> PI / 2.0
                }
                val radius = r1(waistWithEase / factor)
                val totalLength = r1(m.garmentLengthCm + m.hemAllowanceCm)
                val outerRadius = r1(radius + totalLength)

                metrics.add(CalculatedMetric("نصف قطر الخصر (R)", radius, "مقاس دقيق لقوس الخصر"))
                metrics.add(CalculatedMetric("نصف القطر الخارجي", outerRadius, "مع طول التنورة والثنية"))
                metrics.add(CalculatedMetric("هامش الخياطة المضاف", m.seamAllowanceCm, "يُضاف لأعلى الخصر والجوانب"))
                metrics.add(CalculatedMetric("طول السحاب المقترح", 18.0, "سحاب مخفي جانبي أو خلفي"))

                val rawFabric = if (type == PatternType.SKIRT_FULL_CIRCLE) (outerRadius * 2.0 + 15.0) / 100.0
                else if (type == PatternType.SKIRT_HALF_CIRCLE) (outerRadius + totalLength + 10.0) / 100.0
                else (outerRadius + 15.0) / 100.0

                fabricMeters = calculateFabricWithShrinkage(rawFabric, m.fabricType)
                steps.add("اطوِ القماش حسب زاوية الكلوش المطلوبة مع التأكد من استقامة الحاشية.")
                steps.add("ثبّت نقطة المركز وارسم قوس الخصر بنصف قطر $radius سم.")
                steps.add("انزل من قوس الخصر بمقدار ${m.garmentLengthCm} سم + ثنية ${m.hemAllowanceCm} سم.")
                steps.add("اترك القماش معلقاً 24 ساعة قبل الخياطة النهائية للثنية لتساوي الأطراف.")
                geom = CanvasGeometry("CIRCLE_SKIRT", outerRadius, outerRadius, 0.0, 0.0, 0.0, 0.0, qWaist, qHip, 0.0, radius)
            }

            PatternType.SLEEVE_BASIC, PatternType.SLEEVE_PUFF -> {
                val puffAdd = if (type == PatternType.SLEEVE_PUFF) 10.0 else 0.0
                val sleeveCap = r1(armholeDepth * 0.65 + (if (type == PatternType.SLEEVE_PUFF) 3.5 else 0.0))
                val sleeveWidth = r1(m.bicepCm + ease + puffAdd)
                val cuffWidth = r1(m.wristCm + 2.0 + (if (type == PatternType.SLEEVE_PUFF) 8.0 else 0.0))

                metrics.add(CalculatedMetric("ارتفاع رأس الكم", sleeveCap, "متوافق مع حردة الإبط"))
                metrics.add(CalculatedMetric("عرض الكم (الذند)", sleeveWidth, "شامل الوسع والراحة"))
                metrics.add(CalculatedMetric("عرض الأسورة / المعصم", cuffWidth, "قبل إضافة الكشكشة/الثنية"))
                metrics.add(CalculatedMetric("طول الكم النهائي", r1(m.sleeveLengthCm + m.seamAllowanceCm + m.hemAllowanceCm), "شامل الهوامش"))

                fabricMeters = calculateFabricWithShrinkage((m.sleeveLengthCm + 15.0) / 100.0, m.fabricType)
                steps.add("ارسم خط المنتصف الطولي بطول ${m.sleeveLengthCm} سم.")
                steps.add("انزل من الأعلى بمقدار ارتفاع رأس الكم $sleeveCap سم لتحديد خط الذند.")
                steps.add("ارسم انحناءة الأمام أعمق بمقدار 1 سم من انحناءة الخلف.")
                geom = CanvasGeometry("SLEEVE", sleeveWidth, m.sleeveLengthCm, halfShoulder, 0.0, sleeveCap, sleeveCap, cuffWidth, sleeveWidth, 0.0)
            }

            PatternType.TROUSERS -> {
                val frontCrotchExt = r1(hipWithEase / 16.0)
                val backCrotchExt = r1(hipWithEase / 8.0)
                val thighWidth = r1(qHip + frontCrotchExt)
                val backThighWidth = r1(qHip + backCrotchExt)
                val ankleWidth = r1((m.wristCm + 12.0).coerceAtLeast(32.0))

                metrics.add(CalculatedMetric("ربع دوران الأرداف", qHip, "مع الوسع المحدد"))
                metrics.add(CalculatedMetric("عمق الحجر (الجلسة)", m.riseDepthCm, "من الخصر لسطح الجلوس"))
                metrics.add(CalculatedMetric("توسيع حجر الأمام", frontCrotchExt, "الامتداد الأمامي"))
                metrics.add(CalculatedMetric("توسيع حجر الخلف", backCrotchExt, "الامتداد الخلفي"))
                metrics.add(CalculatedMetric("عرض الفخذ (أمام)", thighWidth, "نصف عرض الرجل الأمامية"))
                metrics.add(CalculatedMetric("عرض الفخذ (خلف)", backThighWidth, "نصف عرض الرجل الخلفية"))
                metrics.add(CalculatedMetric("عرض فتحة الرجل", ankleWidth, "قابل للتعديل حسب الموديل"))

                val rawFabric = if (m.fabricWidthCm >= 145.0) (m.garmentLengthCm + 25.0) / 100.0
                else (m.garmentLengthCm * 2.0 + 20.0) / 100.0
                fabricMeters = calculateFabricWithShrinkage(rawFabric, m.fabricType)

                steps.add("ارسم خط الطول الكلي مع إضافة ثنية ${m.hemAllowanceCm} سم في الأسفل.")
                steps.add("حدد خط الحجر بعمق ${m.riseDepthCm} سم من خط الخصر.")
                steps.add("أضف ارتفاع 3 سم لمنتصف الخلف لراحة الجلوس.")
                steps.add("اترك هامش خياطة ${m.seamAllowanceCm} سم على الجوانب والداخل.")
                geom = CanvasGeometry("TROUSERS", backThighWidth, m.garmentLengthCm, 0.0, frontCrotchExt, backCrotchExt, m.riseDepthCm, qWaist, qHip, waistDart)
            }

            PatternType.COLLAR_SHIRT -> {
                val halfNeck = r1(m.neckCm / 2.0)
                val standHeight = 3.0
                val fallHeight = 4.5
                metrics.add(CalculatedMetric("نصف طول الياقة", halfNeck, "متطابق مع نصف دوران الرقبة"))
                metrics.add(CalculatedMetric("ارتفاع قاعدة الياقة", standHeight, "قطعة منفصلة للأزرار"))
                metrics.add(CalculatedMetric("ارتفاع قلاب الياقة", fallHeight, "الجزء العلوي الظاهر"))
                metrics.add(CalculatedMetric("تمديد فتحة الأزرار", 2.0, "مضاف لنهاية القاعدة"))

                fabricMeters = 0.35
                steps.add("قص فازلين (حشوة) بنفس مقاس الياقة الصافي بدون هوامش خياطة.")
                steps.add("أضف هامش خياطة 1 سم موحد حول الياقة.")
                geom = CanvasGeometry("COLLAR", halfNeck * 2.0, standHeight + fallHeight, halfNeck, 0.0, standHeight, fallHeight, halfNeck, halfNeck, 0.0)
            }

            else -> {
                // الكورساج الأساسي، الفستان، العباية، القندورة، القفطان، التنورة المستقيمة، الأطفال
                val hemWidth = when (type) {
                    PatternType.ABAYA_GANDOURA, PatternType.KAFTAN -> r1(qHip + 12.0)
                    PatternType.DRESS, PatternType.KIDS_DRESS -> r1(qHip + 8.0)
                    else -> qHip
                }
                metrics.add(CalculatedMetric("ربع دوران الصدر", qBust, "مع وسع ${m.easeLevel.cmAdd} سم"))
                metrics.add(CalculatedMetric("ربع دوران الخصر", qWaist, "مع وسع متناسب"))
                metrics.add(CalculatedMetric("ربع دوران الأرداف", qHip, "لأسفل الجسم"))
                metrics.add(CalculatedMetric("نصف عرض الكتفين", halfShoulder, "من الرقبة لطرف الكتف"))
                metrics.add(CalculatedMetric("عرض فتحة الرقبة", neckWidth, "قاعدة 1/6 الرقبة + 1 سم"))
                metrics.add(CalculatedMetric("عمق رقبة الخلف", backNeckDepth, "قياسي ومريح"))
                metrics.add(CalculatedMetric("عمق رقبة الأمام", frontNeckDepth, m.necklineType.titleAr))
                metrics.add(CalculatedMetric("عمق حردة الإبط", armholeDepth, "مضبوطة لمنع الشد"))
                metrics.add(CalculatedMetric("قيمة بنسة الخصر", waistDart, "توزع بين الأمام والخلف"))
                if (bustDart > 0.5) {
                    metrics.add(CalculatedMetric("فرق طول الأمام عن الخلف", bustDart, "قيمة بنسة الصدر الجانبية"))
                }
                metrics.add(CalculatedMetric("عرض الأسفل (الربع)", hemWidth, "متناسب مع الموديل"))
                metrics.add(CalculatedMetric("هامش الخياطة", m.seamAllowanceCm, "يُضاف حول جميع القطع"))

                val rawFabric = when {
                    type == PatternType.SKIRT_STRAIGHT -> (m.garmentLengthCm + 15.0) / 100.0
                    m.fabricWidthCm >= 145.0 -> (m.garmentLengthCm + m.sleeveLengthCm + 25.0) / 100.0
                    else -> (m.garmentLengthCm * 2.0 + m.sleeveLengthCm + 20.0) / 100.0
                }
                fabricMeters = calculateFabricWithShrinkage(rawFabric, m.fabricType)

                steps.add("ارسم خط المنتصف على ثنية القماش (إلا إذا كان الموديل مفتوحاً من الأمام).")
                steps.add("حدد عرض الكتف $halfShoulder سم وانزل بميل الكتف 3 سم للخلف و3.5 سم للأمام.")
                steps.add("انزل بعمق حردة الإبط $armholeDepth سم وحدد ربع الصدر $qBust سم.")
                steps.add("حدد خط الخصر بطول الظهر ${m.backLengthCm} سم وطبّق بنسة الخصر $waistDart سم.")
                steps.add("أضف هامش خياطة ${m.seamAllowanceCm} سم وهامش ثنية سفلية ${m.hemAllowanceCm} سم.")

                geom = CanvasGeometry(
                    shapeKind = if (type == PatternType.SKIRT_STRAIGHT) "SKIRT" else "BODICE",
                    widthCm = max(qBust, hemWidth),
                    heightCm = if (type == PatternType.BASIC_BODICE) m.backLengthCm else m.garmentLengthCm,
                    shoulderCm = halfShoulder,
                    neckWidthCm = neckWidth,
                    neckDepthCm = frontNeckDepth,
                    armholeDepthCm = armholeDepth,
                    waistHalfCm = qWaist,
                    hipHalfCm = hemWidth,
                    dartCm = waistDart
                )
            }
        }

        return PatternResult(
            patternType = type,
            metrics = metrics,
            warnings = warnings,
            isValid = warnings.none { it.contains("خارج النطاق") || it.contains("يجب أن يكون") },
            recommendedFabricMeters = fabricMeters,
            cuttingInstructions = steps,
            canvasPoints = geom
        )
    }

    private fun calculateFabricWithShrinkage(rawMeters: Double, fabricType: FabricType): Double {
        val factor = 1.0 + (fabricType.shrinkagePercent / 100.0)
        val napExtra = if (fabricType == FabricType.VELVET) 1.15 else 1.0
        val total = rawMeters * factor * napExtra
        return round(total * 20.0) / 20.0 // تقريب لأقرب 0.05 متر
    }
}
