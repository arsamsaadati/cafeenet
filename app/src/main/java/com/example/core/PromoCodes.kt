package com.example.core

import java.util.Locale

data class PromoEvaluation(
    val code: String,
    val discountToman: Long,
    val titleFa: String,
    val isValid: Boolean,
    val messageFa: String,
)

object PromoCodes {
    private data class PromoRule(
        val percent: Int,
        val maxDiscountToman: Long,
        val titleFa: String,
    )

    private val activeRules = mapOf(
        "ARSAM10" to PromoRule(10, 30_000L, "تخفیف ۱۰ درصدی کافی نت آرسام"),
        "WELCOME15" to PromoRule(15, 45_000L, "هدیه خوش‌آمدگویی ۱۵ درصدی"),
        "KONKUR20" to PromoRule(20, 60_000L, "تخفیف ویژه فصل ثبت‌نام"),
        "FAMILY10" to PromoRule(10, 25_000L, "تخفیف معرفی دوستان"),
    )

    fun evaluate(rawCode: String, orderFeeToman: Long): PromoEvaluation {
        val code = rawCode.trim().uppercase(Locale.US)
        if (code.isBlank()) {
            return PromoEvaluation("", 0L, "", false, "کد تخفیف را وارد کنید.")
        }
        val rule = activeRules[code]
            ?: return PromoEvaluation(code, 0L, "", false, "این کد تخفیف معتبر نیست یا منقضی شده است.")
        val discount = ((orderFeeToman * rule.percent) / 100L).coerceAtMost(rule.maxDiscountToman)
        return PromoEvaluation(
            code = code,
            discountToman = discount,
            titleFa = rule.titleFa,
            isValid = true,
            messageFa = "${rule.titleFa} اعمال شد (${PersianUtils.formatToman(discount)} کاهش).",
        )
    }

    fun generateReferralCode(phone: String): String {
        val tail = phone.filter { it.isDigit() }.takeLast(4).ifBlank { "1001" }
        return "ARS$tail"
    }

    const val REFERRAL_BONUS_TOMAN = 25_000L
}
