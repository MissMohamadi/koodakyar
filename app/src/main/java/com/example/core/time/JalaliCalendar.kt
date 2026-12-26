package com.example.core.time

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Jalali (Solar Hijri) calendar, Asia/Tehran timezone, Saturday-first week,
 * and Persian digits utility with zero external network dependencies.
 */
object JalaliCalendar {
    val TEHRAN_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Tehran")

    val PERSIAN_MONTHS = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند",
    )

    // Week starts on Saturday (index 0)
    val WEEKDAY_NAMES_SHORT = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    val WEEKDAY_NAMES_FULL = listOf(
        "شنبه", "یک‌شنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
    )

    data class JalaliDate(val year: Int, val month: Int, val day: Int) {
        fun formatted(usePersianDigits: Boolean = true): String {
            val raw = String.format(Locale.US, "%04d/%02d/%02d", year, month, day)
            return if (usePersianDigits) raw.toPersianDigits() else raw
        }

        fun formattedIso(): String = String.format(Locale.US, "%04d/%02d/%02d", year, month, day)

        fun formattedReadable(): String {
            val monthName = PERSIAN_MONTHS.getOrElse(month - 1) { "" }
            return "${day.toPersianDigits()} $monthName ${year.toPersianDigits()}"
        }
    }

    data class GregorianDate(val year: Int, val month: Int, val day: Int) {
        fun formattedIso(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

        fun toJalali(): JalaliDate = gregorianToJalali(year, month, day)

        /** 0 = Saturday, 1 = Sunday, ..., 6 = Friday (Asia/Tehran). */
        fun dayOfWeekSaturdayFirst(): Int {
            val cal = Calendar.getInstance(TEHRAN_TIME_ZONE).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SATURDAY -> 0
                Calendar.SUNDAY -> 1
                Calendar.MONDAY -> 2
                Calendar.TUESDAY -> 3
                Calendar.WEDNESDAY -> 4
                Calendar.THURSDAY -> 5
                Calendar.FRIDAY -> 6
                else -> 0
            }
        }

        fun plusDays(days: Int): GregorianDate {
            val cal = Calendar.getInstance(TEHRAN_TIME_ZONE).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_MONTH, days)
            }
            return GregorianDate(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun toTehranEpochMillis(hour: Int, minute: Int): Long {
            val cal = Calendar.getInstance(TEHRAN_TIME_ZONE).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }
    }

    fun todayTehran(): GregorianDate {
        val cal = Calendar.getInstance(TEHRAN_TIME_ZONE)
        return GregorianDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun nowTehranMillis(): Long = System.currentTimeMillis()

    fun currentTehranTimeFormatted(): String {
        val cal = Calendar.getInstance(TEHRAN_TIME_ZONE)
        val hh = String.format(Locale.US, "%02d", cal.get(Calendar.HOUR_OF_DAY))
        val mm = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE))
        return "$hh:$mm".toPersianDigits()
    }

    fun parseGregorianIso(iso: String): GregorianDate? {
        val parts = iso.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return GregorianDate(y, m, d)
    }

    fun parseJalali(input: String): JalaliDate? {
        val normalized = input.toEnglishDigits().trim().replace("-", "/")
        val parts = normalized.split("/")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (y !in 1350..1450 || m !in 1..12 || d < 1 || d > jalaliMonthLength(y, m)) return null
        return JalaliDate(y, m, d)
    }

    fun ageInMonths(birthGregorianIso: String, asOf: GregorianDate = todayTehran()): Double {
        val birth = parseGregorianIso(birthGregorianIso) ?: return 0.0
        val birthMs = birth.toTehranEpochMillis(0, 0)
        val nowMs = asOf.toTehranEpochMillis(0, 0)
        val diffDays = (nowMs - birthMs).toDouble() / (1000.0 * 60.0 * 60.0 * 24.0)
        return (diffDays / 30.4375).coerceAtLeast(0.0)
    }

    fun formatAgePersian(birthGregorianIso: String): String {
        val months = ageInMonths(birthGregorianIso).toInt()
        if (months < 1) {
            val birth = parseGregorianIso(birthGregorianIso) ?: return "نوزاد"
            val days = ((todayTehran().toTehranEpochMillis(0, 0) - birth.toTehranEpochMillis(0, 0)) / 86_400_000L).coerceAtLeast(0)
            return "${days.toPersianDigits()} روزه"
        }
        val years = months / 12
        val remMonths = months % 12
        return when {
            years == 0 -> "${months.toPersianDigits()} ماهه"
            remMonths == 0 -> "${years.toPersianDigits()} ساله"
            else -> "${years.toPersianDigits()} سال و ${remMonths.toPersianDigits()} ماه"
        }
    }

    fun slotKey(gregorianIso: String, timeHHmm: String): String {
        return "${gregorianIso}_${timeHHmm.replace(":", "")}"
    }

    fun generateSlots(startHHmm: String, endHHmm: String, lengthMinutes: Int): List<String> {
        val sParts = startHHmm.split(":")
        val eParts = endHHmm.split(":")
        if (sParts.size != 2 || eParts.size != 2 || lengthMinutes < 10) return emptyList()
        val startTotal = (sParts[0].toIntOrNull() ?: return emptyList()) * 60 + (sParts[1].toIntOrNull() ?: return emptyList())
        val endTotal = (eParts[0].toIntOrNull() ?: return emptyList()) * 60 + (eParts[1].toIntOrNull() ?: return emptyList())
        val result = mutableListOf<String>()
        var current = startTotal
        while (current + lengthMinutes <= endTotal) {
            val hh = current / 60
            val mm = current % 60
            result.add(String.format(Locale.US, "%02d:%02d", hh, mm))
            current += lengthMinutes
        }
        return result
    }

    fun isJalaliLeapYear(year: Int): Boolean {
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635,
            2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
        )
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (year < jm) break
            jp = jm
        }
        var n = year - jp
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return leap == 0
    }

    fun jalaliMonthLength(year: Int, month: Int): Int = when {
        month <= 6 -> 31
        month <= 11 -> 30
        isJalaliLeapYear(year) -> 30
        else -> 29
    }

    // Standard Kazimierz M. Borkowski / Roozbeh Pournader algorithm
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        var jy: Int
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gDaysInMonth[gm - 1]
        jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }
        return JalaliDate(jy, jm, jd)
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): GregorianDate {
        val jyAdj = jy + 1595
        var days = -355668 + (365 * jyAdj) + ((jyAdj / 33) * 8) + (((jyAdj % 33) + 3) / 4) + jd +
            if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val salA = intArrayOf(
            0, 31, if ((gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )
        var gm = 0
        while (gm < 13 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return GregorianDate(gy, gm, gd)
    }
}

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') sb.append(PERSIAN_DIGITS[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
}

fun String.toEnglishDigits(): String {
    val sb = StringBuilder(length)
    for (ch in this) {
        when (ch) {
            in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
            in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toPersianDigits(): String = toString().toPersianDigits()
fun Long.toPersianDigits(): String = toString().toPersianDigits()
fun Double.toPersianDigits(decimals: Int = 1): String =
    String.format(Locale.US, "%.${decimals}f", this).toPersianDigits()
