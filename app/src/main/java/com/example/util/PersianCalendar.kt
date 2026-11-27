package com.example.util

import java.security.SecureRandom
import java.util.Calendar

object PersianCalendar {
    val schoolMonths = listOf(
        "مهر",
        "آبان",
        "آذر",
        "دی",
        "بهمن",
        "اسفند",
        "فروردین",
        "اردیبهشت",
        "خرداد",
    )

    private val jalaliMonthNames = listOf(
        "فروردین",
        "اردیبهشت",
        "خرداد",
        "تیر",
        "مرداد",
        "شهریور",
        "مهر",
        "آبان",
        "آذر",
        "دی",
        "بهمن",
        "اسفند",
    )

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianNumber(value: Int): String = toPersianDigits(value.toString())

    data class JalaliDate(val year: Int, val month: Int, val day: Int) {
        fun formatted(): String {
            val mStr = month.toString().padStart(2, '0')
            val dStr = day.toString().padStart(2, '0')
            return toPersianDigits("$year/$mStr/$dStr")
        }

        fun monthName(): String = jalaliMonthNames.getOrElse(month - 1) { "آذر" }

        fun readable(): String = "${toPersianNumber(day)} ${monthName()} ${toPersianNumber(year)}"
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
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
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun todayJalali(): JalaliDate {
        val cal = Calendar.getInstance()
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun todayFormatted(): String = todayJalali().formatted()

    fun currentSchoolMonth(): String {
        val m = todayJalali().monthName()
        return if (m in schoolMonths) m else "آذر"
    }

    private val tokenChars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val random = SecureRandom()

    fun generateParentToken(): String {
        val suffix = buildString {
            repeat(8) {
                append(tokenChars[random.nextInt(tokenChars.length)])
            }
        }
        return "KLS_$suffix"
    }

    fun buildShareableParentUrl(token: String): String = "https://kelasyar.app/p/$token"

    fun buildDeepLinkParentUrl(token: String): String = "kelasyar://parent/$token"

    fun extractTokenFromInput(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val cleaned = trimmed
            .removePrefix("https://kelasyar.app/p/")
            .removePrefix("http://kelasyar.app/p/")
            .removePrefix("kelasyar://parent/")
            .trim('/')
            .trim()
        return cleaned
    }
}
