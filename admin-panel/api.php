<?php
/**
 * Kafinet Arsam — Pure PHP REST API Controller (No Framework)
 * Supports BOTH Apache rewrite routes (/api/...) and direct query (?route=...).
 * 100% compatible with Android CatalogServerClient.kt & KafinetRepository.kt!
 */
declare(strict_types=1);

require_once __DIR__ . '/includes/bootstrap.php';

$method = strtoupper($_SERVER['REQUEST_METHOD'] ?? 'GET');
$route = trim((string)($_GET['route'] ?? $_GET['action'] ?? ''), '/');

if ($method === 'OPTIONS') {
    arsamSecurityHeaders(false);
    http_response_code(204);
    exit;
}

try {
    $pdo = getDb();
} catch (Throwable $e) {
    jsonResponse(500, ['ok' => false, 'error' => 'خطا در اتصال به دیتابیس MySQL. فایل config.php و database.sql را بررسی کنید.']);
}

// ============================================================================
// PUBLIC ANDROID APP ENDPOINTS
// ============================================================================

// 1) GET /api/catalog  (honors X-Catalog-Version -> 304 Not Modified)
if ($route === 'catalog' && $method === 'GET') {
    $serverVer = (int)getSetting($pdo, 'catalog_version', '1');
    $clientVerHeader = trim((string)($_SERVER['HTTP_X_CATALOG_VERSION'] ?? ''));
    if ($clientVerHeader !== '' && ctype_digit($clientVerHeader) && (int)$clientVerHeader === $serverVer) {
        arsamSecurityHeaders(false);
        http_response_code(304);
        header('X-Catalog-Version: ' . $serverVer);
        header('Cache-Control: no-store');
        exit;
    }
    $payload = buildCatalogPayload($pdo, false);
    jsonResponse(200, $payload, ['X-Catalog-Version' => (string)$payload['version']]);
}

// 2) POST /api/orders  (receives new orders from Android KafinetRepository.createOrder)
if ($route === 'orders' && $method === 'POST') {
    $in = readJsonInput(256000);
    $tracking = cleanStr($in['trackingCode'] ?? '', 40);
    if ($tracking === '') {
        $tracking = 'ARS-' . random_int(100000, 999999);
    }
    $userPhone = preg_replace('/[^0-9+]/', '', cleanStr($in['userPhone'] ?? '', 20)) ?? '';
    $userName = cleanStr($in['userName'] ?? '', 120);
    $serviceId = cleanSlug($in['serviceId'] ?? '', 'srv');
    $serviceTitle = cleanStr($in['serviceTitle'] ?? 'سفارش خدمت', 180);
    $categoryId = cleanSlug($in['categoryId'] ?? '', '');
    $feeToman = max(0, min(500000000, (int)($in['feeToman'] ?? 0)));
    $estMinutes = max(5, min(43200, (int)($in['estimatedMinutes'] ?? 30)));
    $notes = cleanStr($in['notes'] ?? '', 1500);
    $status = cleanStr($in['status'] ?? 'pending', 20);
    if (!in_array($status, getAllowedOrderStatuses(), true)) {
        $status = 'pending';
    }

    // Look up categoryId / userName from DB if omitted by Android payload
    if ($categoryId === '') {
        $stCat = $pdo->prepare('SELECT category_id FROM services WHERE id = ? LIMIT 1');
        $stCat->execute([$serviceId]);
        $rowCat = $stCat->fetch();
        $categoryId = $rowCat ? (string)$rowCat['category_id'] : '';
    }
    if ($userName === '' && $userPhone !== '') {
        $stUser = $pdo->prepare('SELECT first_name, last_name FROM users WHERE phone = ? LIMIT 1');
        $stUser->execute([$userPhone]);
        $rowUser = $stUser->fetch();
        if ($rowUser) {
            $userName = trim($rowUser['first_name'] . ' ' . $rowUser['last_name']);
        }
    }

    // Clean submittedFields JSON (strip local Android content:// URIs)
    $cleanFields = [];
    if (isset($in['submittedFields']) && is_array($in['submittedFields'])) {
        foreach (array_slice($in['submittedFields'], 0, 40, true) as $k => $v) {
            $ck = cleanStr((string)$k, 80);
            $cv = cleanStr(is_scalar($v) ? (string)$v : '', 600);
            if ($ck !== '' && $cv !== '' && strpos($cv, 'content://') !== 0 && strpos($cv, 'file://') !== 0) {
                $cleanFields[$ck] = $cv;
            }
        }
    }
    $fieldsJson = json_encode($cleanFields, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES) ?: '{}';
    $estCompletionMs = (int)(round(microtime(true) * 1000) + ($estMinutes * 60000));

    $stmt = $pdo->prepare(
        'INSERT INTO orders (tracking_code, user_phone, user_name, service_id, service_title, category_id, '
        . 'fee_toman, status_code, notes, submitted_fields_json, estimated_minutes, estimated_completion_at_ms) '
        . 'VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) '
        . 'ON DUPLICATE KEY UPDATE notes = VALUES(notes), submitted_fields_json = VALUES(submitted_fields_json)'
    );
    $stmt->execute([
        $tracking, $userPhone, $userName, $serviceId, $serviceTitle, $categoryId,
        $feeToman, $status, $notes, $fieldsJson, $estMinutes, $estCompletionMs,
    ]);
    $orderId = (int)$pdo->lastInsertId();
    if ($orderId > 0) {
        $msgStmt = $pdo->prepare('INSERT INTO order_messages (order_id, is_from_user, message_text) VALUES (?, 0, ?)');
        $msgStmt->execute([$orderId, "سفارش شما با کد پیگیری {$tracking} با موفقیت دریافت شد."]);
        if ($notes !== '') {
            $msgUser = $pdo->prepare('INSERT INTO order_messages (order_id, is_from_user, message_text) VALUES (?, 1, ?)');
            $msgUser->execute([$orderId, $notes]);
        }
    }

    jsonResponse(201, ['ok' => true, 'id' => $orderId, 'trackingCode' => $tracking]);
}

