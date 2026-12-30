<?php
/**
 * Kafinet Arsam — Central Database & Security Configuration
 * Reads from environment variables when provided, otherwise uses standard
 * XAMPP / cPanel / DirectAdmin local defaults that you can adjust here.
 */
declare(strict_types=1);

return [
    'db' => [
        'host'    => getenv('DB_HOST') ?: '127.0.0.1',
        'port'    => (int)(getenv('DB_PORT') ?: 3306),
        'name'    => getenv('DB_NAME') ?: 'kafinet_arsam',
        'user'    => getenv('DB_USER') ?: 'root',
        'pass'    => getenv('DB_PASS') !== false ? (string)getenv('DB_PASS') : '',
        'charset' => 'utf8mb4',
    ],
    'session_name' => 'arsam_admin_sess',
];
