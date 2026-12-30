<?php
/**
 * Kafinet Arsam — Core Bootstrap, Security, Helpers & Android Catalog Builder
 * Zero external frameworks — pure PHP 7.4+/8.x with PDO prepared statements.
 */
declare(strict_types=1);

if (!defined('ARSAM_APP')) {
    define('ARSAM_APP', true);
}

$__arsamConfig = require dirname(__DIR__) . '/config.php';

function arsamConfig(): array {
    global $__arsamConfig;
    return $__arsamConfig;
}

function arsamStartSession(): void {
    if (session_status() === PHP_SESSION_ACTIVE) {
        return;
    }
    $cfg = arsamConfig();
    $isHttps = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off')
        || (isset($_SERVER['SERVER_PORT']) && (int)$_SERVER['SERVER_PORT'] === 443);

    session_name($cfg['session_name'] ?? 'arsam_admin_sess');
    session_set_cookie_params([
        'lifetime' => 0,
        'path'     => '/',
        'secure'   => $isHttps,
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
    session_start();
    if (empty($_SESSION['csrf_token'])) {
        $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
    }
}

function arsamSecurityHeaders(bool $isHtml = false): void {
    header('X-Content-Type-Options: nosniff');
    header('X-Frame-Options: DENY');
    header('Referrer-Policy: no-referrer');
    if ($isHtml) {
        header(
            "Content-Security-Policy: default-src 'self'; "
            . "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; "
            . "font-src 'self' https://fonts.gstatic.com; "
            . "script-src 'self'; "
            . "connect-src 'self'; "
            . "img-src 'self' data:; "
            . "base-uri 'none'; frame-ancestors 'none';"
        );
    }
}

function getDb(): PDO {
    static $pdo = null;
    if ($pdo instanceof PDO) {
        return $pdo;
    }
    $db = arsamConfig()['db'];
    $dsn = sprintf(
        'mysql:host=%s;port=%d;dbname=%s;charset=%s',
        $db['host'],
        $db['port'],
        $db['name'],
        $db['charset']
    );
    $pdo = new PDO($dsn, $db['user'], $db['pass'], [
        PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES   => false,
    ]);
    return $pdo;
}

function jsonResponse(int $status, array $payload, array $extraHeaders = []): void {
    arsamSecurityHeaders(false);
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    header('Cache-Control: no-store');
    foreach ($extraHeaders as $k => $v) {
        header($k . ': ' . $v);
    }
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function readJsonInput(int $maxBytes = 1500000): array {
    $raw = file_get_contents('php://input');
    if ($raw === false || strlen($raw) > $maxBytes) {
        jsonResponse(413, ['ok' => false, 'error' => 'حجم درخواست بیش از حد مجاز است.']);
    }
    $raw = trim($raw);
    if ($raw === '') {
        return [];
    }
    $data = json_decode($raw, true);
    if (!is_array($data)) {
        jsonResponse(400, ['ok' => false, 'error' => 'ساختار JSON نامعتبر است.']);
    }
    return $data;
}

function esc(?string $val): string {
    return htmlspecialchars((string)($val ?? ''), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function cleanStr($val, int $maxLen = 400): string {
    if (!is_scalar($val)) {
        return '';
    }
    $s = preg_replace('/[\x00-\x08\x0B\x0C\x0E-\x1F\x7F]/u', '', (string)$val) ?? '';
    $s = trim($s);
    if (function_exists('mb_substr')) {
        return mb_substr($s, 0, $maxLen, 'UTF-8');
    }
    return substr($s, 0, $maxLen);
}

function cleanSlug($val, string $prefix = 'item'): string {
    $s = is_scalar($val) ? preg_replace('/[^a-zA-Z0-9_-]/', '', trim((string)$val)) ?? '' : '';
    $s = substr($s, 0, 64);
    return $s !== '' ? $s : $prefix . '_' . bin2hex(random_bytes(3));
}

function cleanHex($val, string $fallback = '#1668F3'): string {
    $s = is_scalar($val) ? trim((string)$val) : '';
    return preg_match('/^#[0-9a-fA-F]{6}$/', $s) ? strtoupper($s) : $fallback;
}

function cleanIconKey($val, string $fallback = 'doc'): string {
    $s = is_scalar($val) ? preg_replace('/[^a-zA-Z0-9_-]/', '', trim((string)$val)) ?? '' : '';
    return $s !== '' ? substr($s, 0, 32) : $fallback;
}

function getAllowedFieldTypes(): array {
    return ['TEXT', 'NUMBER', 'NATIONAL_CODE', 'PLATE', 'DATE', 'PHONE', 'MULTILINE', 'SELECT', 'IMAGE', 'CHECKBOX'];
}

function getAllowedOrderStatuses(): array {
    return ['pending', 'reviewing', 'in_progress', 'completed', 'cancelled'];
}

function getSetting(PDO $pdo, string $key, string $default = ''): string {
    $stmt = $pdo->prepare('SELECT setting_value FROM settings WHERE setting_key = ? LIMIT 1');
    $stmt->execute([$key]);
    $row = $stmt->fetch();
    return $row ? (string)$row['setting_value'] : $default;
}

function setSetting(PDO $pdo, string $key, string $value): void {
    $stmt = $pdo->prepare(
        'INSERT INTO settings (setting_key, setting_value) VALUES (?, ?) '
        . 'ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)'
    );
    $stmt->execute([$key, $value]);
}

function bumpCatalogVersion(PDO $pdo): int {
    $current = (int)getSetting($pdo, 'catalog_version', '1');
    $next = max(1, $current) + 1;
    setSetting($pdo, 'catalog_version', (string)$next);
    return $next;
}

function isAdminLoggedIn(): bool {
    arsamStartSession();
    return !empty($_SESSION['admin_id']);
}

function verifyCsrfToken(): bool {
    arsamStartSession();
    $sessionToken = $_SESSION['csrf_token'] ?? '';
    $headerToken = $_SERVER['HTTP_X_CSRF_TOKEN'] ?? '';
    if ($headerToken === '' && isset($_POST['csrf_token'])) {
        $headerToken = (string)$_POST['csrf_token'];
    }
    return $sessionToken !== '' && $headerToken !== '' && hash_equals($sessionToken, $headerToken);
}

function requireAdminApiAuth(bool $checkCsrf = true): void {
    if (!isAdminLoggedIn()) {
        jsonResponse(401, ['ok' => false, 'error' => 'نشست مدیریت نامعتبر یا منقضی است. لطفاً دوباره وارد شوید.']);
    }
    $method = strtoupper($_SERVER['REQUEST_METHOD'] ?? 'GET');
    if ($checkCsrf && in_array($method, ['POST', 'PUT', 'PATCH', 'DELETE'], true)) {
        if (!verifyCsrfToken()) {
            jsonResponse(403, ['ok' => false, 'error' => 'توکن امنیتی نامعتبر است. صفحه را تازه‌سازی کنید.']);
        }
    }
}

/**
 * Builds the exact JSON payload expected by Android CatalogJsonParser.kt
 */
function buildCatalogPayload(PDO $pdo, bool $includeInactive = false): array {
    $version = (int)getSetting($pdo, 'catalog_version', '1');
    $notice = getSetting($pdo, 'store_notice_fa', 'دفتر خدمات اینترنتی آرسام');

    $catSql = $includeInactive
        ? 'SELECT * FROM categories ORDER BY sort_order ASC, id ASC'
        : 'SELECT * FROM categories WHERE is_active = 1 ORDER BY sort_order ASC, id ASC';
    $catRows = $pdo->query($catSql)->fetchAll();
    $categories = [];
    foreach ($catRows as $c) {
        $categories[] = [
            'id'           => (string)$c['id'],
            'titleFa'      => (string)$c['title_fa'],
            'shortTitleFa' => (string)$c['short_title_fa'],
            'iconKey'      => (string)$c['icon_key'],
            'colorHex'     => (string)$c['color_hex'],
            'subtitleFa'   => (string)$c['subtitle_fa'],
            'sortOrder'    => (int)$c['sort_order'],
            'isActive'     => (bool)$c['is_active'],
        ];
    }

    $offerSql = $includeInactive
        ? 'SELECT * FROM featured_offers ORDER BY sort_order ASC, id ASC'
        : 'SELECT * FROM featured_offers WHERE is_active = 1 ORDER BY sort_order ASC, id ASC';
    $offerRows = $pdo->query($offerSql)->fetchAll();
    $featuredOffers = [];
    foreach ($offerRows as $o) {
        $featuredOffers[] = [
            'id'         => (string)$o['id'],
            'serviceId'  => (string)$o['service_id'],
            'badgeFa'    => (string)$o['badge_fa'],
            'titleFa'    => (string)$o['title_fa'],
            'subtitleFa' => (string)$o['subtitle_fa'],
            'buttonFa'   => (string)$o['button_fa'],
            'colorHex'   => (string)$o['color_hex'],
            'accentHex'  => (string)$o['accent_hex'],
            'imageKey'   => (string)$o['image_key'],
            'sortOrder'  => (int)$o['sort_order'],
            'isActive'   => (bool)$o['is_active'],
        ];
    }

    $srvSql = $includeInactive
        ? 'SELECT * FROM services ORDER BY sort_order ASC, id ASC'
        : 'SELECT * FROM services WHERE is_active = 1 ORDER BY sort_order ASC, id ASC';
    $srvRows = $pdo->query($srvSql)->fetchAll();

    $fieldRows = $pdo->query('SELECT * FROM service_form_fields ORDER BY sort_order ASC, id ASC')->fetchAll();
    $fieldsByService = [];
    foreach ($fieldRows as $f) {
        $opts = json_decode((string)$f['options_json'], true);
        if (!is_array($opts)) {
            $opts = [];
        }
        $fieldsByService[(string)$f['service_id']][] = [
            'key'      => (string)$f['field_key'],
            'labelFa'  => (string)$f['label_fa'],
            'hintFa'   => (string)$f['hint_fa'],
            'type'     => (string)$f['field_type'],
            'required' => (bool)$f['is_required'],
            'options'  => array_values(array_map('strval', $opts)),
        ];
    }

    $services = [];
    foreach ($srvRows as $s) {
        $docs = json_decode((string)$s['required_docs_json'], true);
        $steps = json_decode((string)$s['steps_fa_json'], true);
        $sid = (string)$s['id'];
        $services[] = [
            'id'               => $sid,
            'categoryId'       => (string)$s['category_id'],
            'titleFa'          => (string)$s['title_fa'],
            'shortTitleFa'     => (string)$s['short_title_fa'],
            'descriptionFa'    => (string)$s['description_fa'],
            'simpleTipFa'      => (string)$s['simple_tip_fa'],
            'feeToman'         => (int)$s['fee_toman'],
            'turnaroundFa'     => (string)$s['turnaround_fa'],
            'isRemote'         => (bool)$s['is_remote'],
            'isPopular'        => (bool)$s['is_popular'],
            'badgeTextFa'      => $s['badge_text_fa'] !== null && $s['badge_text_fa'] !== '' ? (string)$s['badge_text_fa'] : null,
            'accentHex'        => (string)$s['accent_hex'],
            'iconKey'          => (string)$s['icon_key'],
            'estimatedMinutes' => (int)$s['estimated_minutes'],
            'requiredDocs'     => is_array($docs) ? array_values(array_map('strval', $docs)) : [],
            'stepsFa'          => is_array($steps) ? array_values(array_map('strval', $steps)) : [],
            'formFields'       => $fieldsByService[$sid] ?? [],
            'sortOrder'        => (int)$s['sort_order'],
            'isActive'         => (bool)$s['is_active'],
        ];
    }

    return [
        'version'        => $version,
        'updatedAt'      => gmdate('Y-m-d\TH:i:s\Z'),
        'storeNoticeFa'  => $notice,
        'categories'     => $categories,
        'services'       => $services,
        'featuredOffers' => $featuredOffers,
    ];
}

function getClientIp(): string {
    return (string)($_SERVER['REMOTE_ADDR'] ?? 'unknown');
}

function checkLoginThrottle(): bool {
    arsamStartSession();
    $now = time();
    $attempts = $_SESSION['login_attempts'] ?? [];
    $attempts = array_filter($attempts, static fn($ts) => is_int($ts) && ($now - $ts) < 60);
    $_SESSION['login_attempts'] = array_values($attempts);
    return count($attempts) < 8;
}

function recordFailedLogin(): void {
    arsamStartSession();
    $_SESSION['login_attempts'][] = time();
}

function clearLoginThrottle(): void {
    arsamStartSession();
    unset($_SESSION['login_attempts']);
}
