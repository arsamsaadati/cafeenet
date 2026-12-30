package com.example.core

import java.math.BigInteger
import java.util.Locale

data class ValidationOutcome(
    val isValid: Boolean,
    val messageFa: String,
    val normalizedValue: String = "",
)

object IranValidators {
    private val bankCodes = mapOf(
        "010" to "بانک مرکزی",
        "011" to "صنعت و معدن",
        "012" to "بانک ملت",
        "013" to "بانک رفاه",
        "014" to "بانک مسکن",
        "015" to "بانک سپه",
        "016" to "بانک کشاورزی",
        "017" to "بانک ملی",
        "018" to "بانک تجارت",
        "019" to "بانک صادرات",
        "020" to "توسعه صادرات",
        "021" to "پست بانک",
        "054" to "بانک پارسیان",
        "055" to "اقتصاد نوین",
        "056" to "بانک سامان",
        "057" to "بانک پاسارگاد",
        "058" to "بانک سرمایه",
        "059" to "بانک سینا",
        "060" to "قرض‌الحسنه مهر ایران",
        "061" to "بانک شهر",
        "062" to "بانک آینده",
        "066" to "بانک دی",
        "069" to "ایران زمین",
        "070" to "بانک رسالت",
        "075" to "مؤسسه ملل",
        "078" to "خاورمیانه",
    )

    fun validateSheba(raw: String): ValidationOutcome {
        val clean = PersianUtils.toEnglishDigits(raw)
            .uppercase(Locale.US)
            .replace(" ", "")
            .replace("-", "")
        val withPrefix = if (clean.length == 24 && clean.all { it.isDigit() }) "IR$clean" else clean
        if (!Regex("^IR\\d{24}$").matches(withPrefix)) {
            return ValidationOutcome(
                isValid = false,
                messageFa = "شماره شبا باید شامل IR و ۲۴ رقم باشد.",
                normalizedValue = withPrefix,
            )
        }
        val rearranged = withPrefix.substring(4) + "1827" + withPrefix.substring(2, 4)
        val mod = BigInteger(rearranged).mod(BigInteger.valueOf(97L)).toInt()
        if (mod != 1) {
            return ValidationOutcome(
                isValid = false,
                messageFa = "رقم کنترلی شماره شبا اشتباه است؛ لطفاً دوباره بررسی کنید.",
                normalizedValue = withPrefix,
            )
        }
        val bank = bankCodes[withPrefix.substring(4, 7)] ?: "بانک عضو شتاب"
        return ValidationOutcome(
            isValid = true,
            messageFa = "شماره شبا معتبر است ($bank).",
            normalizedValue = withPrefix,
        )
    }

    fun validatePostalCode(raw: String): ValidationOutcome {
        val digits = PersianUtils.toEnglishDigits(raw).filter { it.isDigit() }
        if (digits.length != 10) {
            return ValidationOutcome(false, "کد پستی باید دقیقاً ۱۰ رقم باشد.", digits)
        }
        if (digits.contains("0") || digits.contains("2")) {
            return ValidationOutcome(false, "در کد پستی ایران ارقام ۰ و ۲ در جایگاه‌های استاندارد بررسی شود (ممکن است نامعتبر باشد).", digits)
        }
        if (digits.toSet().size == 1) {
            return ValidationOutcome(false, "کد پستی نمی‌تواند از یک رقم تکراری تشکیل شده باشد.", digits)
        }
        return ValidationOutcome(true, "کد پستی ۱۰ رقمی معتبر است.", digits)
    }

    fun formatShebaDisplay(raw: String): String {
        val s = raw.replace(" ", "")
        return if (s.length == 26) {
            listOf(
                s.substring(0, 4),
                s.substring(4, 8),
                s.substring(8, 12),
                s.substring(12, 16),
                s.substring(16, 20),
                s.substring(20, 24),
                s.substring(24, 26),
            ).joinToString(" ")
        } else raw
    }
}
