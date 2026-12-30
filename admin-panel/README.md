# پنل مدیریت کافی نت آرسام (PHP خالص + MySQL بدون هیچ فریم‌ورکی)

این پوشه شامل نسخه کامل، امن و بدون وابستگی پنل ادمین و API backend برای اتصال مستقیم به اپلیکیشن اندروید **کافی نت آرسام** است.

## اطلاعات ورود پیش‌فرض
- **نام کاربری:** `admin`
- **رمز عبور:** `admin`

> پس از نخستین ورود، حتماً از بخش **تنظیمات و امنیت** رمز عبور را تغییر دهید.

## ساختار فایل‌ها
- `database.sql` — دیتابیس خام MySQL/MariaDB شامل **۱۰ جدول کامل** (`admins`, `settings`, `categories`, `services`, `service_form_fields`, `featured_offers`, `users`, `orders`, `order_messages`, `notifications`) به همراه داده‌های اولیه (۱۰ دسته‌بندی، ۵۲ خدمت، ۱۴۳ فیلد فرم‌ساز پویا و ۳ بنر ویژه).
- `config.php` — تنظیمات اتصال دیتابیس PDO (پشتیبان متغیرهای محیطی `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASS`).
- `includes/bootstrap.php` — نشست امن، توکن CSRF، اعتبارسنجی ورودی، خروجی سازگار با `CatalogJsonParser.kt` در اندروید.
- `api.php` — کنترلر REST API کامل برای همگام‌سازی خودکار با اپ اندروید و عملیات CRUD پنل مدیریت.
- `index.php` + `assets/admin.css` + `assets/admin.js` — داشبورد مدیریتی راست‌به‌چپ با ۲۶ آیکون، پیش‌نمایش زنده فرم موبایل، مدیریت سفارش‌ها و گفتگو، کاربران و اعلان‌ها.
- `install.php` — نصب‌کننده یک‌کلیک تحت وب (اختیاری؛ پس از نصب حتماً حذف شود).
- `.htaccess` — مسیریابی تمیز `/api/...` و مسدودسازی دسترسی مستقیم به فایل‌های حساس.

## راهنمای نصب سریع (XAMPP / cPanel / DirectAdmin)
1. پوشه `admin-panel` را داخل `htdocs` (در XAMPP) یا `public_html` (در هاست) کپی کنید.
2. مشخصات MySQL خود را در `config.php` وارد کنید (پیش‌فرض XAMPP: `root` بدون رمز).
3. یکی از دو روش زیر را برای ساخت دیتابیس انجام دهید:
   - **روش اول (phpMyAdmin):** فایل `database.sql` را مستقیم در phpMyAdmin ایمپورت کنید.
   - **روش دوم (نصب خودکار):** آدرس `http://localhost/admin-panel/install.php` را باز کرده و دکمه نصب را بزنید، سپس فایل `install.php` را حذف کنید.
4. پنل مدیریت را باز کنید:
   `http://localhost/admin-panel/`

## مسیرهای API سازگار با اپلیکیشن اندروید
- `GET /api/catalog` (پشتیبان هدر `X-Catalog-Version` و پاسخ `304 Not Modified`)
- `POST /api/orders` (ثبت سفارش جدید از اپ اندروید داخل MySQL)
- `POST /api/users/sync` (همگام‌سازی پروفایل کاربر)
- `GET /api/orders/status?trackingCode=...&phone=...` (پیگیری زنده وضعیت و پیام‌ها)

> اگر روی هاست شما `mod_rewrite` غیرفعال باشد، از `api.php?route=catalog` هم می‌توانید استفاده کنید.
