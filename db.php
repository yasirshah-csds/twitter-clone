<?php
declare(strict_types=1);

function db(): PDO {
    static $connection = null;
    if ($connection === null) {
        $host = getenv('CHIRP_DB_HOST') ?: '127.0.0.1';
        $port = getenv('CHIRP_DB_PORT') ?: '3306';
        $name = getenv('CHIRP_DB_NAME') ?: 'chirp';
        $user = getenv('CHIRP_DB_USER') ?: 'root';
        $password = getenv('CHIRP_DB_PASSWORD');
        $connection = new PDO("mysql:host=$host;port=$port;dbname=$name;charset=utf8mb4", $user,
            $password === false ? '' : $password, [
                PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                PDO::ATTR_EMULATE_PREPARES => false
            ]);
    }
    return $connection;
}

if (session_status() !== PHP_SESSION_ACTIVE) {
    ini_set('session.use_strict_mode', '1');
    session_set_cookie_params([
        'httponly' => true,
        'samesite' => 'Lax',
        'secure' => !empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off',
        'path' => '/'
    ]);
    session_start();
}

function e($value): string {
    return htmlspecialchars((string)$value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function csrf_token(): string {
    if (empty($_SESSION['csrf'])) $_SESSION['csrf'] = bin2hex(random_bytes(32));
    return $_SESSION['csrf'];
}

function verify_csrf(): void {
    $sent = $_POST['csrf'] ?? '';
    if (!is_string($sent) || !hash_equals(csrf_token(), $sent)) {
        http_response_code(403);
        exit('Invalid request.');
    }
}

function current_user(): ?array {
    if (empty($_SESSION['user_id'])) return null;
    $q = db()->prepare('SELECT id, username, bio FROM users WHERE id = ?');
    $q->execute([$_SESSION['user_id']]);
    $user = $q->fetch();
    if (!$user) {
        unset($_SESSION['user_id']);
        return null;
    }
    return $user;
}

function redirect_to(string $path = 'index.php'): never {
    header('Location: ' . $path, true, 303);
    exit;
}

function require_user(): array {
    $user = current_user();
    if (!$user) redirect_to();
    return $user;
}
