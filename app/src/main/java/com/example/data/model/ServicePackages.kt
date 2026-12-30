package com.example.data.model

data class ServicePackage(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val includedItems: List<String>,
    val primaryServiceId: String,
    val basePriceToman: Long,
    val discountedPriceToman: Long,
    val promoCode: String,
    val badgeFa: String,
    val colorHex: Long,
) {
    val discountPercent: Int
        get() = if (basePriceToman <= 0L) 0 else (((basePriceToman - discountedPriceToman) * 100L) / basePriceToman).toInt()
}

object ServicePackages {
    val all = listOf(
        ServicePackage(
            id = "pkg_car_sale",
            titleFa = "پکیج خرید و فروش خودرو",
            subtitleFa = "همه کارهای ضروری معامله خودرو با یک ثبت سفارش",
            includedItems = listOf(
                "استعلام خلافی و ریز جرایم خودرو",
                "نوبت‌دهی آنلاین تعویض پلاک",
                "بررسی عوارض آزادراهی و طرح ترافیک",
            ),
            primaryServiceId = "car_violation",
            basePriceToman = 145_000L,
            discountedPriceToman = 119_000L,
            promoCode = "ARSAM10",
            badgeFa = "پرفروش‌ترین",
            colorHex = 0xFF1668F3,
        ),
        ServicePackage(
            id = "pkg_uni_konkur",
            titleFa = "پکیج کامل کنکور و دانشگاه",
            subtitleFa = "مناسب داوطلبان و دانشجویان برای ثبت‌نام بی‌دردسر",
            includedItems = listOf(
                "ثبت‌نام آزمون یا انتخاب رشته دانشگاه",
                "درخواست تأییدیه تحصیلی غیرحضوری",
                "آماده‌سازی PDF استاندارد مدارک",
            ),
            primaryServiceId = "konkur_register",
            basePriceToman = 180_000L,
            discountedPriceToman = 144_000L,
            promoCode = "KONKUR20",
            badgeFa = "۲۰٪ تخفیف",
            colorHex = 0xFF7B4DFF,
        ),
        ServicePackage(
            id = "pkg_job_start",
            titleFa = "پکیج استخدام و شروع کار",
            subtitleFa = "برای ورود حرفه‌ای به بازار کار و شرکت‌ها",
            includedItems = listOf(
                "طراحی رزومه کاری حرفه‌ای (PDF)",
                "استعلام سوابق بیمه تأمین اجتماعی",
                "راهنمایی ثبت‌نام سوءپیشینه و مدارک",
            ),
            primaryServiceId = "resume_design",
            basePriceToman = 210_000L,
            discountedPriceToman = 175_000L,
            promoCode = "WELCOME15",
            badgeFa = "اقتصادی",
            colorHex = 0xFF0CB882,
        ),
        ServicePackage(
            id = "pkg_bank_admin",
            titleFa = "پکیج اداری و بانکی فوری",
            subtitleFa = "انجام سریع استعلام‌های پرتکرار بانکی و قضایی",
            includedItems = listOf(
                "راهنمایی و ثبت‌نام سامانه ثنا",
                "بررسی صحت شبا و کد پستی ۱۰ رقمی",
                "تحویل رسید PDF کامل جهت ارائه به بانک",
            ),
            primaryServiceId = "sana_registration",
            basePriceToman = 115_000L,
            discountedPriceToman = 99_000L,
            promoCode = "FAMILY10",
            badgeFa = "سریع",
            colorHex = 0xFFF59E0B,
        ),
    )
}
