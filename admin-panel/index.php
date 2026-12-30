<?php
/**
 * Kafinet Arsam — Pure PHP Web Admin Dashboard
 * No framework required. Connects directly to MySQL/MariaDB via api.php & PDO.
 */
declare(strict_types=1);

require_once __DIR__ . '/includes/bootstrap.php';
arsamStartSession();
arsamSecurityHeaders(true);

$loggedIn = isAdminLoggedIn();
$csrfToken = $_SESSION['csrf_token'] ?? '';
$displayName = $_SESSION['admin_display'] ?? 'مدیر کل کافی نت آرسام';
$username = $_SESSION['admin_username'] ?? '';
?>
<!DOCTYPE html>
<html lang="fa" dir="rtl">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<meta name="csrf-token" content="<?= esc($csrfToken) ?>">
<title>پنل مدیریت کافی نت آرسام (PHP + MySQL)</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Vazirmatn:wght@400;500;600;700;800&display=swap" rel="stylesheet">
<link rel="stylesheet" href="assets/admin.css">
</head>
<body data-logged-in="<?= $loggedIn ? '1' : '0' ?>" data-admin-user="<?= esc($username) ?>" data-admin-name="<?= esc($displayName) ?>">

<!-- AUTH GATE -->
<div id="authScreen" class="auth-screen<?= $loggedIn ? ' hidden' : '' ?>">
  <div class="auth-card">
    <div class="brand-mark">🛡️</div>
    <h1>ورود به پنل مدیریت آرسام</h1>
    <p>مدیریت کامل دسته‌بندی‌ها، خدمات، فرم‌ساز پویا، بنرها، سفارش‌ها، کاربران و اعلان‌های اپلیکیشن</p>
    <div id="authErr" class="err-box"></div>
    <form id="authForm">
      <div class="field">
        <label for="authUser">نام کاربری</label>
        <input id="authUser" class="input" type="text" autocomplete="username" placeholder="نام کاربری مدیر..." required>
      </div>
      <div class="field">
        <label for="authPass">رمز عبور</label>
        <input id="authPass" class="input" type="password" autocomplete="current-password" placeholder="رمز عبور..." required>
      </div>
      <button id="authSubmitBtn" class="btn btn-mint" type="submit" style="width:100%;height:46px;font-size:14px;">ورود به داشبورد</button>
    </form>
  </div>
</div>

<!-- MAIN DASHBOARD -->
<div id="appShell" class="app<?= $loggedIn ? '' : ' hidden' ?>">
  <aside class="sidebar">
    <div class="sb-brand">
      <div class="sb-logo">⚡</div>
      <div>
        <div class="sb-title">کافی نت آرسام</div>
        <div class="sb-sub">مدیریت PHP + MySQL</div>
      </div>
    </div>
    <button class="nav-btn active" data-tab="overview">📊 نمای کلی</button>
    <button class="nav-btn" data-tab="categories">🗂️ دسته‌بندی‌ها</button>
    <button class="nav-btn" data-tab="services">🧩 خدمات و فرم‌ساز پویا</button>
    <button class="nav-btn" data-tab="offers">✨ پیشنهاد ویژه و بنرها</button>
    <button class="nav-btn" data-tab="orders">📦 سفارش‌ها و گفتگو</button>
    <button class="nav-btn" data-tab="users">👥 کاربران اپ</button>
    <button class="nav-btn" data-tab="notifications">🔔 اعلان‌ها</button>
    <button class="nav-btn" data-tab="security">🔐 تنظیمات و امنیت</button>

    <div class="sb-footer">
      <a href="api.php?route=admin/export-catalog" target="_blank" class="btn btn-ghost btn-sm" style="width:100%;">📥 خروجی JSON کاتالوگ</a>
      <button id="btnLogout" class="btn btn-rose btn-sm" style="width:100%;">خروج امن از پنل</button>
    </div>
  </aside>

  <main class="main">
    <div class="topbar">
      <h2 id="pageTitle">نمای کلی سامانه</h2>
      <div class="row">
        <span class="live-pill"><span class="live-dot"></span> همگام‌سازی خودکار با اپ فعال</span>
        <span id="versionBadge" class="badge">نسخه ۱</span>
      </div>
    </div>

    <div id="defaultPassWarn" class="warn-banner hidden">
      ⚠️ شما با رمز پیش‌فرض <strong>admin</strong> وارد شده‌اید. لطفاً برای امنیت بیشتر، از بخش «تنظیمات و امنیت» رمز عبور جدیدی انتخاب کنید.
    </div>

    <section id="tab-overview"></section>
    <section id="tab-categories" class="hidden"></section>
    <section id="tab-services" class="hidden"></section>
    <section id="tab-offers" class="hidden"></section>
    <section id="tab-orders" class="hidden"></section>
    <section id="tab-users" class="hidden"></section>
    <section id="tab-notifications" class="hidden"></section>
    <section id="tab-security" class="hidden"></section>
  </main>
</div>

<div id="modalBg" class="modal-bg">
  <div id="modalBox" class="modal"></div>
</div>
<div id="toast" class="toast"></div>

<script src="assets/admin.js"></script>
</body>
</html>
