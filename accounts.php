<?php
declare(strict_types=1);

function account_action(string $action): void {
    verify_csrf();
    $pdo = db();
    $username = is_string($_POST['username'] ?? null) ? trim($_POST['username']) : '';
    $password = is_string($_POST['password'] ?? null) ? $_POST['password'] : '';
    $bio = is_string($_POST['bio'] ?? null) ? trim($_POST['bio']) : '';
    try {
        switch ($action) {
            case 'register':
                if (!preg_match('/^[A-Za-z0-9_]{3,40}$/D', $username)) {
                    throw new InvalidArgumentException('Use 3–40 letters, numbers or underscores.');
                }
                if (strlen($password) < 8 || strlen($password) > 72) {
                    throw new InvalidArgumentException('Use a password between 8 and 72 bytes.');
                }
                $q = $pdo->prepare('INSERT INTO users (username, password_hash) VALUES (?, ?)');
                $q->execute([$username, password_hash($password, PASSWORD_DEFAULT)]);
                session_regenerate_id(true);
                $_SESSION['user_id'] = $pdo->lastInsertId();
                $_SESSION['csrf'] = bin2hex(random_bytes(32));
                break;
            case 'login':
                $q = $pdo->prepare('SELECT id, password_hash FROM users WHERE username = ?');
                $q->execute([$username]);
                $user = $q->fetch();
                if (!$user || !password_verify($password, $user['password_hash'])) {
                    throw new InvalidArgumentException('Invalid username or password.');
                }
                session_regenerate_id(true);
                $_SESSION['user_id'] = $user['id'];
                $_SESSION['csrf'] = bin2hex(random_bytes(32));
                break;
            case 'logout':
                $_SESSION = [];
                session_regenerate_id(true);
                break;
            case 'account_update':
                $user = require_user();
                if (!preg_match('/^[A-Za-z0-9_]{3,40}$/D', $username) || strlen($bio) > 500) {
                    throw new InvalidArgumentException('Invalid username or bio too long.');
                }
                if ($password !== '' && (strlen($password) < 8 || strlen($password) > 72)) {
                    throw new InvalidArgumentException('Use a password between 8 and 72 bytes.');
                }
                if ($password === '') {
                    $q = $pdo->prepare('UPDATE users SET username = ?, bio = ? WHERE id = ?');
                    $q->execute([$username, $bio, $user['id']]);
                } else {
                    $q = $pdo->prepare('UPDATE users SET username = ?, bio = ?, password_hash = ? WHERE id = ?');
                    $q->execute([$username, $bio, password_hash($password, PASSWORD_DEFAULT), $user['id']]);
                    session_regenerate_id(true);
                }
                break;
            case 'account_delete':
                $user = require_user();
                $q = $pdo->prepare('DELETE FROM users WHERE id = ?');
                $q->execute([$user['id']]);
                $_SESSION = [];
                session_regenerate_id(true);
                break;
            default:
                throw new InvalidArgumentException('Unknown account action.');
        }
    } catch (InvalidArgumentException $exception) {
        $_SESSION['error'] = $exception->getMessage();
    } catch (PDOException $exception) {
        $_SESSION['error'] = $exception->getCode() === '23000'
            ? 'Username already exists.' : 'Database request failed.';
    }
    redirect_to();
}
