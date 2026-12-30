package com.example.core

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val pIndex = persianDigits.indexOf(ch)
            val aIndex = arabicDigits.indexOf(ch)
            when {
                pIndex >= 0 -> sb.append(('0'.code + pIndex).toChar())
                aIndex >= 0 -> sb.append(('0'.code + aIndex).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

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

    fun normalizePhone(raw: String): String {
        val digits = toEnglishDigits(raw).filter { it.isDigit() }
        return when {
            digits.startsWith("98") && digits.length == 12 -> "0${digits.drop(2)}"
            digits.startsWith("0098") && digits.length == 14 -> "0${digits.drop(4)}"
            digits.length == 10 && digits.startsWith("9") -> "0$digits"
            else -> digits
        }
    }

    fun isValidIranMobile(raw: String): Boolean {
        val normalized = normalizePhone(raw)
        return Regex("^09\\d{9}$").matches(normalized)
    }

    fun isValidNationalCode(raw: String): Boolean {
        val code = toEnglishDigits(raw).filter { it.isDigit() }
        if (code.length != 10) return false
        if (code.toSet().size == 1) return false
        val check = code[9].digitToInt()
        val sum = (0..8).sumOf { idx -> code[idx].digitToInt() * (10 - idx) }
        val remainder = sum % 11
        return if (remainder < 2) check == remainder else check == 11 - remainder
    }

    fun formatToman(amount: Long): String {
        if (amount <= 0L) return "توافقی پس از بررسی"
        val formatted = DecimalFormat("#,###").format(amount).replace(',', '٬')
        return "${toPersianDigits(formatted)} تومان"
    }

    fun formatCountdown(seconds: Int): String {
        val min = seconds / 60
        val sec = seconds % 60
        return toPersianDigits(String.format(Locale.US, "%02d:%02d", min, sec))
    }

    fun formatTimestamp(timestampMs: Long): String {
        val formatter = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.US)
        return toPersianDigits(formatter.format(Date(timestampMs)))
    }

    fun generateTrackingCode(): String {
        val code = Random.nextInt(100000, 999999)
        return "ARS-$code"
    }

    fun sanitizeText(input: String, maxLen: Int = 500): String {
        return input
            .replace("\u0000", "")
            .replace(Regex("[\\r]+"), "")
            .take(maxLen)
    }

    fun parseEstimatedMinutes(turnaroundFa: String): Int {
        val en = toEnglishDigits(turnaroundFa)
        val num = Regex("\\d+").find(en)?.value?.toIntOrNull() ?: 30
        return when {
            turnaroundFa.contains("روز") -> (num * 24 * 60).coerceIn(60, 7 * 24 * 60)
            turnaroundFa.contains("ساعت") -> (num * 60).coerceIn(30, 48 * 60)
            else -> num.coerceIn(10, 240)
        }
    }

    val iranCities = listOf(
        "تهران",
        "مشهد",
        "اصفهان",
        "شیراز",
        "تبریز",
        "کرج",
        "اهواز",
        "قم",
        "کرمانشاه",
        "رشت",
        "یزد",
        "کرمان",
        "ارومیه",
        "بندرعباس",
        "ساری",
        "قزوین",
        "همدان",
        "اراک",
    )
}