// 3) POST /api/users/sync  (optional Android profile sync)
if ($route === 'users/sync' && $method === 'POST') {
    $in = readJsonInput(64000);
    $phone = preg_replace('/[^0-9+]/', '', cleanStr($in['phone'] ?? '', 20)) ?? '';
    if (strlen($phone) < 10) {
        jsonResponse(400, ['ok' => false, 'error' => 'شماره موبایل معتبر نیست.']);
    }
    $first = cleanStr($in['firstName'] ?? '', 60);
    $last = cleanStr($in['lastName'] ?? '', 80);
    $nc = preg_replace('/[^0-9]/', '', cleanStr($in['nationalCode'] ?? '', 10)) ?? '';
    $province = cleanStr($in['province'] ?? 'تهران', 60);
    $city = cleanStr($in['city'] ?? 'تهران', 60);
    $gender = ($in['gender'] ?? 'male') === 'female' ? 'female' : 'male';
    $email = cleanStr($in['email'] ?? '', 120);

    $stmt = $pdo->prepare(
        'INSERT INTO users (phone, first_name, last_name, national_code, province, city, gender, email) '
        . 'VALUES (?, ?, ?, ?, ?, ?, ?, ?) '
        . 'ON DUPLICATE KEY UPDATE first_name=VALUES(first_name), last_name=VALUES(last_name), '
        . 'national_code=VALUES(national_code), province=VALUES(province), city=VALUES(city), '
        . 'gender=VALUES(gender), email=VALUES(email)'
    );
    $stmt->execute([$phone, $first, $last, $nc, $province, $city, $gender, $email]);
    jsonResponse(200, ['ok' => true]);
}

