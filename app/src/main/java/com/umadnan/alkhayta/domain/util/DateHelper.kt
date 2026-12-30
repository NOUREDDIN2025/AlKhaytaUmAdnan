package com.umadnan.alkhayta.domain.util

import android.icu.util.IslamicCalendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DualDate(
    val gregorian: String,
    val hijri: String
)

object DateHelper {
    private val hijriMonths = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun now(): DualDate {
        val nowDate = Date()
        val gregFmt = SimpleDateFormat("yyyy/MM/dd", Locale.US)
        val gregorianStr = gregFmt.format(nowDate)

        val hijriStr = try {
            val islamic = IslamicCalendar()
            islamic.time = nowDate
            val day = islamic.get(IslamicCalendar.DAY_OF_MONTH)
            val monthIndex = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val year = islamic.get(IslamicCalendar.YEAR)
            "$day ${hijriMonths[monthIndex]} $year هـ"
        } catch (_: Exception) {
            "التاريخ الهجري غير متاح"
        }

        return DualDate(gregorian = gregorianStr, hijri = hijriStr)
    }
}
