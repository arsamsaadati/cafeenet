<?php
/**
 * Kafinet Arsam — One-Click Web Installer (Optional alternative to phpMyAdmin)
 * Imports database.sql and guarantees the initial admin/admin account using PHP password_hash().
 * SECURITY: Delete this file (install.php) immediately after setup is complete!
 */
declare(strict_types=1);

$cfg = require __DIR__ . '/config.php';
$db = $cfg['db'];
$sqlFile = __DIR__ . '/database.sql';
$messages = [];
$errors = [];
$installed = false;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    try {
        if (!file_exists($sqlFile)) {
            throw new RuntimeException('فایل database.sql پیدا نشد.');
        }
        $dsnServer = sprintf('mysql:host=%s;port=%d;charset=%s', $db['host'], $db['port'], $db['charset']);
        $pdo = new PDO($dsnServer, $db['user'], $db['pass'], [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        ]);

        $sql = file_get_contents($sqlFile);
        if ($sql === false) {
            throw new RuntimeException('امکان خواندن database.sql وجود ندارد.');
        }
        // Rewrite database name if customized in config.php
        if ($db['name'] !== 'kafinet_arsam') {
            $safeName = preg_replace('/[^a-zA-Z0-9_]/', '', $db['name']);
            $sql = str_replace('`kafinet_arsam`', '`' . $safeName . '`', $sql);
        }

        // Execute statements safely
        $pdo->exec($sql);

        // Ensure default admin/admin uses this PHP runtime's native password_hash
        $safeDb = preg_replace('/[^a-zA-Z0-9_]/', '', $db['name']);
        $pdo->exec('USE `' . $safeDb . '`');
        $hash = password_hash('admin', PASSWORD_DEFAULT);
        $stmt = $pdo->prepare(
            'INSERT INTO admins (username, password_hash, display_name) VALUES (?, ?, ?) '
            . 'ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash)'
        );
        $stmt->execute(['admin', $hash, 'مدیر کل کافی نت آرسام']);

        $messages[] = 'دیتابیس با موفقیت ساخته و تمام ۱۰ دسته‌بندی، ۵۲ خدمت، ۱۴۳ فیلد فرم و ۳ بنر ویژه وارد شد.';
        $messages[] = 'حساب مدیر پیش‌فرض با نام کاربری admin و رمز عبور admin آماده ورود است.';
        $installed = true;
    } catch (Throwable $e) {
        $errors[] = 'خطا در نصب دیتابیس: ' . $e->getMessage();
    }
}
?>
<!DOCTYPE html>
<html lang="fa" dir="rtl">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>نصب دیتابیس کافی نت آرسام</title>
<link href="https://fonts.googleapis.com/css2?family=Vazirmatn:wght@400;600;800&display=swap" rel="stylesheet">
<style>
  body { margin:0; font-family:'Vazirmatn',system-ui,sans-serif; background:#071226; color:#EEF4FF; min-height:100vh; display:grid; place-items:center; padding:20px; }
  .box { max-width:520px; width:100%; background:#0F2142; border:1px solid rgba(102,154,255,.25); border-radius:24px; padding:28px; box-shadow:0 20px 60px rgba(0,0,0,.45); }
  h1 { margin:0 0 8px; font-size:20px; }
  p { font-size:13px; color:#9AB0D4; line-height:1.8; }
  .ok { background:rgba(25,195,125,.15); border:1px solid rgba(25,195,125,.4); padding:12px; border-radius:12px; margin:10px 0; font-size:13px; color:#7AF0BD; }
  .err { background:rgba(244,63,94,.15); border:1px solid rgba(244,63,94,.4); padding:12px; border-radius:12px; margin:10px 0; font-size:13px; color:#FF8DA1; }
  .btn { width:100%; padding:12px 16px; border:0; border-radius:14px; background:linear-gradient(135deg,#10B981,#19C37D); color:#fff; font-weight:800; font-size:14px; cursor:pointer; font-family:inherit; text-decoration:none; display:inline-block; text-align:center; box-sizing:border-box; margin-top:10px; }
  .warn { background:rgba(245,158,11,.14); border:1px solid rgba(245,158,11,.4); padding:10px 12px; border-radius:12px; font-size:12px; color:#FFD27D; margin-top:12px; }
  code { background:rgba(255,255,255,.08); padding:2px 6px; border-radius:6px; direction:ltr; display:inline-block; }
</style>
</head>
<body>
<div class="box">
  <h1>راه‌اندازی دیتابیس کافی نت آرسام</h1>
  <p>این ابزار فایل <code>database.sql</code> را روی MySQL تنظیم‌شده در <code>config.php</code> اجرا می‌کند و تمام جداول و اطلاعات اولیه را می‌سازد.</p>
  <p>میزبان: <code><?= htmlspecialchars($db['host'], ENT_QUOTES, 'UTF-8') ?></code> | دیتابیس: <code><?= htmlspecialchars($db['name'], ENT_QUOTES, 'UTF-8') ?></code></p>

  <?php foreach ($messages as $m): ?>
    <div class="ok"><?= htmlspecialchars($m, ENT_QUOTES, 'UTF-8') ?></div>
  <?php endforeach; ?>
  <?php foreach ($errors as $e): ?>
    <div class="err"><?= htmlspecialchars($e, ENT_QUOTES, 'UTF-8') ?></div>
  <?php endforeach; ?>

  <?php if ($installed): ?>
    <a href="index.php" class="btn">ورود به پنل مدیریت آرسام</a>
    <div class="warn">نکته امنیتی مهم: پس از اطمینان از ورود، حتماً فایل <code>install.php</code> را از سرور حذف کنید و رمز <code>admin</code> را در تب «امنیت» تغییر دهید.</div>
  <?php else: ?>
    <form method="post">
      <button type="submit" class="btn">نصب و ساخت خودکار دیتابیس</button>
    </form>
  <?php endif; ?>
</div>
</body>
</html>