// 4) GET /api/orders/status?trackingCode=...&phone=...  (live order lookup for Android)
if ($route === 'orders/status' && $method === 'GET') {
    $tracking = cleanStr($_GET['trackingCode'] ?? '', 40);
    $phone = preg_replace('/[^0-9+]/', '', cleanStr($_GET['phone'] ?? '', 20)) ?? '';
    if ($tracking === '' || $phone === '') {
        jsonResponse(400, ['ok' => false, 'error' => 'کد پیگیری و شماره موبایل الزامی است.']);
    }
    $stmt = $pdo->prepare('SELECT id, tracking_code, service_title, status_code, estimated_minutes, estimated_completion_at_ms, admin_note, updated_at FROM orders WHERE tracking_code = ? AND user_phone = ? LIMIT 1');
    $stmt->execute([$tracking, $phone]);
    $ord = $stmt->fetch();
    if (!$ord) {
        jsonResponse(404, ['ok' => false, 'error' => 'سفارش یافت نشد.']);
    }
    $mStmt = $pdo->prepare('SELECT is_from_user, message_text, created_at FROM order_messages WHERE order_id = ? ORDER BY id ASC');
    $mStmt->execute([(int)$ord['id']]);
    jsonResponse(200, ['ok' => true, 'order' => $ord, 'messages' => $mStmt->fetchAll()]);
}

// ============================================================================
// ADMIN AUTHENTICATION ENDPOINTS
// ============================================================================

if ($route === 'admin/login' && $method === 'POST') {
    if (!checkLoginThrottle()) {
        jsonResponse(429, ['ok' => false, 'error' => 'تعداد تلاش ناموفق زیاد است. لطفاً یک دقیقه صبر کنید.']);
    }
    $in = readJsonInput(16000);
    $username = cleanStr($in['username'] ?? '', 60);
    $password = is_string($in['password'] ?? null) ? $in['password'] : '';

    $stmt = $pdo->prepare('SELECT id, username, password_hash, display_name FROM admins WHERE username = ? LIMIT 1');
    $stmt->execute([$username]);
    $admin = $stmt->fetch();

    if (!$admin || !password_verify($password, (string)$admin['password_hash'])) {
        recordFailedLogin();
        jsonResponse(401, ['ok' => false, 'error' => 'نام کاربری یا رمز عبور نادرست است.']);
    }

    clearLoginThrottle();
    arsamStartSession();
    session_regenerate_id(true);
    $_SESSION['admin_id'] = (int)$admin['id'];
    $_SESSION['admin_username'] = (string)$admin['username'];
    $_SESSION['admin_display'] = (string)$admin['display_name'];
    $_SESSION['csrf_token'] = bin2hex(random_bytes(32));

    $upd = $pdo->prepare('UPDATE admins SET last_login_at = NOW() WHERE id = ?');
    $upd->execute([(int)$admin['id']]);

    jsonResponse(200, [
        'ok'           => true,
        'username'     => $admin['username'],
        'displayName'  => $admin['display_name'],
        'csrfToken'    => $_SESSION['csrf_token'],
        'defaultWarn'  => ($username === 'admin' && $password === 'admin'),
    ]);
}

if ($route === 'admin/logout' && $method === 'POST') {
    arsamStartSession();
    $_SESSION = [];
    if (ini_get('session.use_cookies')) {
        $params = session_get_cookie_params();
        setcookie(session_name(), '', time() - 42000, $params['path'], $params['domain'] ?? '', $params['secure'], $params['httponly']);
    }
    session_destroy();
    jsonResponse(200, ['ok' => true]);
}

if ($route === 'admin/me' && $method === 'GET') {
    if (!isAdminLoggedIn()) {
        jsonResponse(401, ['ok' => false]);
    }
    jsonResponse(200, [
        'ok'          => true,
        'username'    => $_SESSION['admin_username'] ?? 'admin',
        'displayName' => $_SESSION['admin_display'] ?? 'مدیر کل',
        'csrfToken'   => $_SESSION['csrf_token'] ?? '',
    ]);
}

if ($route === 'admin/change-password' && $method === 'POST') {
    requireAdminApiAuth(true);
    $in = readJsonInput(16000);
    $current = is_string($in['currentPassword'] ?? null) ? $in['currentPassword'] : '';
    $newPass = is_string($in['newPassword'] ?? null) ? $in['newPassword'] : '';
    $newUser = cleanStr($in['newUsername'] ?? '', 60);

    if (strlen($newPass) < 6) {
        jsonResponse(400, ['ok' => false, 'error' => 'رمز عبور جدید باید حداقل ۶ کاراکتر باشد.']);
    }
    $stmt = $pdo->prepare('SELECT id, username, password_hash FROM admins WHERE id = ? LIMIT 1');
    $stmt->execute([(int)$_SESSION['admin_id']]);
    $admin = $stmt->fetch();
    if (!$admin || !password_verify($current, (string)$admin['password_hash'])) {
        jsonResponse(401, ['ok' => false, 'error' => 'رمز عبور فعلی نادرست است.']);
    }
    $targetUser = $newUser !== '' ? $newUser : (string)$admin['username'];
    $newHash = password_hash($newPass, PASSWORD_DEFAULT);
    $upd = $pdo->prepare('UPDATE admins SET username = ?, password_hash = ? WHERE id = ?');
    $upd->execute([$targetUser, $newHash, (int)$admin['id']]);
    $_SESSION['admin_username'] = $targetUser;
    jsonResponse(200, ['ok' => true, 'username' => $targetUser]);
}

