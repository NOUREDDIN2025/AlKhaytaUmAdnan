package com.umadnan.alkhayta.domain.model

enum class PatternType(val titleAr: String, val subtitleAr: String, val categoryAr: String) {
    BASIC_BODICE("كورساج أساسي", "باترونة الصدر والخصر بالبنسات الدقيقة", "أساسيات"),
    DRESS("فستان نسائي", "كورساج + تنورة بتحديد خط الخصر", "ملابس نسائية"),
    ABAYA_GANDOURA("عباية / قندورة / جلابة", "قصة واسعة تقليدية ومريحة", "تقليدي ومغاربي"),
    KAFTAN("قفطان فاخر", "قصة ملكية مع وسع مدروس وحردة مريحة", "تقليدي ومغاربي"),
    SKIRT_STRAIGHT("تنورة مستقيمة", "تنورة كلاسيكية ببنسات أمامية وخلفية", "تنانير"),
    SKIRT_FULL_CIRCLE("تنورة كلوش كامل (360°)", "حساب نصف القطر بدقة رياضياتية", "تنانير"),
    SKIRT_HALF_CIRCLE("تنورة نصف كلوش (180°)", "انسدال أنيق بنصف دائرة", "تنانير"),
    SKIRT_QUARTER_CIRCLE("تنورة ربع كلوش (90°)", "وسع هادئ وعملي للاستعمال اليومي", "تنانير"),
    TROUSERS("سروال نسائي / رجالي", "حساب الحجر الأمامي والخلفي بدقة", "سراويل"),
    SLEEVE_BASIC("كم أساسي", "حساب رأس الكم ومقارنته مع حردة الإبط", "أكمام وياقات"),
    SLEEVE_PUFF("كم منتفخ (بف)", "إضافة وسع الكشكشة لرأس وأسفل الكم", "أكمام وياقات"),
    COLLAR_SHIRT("ياقة قميص / أوفيسييه", "رسم الياقة بناءً على دوران الرقبة", "أكمام وياقات"),
    KIDS_DRESS("فستان / طقم أطفال", "قياسات مريحة وآمنة لمقاسات الأطفال", "أطفال")
}

enum class EaseLevel(val titleAr: String, val cmAdd: Double) {
    TIGHT("ضيق / ملاصق", 0.0),
    STANDARD("قياسي مريح", 4.0),
    LOOSE("فضفاض", 8.0),
    ABAYA("واسع جداً (عباية)", 14.0)
}

enum class NecklineType(val titleAr: String, val extraDepthCm: Double) {
    ROUND("دائرية كلاسيكية", 0.0),
    V_NECK("على شكل V", 6.0),
    SQUARE("مربعة", 2.0),
    BOAT("قارب (باتو)", -2.0),
    CLOSED("مغلقة (للقفطان/الجلابة)", 1.0)
}

enum class FabricType(val titleAr: String, val shrinkagePercent: Double) {
    COTTON("قطن طبيعي", 5.0),
    LINEN("كتان", 8.0),
    VISCOSE("فيسكوز / ساتان", 10.0),
    CREPE("كريب / قماش مخلوط", 3.0),
    VELVET("قطيفة / مخمل (اتجاه واحد)", 4.0)
}

data class BodyMeasurements(
    val bustCm: Double = 96.0,
    val waistCm: Double = 76.0,
    val hipCm: Double = 102.0,
    val shoulderWidthCm: Double = 40.0,
    val backLengthCm: Double = 41.0,
    val frontLengthCm: Double = 43.0,
    val garmentLengthCm: Double = 110.0,
    val sleeveLengthCm: Double = 58.0,
    val bicepCm: Double = 32.0,
    val wristCm: Double = 20.0,
    val neckCm: Double = 36.0,
    val riseDepthCm: Double = 26.0,
    val seamAllowanceCm: Double = 1.5,
    val hemAllowanceCm: Double = 3.0,
    val fabricWidthCm: Double = 150.0,
    val easeLevel: EaseLevel = EaseLevel.STANDARD,
    val necklineType: NecklineType = NecklineType.ROUND,
    val fabricType: FabricType = FabricType.CREPE
)

data class CalculatedMetric(
    val label: String,
    val valueCm: Double,
    val note: String = ""
)

data class PatternResult(
    val patternType: PatternType,
    val metrics: List<CalculatedMetric>,
    val warnings: List<String>,
    val isValid: Boolean,
    val recommendedFabricMeters: Double,
    val cuttingInstructions: List<String>,
    val canvasPoints: CanvasGeometry
)

data class CanvasGeometry(
    val shapeKind: String,
    val widthCm: Double,
    val heightCm: Double,
    val shoulderCm: Double,
    val neckWidthCm: Double,
    val neckDepthCm: Double,
    val armholeDepthCm: Double,
    val waistHalfCm: Double,
    val hipHalfCm: Double,
    val dartCm: Double,
    val radiusCm: Double = 0.0
)

data class GuideSection(
    val title: String,
    val points: List<String>
)