// ============================================================================
// PROTECTED ADMIN DASHBOARD & CRUD ENDPOINTS
// ============================================================================

if ($route === 'admin/dashboard' && $method === 'GET') {
    requireAdminApiAuth(false);
    $catalog = buildCatalogPayload($pdo, true);
    $stats = [
        'categoriesCount' => count($catalog['categories']),
        'servicesCount'   => count($catalog['services']),
        'remoteCount'     => count(array_filter($catalog['services'], static fn($s) => !empty($s['isRemote']))),
        'fieldsCount'     => array_sum(array_map(static fn($s) => count($s['formFields'] ?? []), $catalog['services'])),
        'offersCount'     => count($catalog['featuredOffers']),
        'usersCount'      => (int)$pdo->query('SELECT COUNT(*) FROM users')->fetchColumn(),
        'ordersCount'     => (int)$pdo->query('SELECT COUNT(*) FROM orders')->fetchColumn(),
        'activeOrders'    => (int)$pdo->query("SELECT COUNT(*) FROM orders WHERE status_code IN ('pending','reviewing','in_progress')")->fetchColumn(),
        'catalogVersion'  => $catalog['version'],
        'supportPhone'    => getSetting($pdo, 'support_phone', '02188001234'),
        'storeNoticeFa'   => $catalog['storeNoticeFa'],
    ];
    $recentOrders = $pdo->query('SELECT id, tracking_code, service_title, user_name, user_phone, fee_toman, status_code, created_at FROM orders ORDER BY id DESC LIMIT 8')->fetchAll();
    jsonResponse(200, ['ok' => true, 'stats' => $stats, 'recentOrders' => $recentOrders, 'catalog' => $catalog]);
}

// --- CATEGORIES CRUD ---
if ($route === 'admin/categories' && in_array($method, ['POST', 'PUT'], true)) {
    requireAdminApiAuth(true);
    $in = readJsonInput(64000);
    $id = cleanSlug($in['id'] ?? '', 'cat');
    $title = cleanStr($in['titleFa'] ?? '', 100);
    if ($title === '') {
        jsonResponse(400, ['ok' => false, 'error' => 'نام دسته‌بندی الزامی است.']);
    }
    $short = cleanStr($in['shortTitleFa'] ?? $title, 50);
    $icon = cleanIconKey($in['iconKey'] ?? 'doc');
    $color = cleanHex($in['colorHex'] ?? '#1668F3');
    $sub = cleanStr($in['subtitleFa'] ?? '', 220);
    $sort = max(0, min(999, (int)($in['sortOrder'] ?? 0)));
    $active = isset($in['isActive']) ? ($in['isActive'] ? 1 : 0) : 1;

    $stmt = $pdo->prepare(
        'INSERT INTO categories (id, title_fa, short_title_fa, icon_key, color_hex, subtitle_fa, sort_order, is_active) '
        . 'VALUES (?, ?, ?, ?, ?, ?, ?, ?) '
        . 'ON DUPLICATE KEY UPDATE title_fa=VALUES(title_fa), short_title_fa=VALUES(short_title_fa), '
        . 'icon_key=VALUES(icon_key), color_hex=VALUES(color_hex), subtitle_fa=VALUES(subtitle_fa), '
        . 'sort_order=VALUES(sort_order), is_active=VALUES(is_active)'
    );
    $stmt->execute([$id, $title, $short, $icon, $color, $sub, $sort, $active]);
    $ver = bumpCatalogVersion($pdo);
    jsonResponse(200, ['ok' => true, 'id' => $id, 'version' => $ver]);
}

if ($route === 'admin/categories' && $method === 'DELETE') {
    requireAdminApiAuth(true);
    $in = readJsonInput(16000);
    $id = cleanSlug($in['id'] ?? ($_GET['id'] ?? ''), '');
    if ($id === '') {
        jsonResponse(400, ['ok' => false, 'error' => 'شناسه دسته‌بندی نامعتبر است.']);
    }
    $stmt = $pdo->prepare('DELETE FROM categories WHERE id = ?');
    $stmt->execute([$id]);
    $ver = bumpCatalogVersion($pdo);
    jsonResponse(200, ['ok' => true, 'version' => $ver]);
}

// --- SERVICES + DYNAMIC CUSTOM FORM FIELDS CRUD ---
if ($route === 'admin/services' && in_array($method, ['POST', 'PUT'], true)) {
    requireAdminApiAuth(true);
    $in = readJsonInput(512000);
    $id = cleanSlug($in['id'] ?? '', 'srv');
    $catId = cleanSlug($in['categoryId'] ?? '', '');
    $title = cleanStr($in['titleFa'] ?? '', 160);
    if ($title === '' || $catId === '') {
        jsonResponse(400, ['ok' => false, 'error' => 'عنوان خدمت و دسته‌بندی الزامی است.']);
    }
    $short = cleanStr($in['shortTitleFa'] ?? $title, 80);
    $desc = cleanStr($in['descriptionFa'] ?? '', 2000);
    $tip = cleanStr($in['simpleTipFa'] ?? '', 400);
    $fee = max(0, min(500000000, (int)($in['feeToman'] ?? 0)));
    $turn = cleanStr($in['turnaroundFa'] ?? '۳۰ دقیقه', 80);
    $estMin = max(0, min(43200, (int)($in['estimatedMinutes'] ?? 30)));
    $isRemote = !empty($in['isRemote']) ? 1 : 0;
    $isPopular = !empty($in['isPopular']) ? 1 : 0;
    $badge = cleanStr($in['badgeTextFa'] ?? '', 40);
    $accent = cleanHex($in['accentHex'] ?? '#1668F3');
    $icon = cleanIconKey($in['iconKey'] ?? '', '');
    $sort = max(0, min(9999, (int)($in['sortOrder'] ?? 0)));
    $active = isset($in['isActive']) ? ($in['isActive'] ? 1 : 0) : 1;

    $docs = [];
    if (isset($in['requiredDocs']) && is_array($in['requiredDocs'])) {
        foreach (array_slice($in['requiredDocs'], 0, 30) as $d) {
            $cd = cleanStr((string)$d, 240);
            if ($cd !== '') $docs[] = $cd;
        }
    }
    $steps = [];
    if (isset($in['stepsFa']) && is_array($in['stepsFa'])) {
        foreach (array_slice($in['stepsFa'], 0, 20) as $st) {
            $cs = cleanStr((string)$st, 240);
            if ($cs !== '') $steps[] = $cs;
        }
    }

    $allowedTypes = getAllowedFieldTypes();
    $pdo->beginTransaction();
    try {
        $stmt = $pdo->prepare(
            'INSERT INTO services (id, category_id, title_fa, short_title_fa, description_fa, simple_tip_fa, '
            . 'fee_toman, turnaround_fa, estimated_minutes, is_remote, is_popular, badge_text_fa, accent_hex, '
            . 'icon_key, required_docs_json, steps_fa_json, sort_order, is_active) '
            . 'VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) '
            . 'ON DUPLICATE KEY UPDATE category_id=VALUES(category_id), title_fa=VALUES(title_fa), '
            . 'short_title_fa=VALUES(short_title_fa), description_fa=VALUES(description_fa), simple_tip_fa=VALUES(simple_tip_fa), '
            . 'fee_toman=VALUES(fee_toman), turnaround_fa=VALUES(turnaround_fa), estimated_minutes=VALUES(estimated_minutes), '
            . 'is_remote=VALUES(is_remote), is_popular=VALUES(is_popular), badge_text_fa=VALUES(badge_text_fa), '
            . 'accent_hex=VALUES(accent_hex), icon_key=VALUES(icon_key), required_docs_json=VALUES(required_docs_json), '
            . 'steps_fa_json=VALUES(steps_fa_json), sort_order=VALUES(sort_order), is_active=VALUES(is_active)'
        );
        $stmt->execute([
            $id, $catId, $title, $short, $desc, $tip, $fee, $turn, $estMin, $isRemote, $isPopular,
            $badge !== '' ? $badge : null, $accent, $icon,
            json_encode($docs, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES) ?: '[]',
            json_encode($steps, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES) ?: '[]',
            $sort, $active,
        ]);

        // Replace dynamic form fields atomically
        $delFields = $pdo->prepare('DELETE FROM service_form_fields WHERE service_id = ?');
        $delFields->execute([$id]);

        if (isset($in['formFields']) && is_array($in['formFields'])) {
            $insField = $pdo->prepare(
                'INSERT INTO service_form_fields (service_id, field_key, label_fa, hint_fa, field_type, is_required, options_json, sort_order) '
                . 'VALUES (?, ?, ?, ?, ?, ?, ?, ?)'
            );
            foreach (array_slice($in['formFields'], 0, 40) as $idx => $f) {
                if (!is_array($f)) continue;
                $fKey = cleanSlug($f['key'] ?? '', 'field_' . ($idx + 1));
                $fLabel = cleanStr($f['labelFa'] ?? '', 160);
                if ($fLabel === '') continue;
                $fHint = cleanStr($f['hintFa'] ?? '', 240);
                $fType = strtoupper(cleanStr($f['type'] ?? 'TEXT', 20));
                if (!in_array($fType, $allowedTypes, true)) $fType = 'TEXT';
                $fReq = !empty($f['required']) ? 1 : 0;
                $fOpts = [];
                if (isset($f['options']) && is_array($f['options'])) {
                    foreach (array_slice($f['options'], 0, 30) as $o) {
                        $co = cleanStr((string)$o, 80);
                        if ($co !== '') $fOpts[] = $co;
                    }
                }
                $insField->execute([
                    $id, $fKey, $fLabel, $fHint, $fType, $fReq,
                    json_encode($fOpts, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES) ?: '[]',
                    $idx + 1,
                ]);
            }
        }

        $ver = bumpCatalogVersion($pdo);
        $pdo->commit();
        jsonResponse(200, ['ok' => true, 'id' => $id, 'version' => $ver]);
    } catch (Throwable $e) {
        $pdo->rollBack();
        jsonResponse(400, ['ok' => false, 'error' => 'خطا در ذخیره خدمت یا فیلدهای فرم.']);
    }
}

if ($route === 'admin/services' && $method === 'DELETE') {
    requireAdminApiAuth(true);
    $in = readJsonInput(16000);
    $id = cleanSlug($in['id'] ?? ($_GET['id'] ?? ''), '');
    if ($id === '') {
        jsonResponse(400, ['ok' => false, 'error' => 'شناسه خدمت نامعتبر است.']);
    }
    $stmt = $pdo->prepare('DELETE FROM services WHERE id = ?');
    $stmt->execute([$id]);
    $ver = bumpCatalogVersion($pdo);
    jsonResponse(200, ['ok' => true, 'version' => $ver]);
}

// --- FEATURED OFFERS CRUD ---
if ($route === 'admin/offers' && in_array($method, ['POST', 'PUT'], true)) {
    requireAdminApiAuth(true);
    $in = readJsonInput(64000);
    $id = cleanSlug($in['id'] ?? '', 'offer');
    $serviceId = cleanSlug($in['serviceId'] ?? '', '');
    $badge = cleanStr($in['badgeFa'] ?? 'پیشنهاد ویژه', 50);
    $title = cleanStr($in['titleFa'] ?? '', 140);
    if ($title === '') {
        jsonResponse(400, ['ok' => false, 'error' => 'عنوان بنر الزامی است.']);
    }
    $sub = cleanStr($in['subtitleFa'] ?? '', 240);
    $btn = cleanStr($in['buttonFa'] ?? 'شروع سفارش', 50);
    $c1 = cleanHex($in['colorHex'] ?? '#1668F3');
    $c2 = cleanHex($in['accentHex'] ?? '#1FE0A1');
    $img = cleanIconKey($in['imageKey'] ?? 'car');
    $sort = max(0, min(999, (int)($in['sortOrder'] ?? 0)));
    $active = isset($in['isActive']) ? ($in['isActive'] ? 1 : 0) : 1;

    $stmt = $pdo->prepare(
        'INSERT INTO featured_offers (id, service_id, badge_fa, title_fa, subtitle_fa, button_fa, color_hex, accent_hex, image_key, sort_order, is_active) '
        . 'VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) '
        . 'ON DUPLICATE KEY UPDATE service_id=VALUES(service_id), badge_fa=VALUES(badge_fa), title_fa=VALUES(title_fa), '
        . 'subtitle_fa=VALUES(subtitle_fa), button_fa=VALUES(button_fa), color_hex=VALUES(color_hex), '
        . 'accent_hex=VALUES(accent_hex), image_key=VALUES(image_key), sort_order=VALUES(sort_order), is_active=VALUES(is_active)'
    );
    $stmt->execute([$id, $serviceId, $badge, $title, $sub, $btn, $c1, $c2, $img, $sort, $active]);
    $ver = bumpCatalogVersion($pdo);
    jsonResponse(200, ['ok' => true, 'id' => $id, 'version' => $ver]);
}

if ($route === 'admin/offers' && $method === 'DELETE') {
    requireAdminApiAuth(true);
    $in = readJsonInput(16000);
    $id = cleanSlug($in['id'] ?? ($_GET['id'] ?? ''), '');
    $stmt = $pdo->prepare('DELETE FROM featured_offers WHERE id = ?');
    $stmt->execute([$id]);
    $ver = bumpCatalogVersion($pdo);
    jsonResponse(200, ['ok' => true, 'version' => $ver]);
}

// --- ORDERS & CHAT ---
if ($route === 'admin/orders' && $method === 'GET') {
    requireAdminApiAuth(false);
    $status = cleanStr($_GET['status'] ?? 'all', 20);
    $q = cleanStr($_GET['q'] ?? '', 80);

    $sql = 'SELECT * FROM orders WHERE 1=1';
    $params = [];
    if ($status !== 'all' && in_array($status, getAllowedOrderStatuses(), true)) {
        $sql .= ' AND status_code = ?';
        $params[] = $status;
    }
    if ($q !== '') {
        $like = '%' . $q . '%';
        $sql .= ' AND (tracking_code LIKE ? OR user_phone LIKE ? OR user_name LIKE ? OR service_title LIKE ?)';
        array_push($params, $like, $like, $like, $like);
    }
    $sql .= ' ORDER BY id DESC LIMIT 300';
    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    jsonResponse(200, ['ok' => true, 'orders' => $stmt->fetchAll()]);
}

if ($route === 'admin/order-detail' && $method === 'GET') {
    requireAdminApiAuth(false);
    $id = (int)($_GET['id'] ?? 0);
    $stmt = $pdo->prepare('SELECT * FROM orders WHERE id = ? LIMIT 1');
    $stmt->execute([$id]);
    $ord = $stmt->fetch();
    if (!$ord) {
        jsonResponse(404, ['ok' => false, 'error' => 'سفارش یافت نشد.']);
    }
    $mStmt = $pdo->prepare('SELECT * FROM order_messages WHERE order_id = ? ORDER BY id ASC');
    $mStmt->execute([$id]);
    jsonResponse(200, ['ok' => true, 'order' => $ord, 'messages' => $mStmt->fetchAll()]);
}

if ($route === 'admin/orders' && in_array($method, ['PATCH', 'PUT', 'POST'], true)) {
    requireAdminApiAuth(true);
    $in = readJsonInput(64000);
    $id = (int)($in['id'] ?? 0);
    if ($id <= 0) {
        jsonResponse(400, ['ok' => false, 'error' => 'شناسه سفارش نامعتبر است.']);
    }
    $status = cleanStr($in['status'] ?? 'pending', 20);
    if (!in_array($status, getAllowedOrderStatuses(), true)) {
        jsonResponse(400, ['ok' => false, 'error' => 'وضعیت سفارش نامعتبر است.']);
    }
    $estMin = max(1, min(43200, (int)($in['estimatedMinutes'] ?? 30)));
    $adminNote = cleanStr($in['adminNote'] ?? '', 1000);
    $replyText = cleanStr($in['replyMessage'] ?? '', 1000);

    $upd = $pdo->prepare('UPDATE orders SET status_code = ?, estimated_minutes = ?, admin_note = ? WHERE id = ?');
    $upd->execute([$status, $estMin, $adminNote, $id]);

    if ($replyText !== '') {
        $insMsg = $pdo->prepare('INSERT INTO order_messages (order_id, is_from_user, message_text) VALUES (?, 0, ?)');
        $insMsg->execute([$id, $replyText]);
    }
    jsonResponse(200, ['ok' => true]);
}

// --- USERS ---
if ($route === 'admin/users' && $method === 'GET') {
    requireAdminApiAuth(false);
    $q = cleanStr($_GET['q'] ?? '', 80);
    if ($q !== '') {
        $like = '%' . $q . '%';
        $stmt = $pdo->prepare('SELECT id, phone, first_name, last_name, national_code, province, city, gender, email, created_at FROM users WHERE phone LIKE ? OR first_name LIKE ? OR last_name LIKE ? OR national_code LIKE ? ORDER BY id DESC LIMIT 300');
        $stmt->execute([$like, $like, $like, $like]);
    } else {
        $stmt = $pdo->query('SELECT id, phone, first_name, last_name, national_code, province, city, gender, email, created_at FROM users ORDER BY id DESC LIMIT 300');
    }
    jsonResponse(200, ['ok' => true, 'users' => $stmt->fetchAll()]);
}

// --- NOTIFICATIONS ---
if ($route === 'admin/notifications' && $method === 'GET') {
    requireAdminApiAuth(false);
    $rows = $pdo->query('SELECT * FROM notifications ORDER BY id DESC LIMIT 100')->fetchAll();
    jsonResponse(200, ['ok' => true, 'notifications' => $rows]);
}

if ($route === 'admin/notifications' && $method === 'POST') {
    requireAdminApiAuth(true);
    $in = readJsonInput(32000);
    $phone = cleanStr($in['userPhone'] ?? '*', 20) ?: '*';
    $title = cleanStr($in['title'] ?? '', 180);
    $body = cleanStr($in['body'] ?? '', 800);
    if ($title === '' || $body === '') {
        jsonResponse(400, ['ok' => false, 'error' => 'عنوان و متن اعلان الزامی است.']);
    }
    $stmt = $pdo->prepare('INSERT INTO notifications (user_phone, title, body, notif_type) VALUES (?, ?, ?, ?)');
    $stmt->execute([$phone, $title, $body, cleanStr($in['type'] ?? 'system', 32)]);
    jsonResponse(201, ['ok' => true]);
}

if ($route === 'admin/notifications' && $method === 'DELETE') {
    requireAdminApiAuth(true);
    $in = readJsonInput(16000);
    $id = (int)($in['id'] ?? 0);
    $stmt = $pdo->prepare('DELETE FROM notifications WHERE id = ?');
    $stmt->execute([$id]);
    jsonResponse(200, ['ok' => true]);
}

// --- SETTINGS & CATALOG EXPORT/IMPORT ---
if ($route === 'admin/settings' && $method === 'POST') {
    requireAdminApiAuth(true);
    $in = readJsonInput(32000);
    if (isset($in['storeNoticeFa'])) {
        setSetting($pdo, 'store_notice_fa', cleanStr($in['storeNoticeFa'], 300));
    }
    if (isset($in['supportPhone'])) {
        setSetting($pdo, 'support_phone', cleanStr($in['supportPhone'], 30));
    }
    $ver = bumpCatalogVersion($pdo);
    jsonResponse(200, ['ok' => true, 'version' => $ver]);
}

if ($route === 'admin/export-catalog' && $method === 'GET') {
    requireAdminApiAuth(false);
    $payload = buildCatalogPayload($pdo, false);
    jsonResponse(200, $payload);
}

jsonResponse(404, ['ok' => false, 'error' => 'مسیر API یافت نشد.']);
