<?php
declare(strict_types=1);

function social_id(array $input, string $key = 'id'): int
{
    $value = filter_var($input[$key] ?? null, FILTER_VALIDATE_INT);
    if ($value === false || $value < 1) {
        throw new InvalidArgumentException('Invalid ID.');
    }
    return $value;
}

function social_body(array $input): string
{
    $body = trim(is_string($input['body'] ?? null) ? $input['body'] : '');
    if ($body === '' || preg_match('/^.{1,280}$/usD', $body) !== 1) {
        throw new InvalidArgumentException('Enter between 1 and 280 characters.');
    }
    return $body;
}

function post_image_upload(): ?string
{
    $file = $_FILES['image'] ?? null;
    if ($file === null || ($file['error'] ?? null) === UPLOAD_ERR_NO_FILE) return null;
    if (!is_array($file) || ($file['error'] ?? null) !== UPLOAD_ERR_OK ||
        !is_string($file['tmp_name'] ?? null) || !is_uploaded_file($file['tmp_name']) ||
        ($file['size'] ?? 0) > 5 * 1024 * 1024) {
        throw new InvalidArgumentException('Upload a valid image under 5 MB.');
    }
    $types = [IMAGETYPE_JPEG => 'jpg', IMAGETYPE_PNG => 'png', IMAGETYPE_GIF => 'gif', IMAGETYPE_WEBP => 'webp'];
    $info = @getimagesize($file['tmp_name']);
    if (!$info || !isset($types[$info[2]])) {
        throw new InvalidArgumentException('Use a JPG, PNG, GIF or WebP image.');
    }
    $dir = __DIR__.'/uploads';
    if (!is_dir($dir) && !mkdir($dir, 0755, true) && !is_dir($dir)) {
        throw new InvalidArgumentException('Could not create the image folder.');
    }
    $name = bin2hex(random_bytes(16)).'.'.$types[$info[2]];
    if (!move_uploaded_file($file['tmp_name'], $dir.'/'.$name)) {
        throw new InvalidArgumentException('Could not save the image.');
    }
    return $name;
}

function remove_post_image(?string $name): void
{
    if ($name && preg_match('/^[a-f0-9]{32}\\.(jpg|png|gif|webp)$/D', $name)) {
        @unlink(__DIR__.'/uploads/'.$name);
    }
}

function social_owned(PDO $db, string $table, int $id, int $userId): void
{
    // Table names come only from the fixed calls below.
    $query = $db->prepare("SELECT id FROM $table WHERE id=? AND user_id=?");
    $query->execute([$id, $userId]);
    if (!$query->fetchColumn()) throw new InvalidArgumentException('Record not found or not yours.');
}

function profile(PDO $db, int $id): ?array
{
    $query = $db->prepare(
        'SELECT u.id, u.username, u.bio,
          (SELECT COUNT(*) FROM follows WHERE following_id=u.id) AS followers,
          (SELECT COUNT(*) FROM follows WHERE follower_id=u.id) AS following,
          (SELECT COUNT(*) FROM posts WHERE user_id=u.id) AS posts,
          (SELECT COUNT(*) FROM likes l JOIN posts p ON p.id=l.post_id WHERE p.user_id=u.id) AS likes
         FROM users u WHERE u.id=?'
    );
    $query->execute([$id]);
    return $query->fetch(PDO::FETCH_ASSOC) ?: null;
}

function feed(PDO $db, ?int $profileId = null): array
{
    $sql = 'SELECT p.id, p.user_id, p.body, p.image_path, p.created_at, u.username,
            (SELECT COUNT(*) FROM likes l WHERE l.post_id=p.id) AS likes
            FROM posts p JOIN users u ON u.id=p.user_id';
    if ($profileId !== null) {
        $sql .= ' WHERE p.user_id=?';
    }
    $query = $db->prepare($sql . ' ORDER BY p.id DESC LIMIT 100');
    $query->execute($profileId === null ? [] : [$profileId]);
    $posts = $query->fetchAll(PDO::FETCH_ASSOC);
    $comments = [];
    if ($posts) {
        $ids = array_column($posts, 'id');
        $slots = implode(',', array_fill(0, count($ids), '?'));
        $query = $db->prepare(
            "SELECT c.id, c.post_id, c.user_id, c.body, c.created_at, u.username
             FROM comments c JOIN users u ON u.id=c.user_id
             WHERE c.post_id IN ($slots) ORDER BY c.id ASC"
        );
        $query->execute($ids);
        $comments = $query->fetchAll(PDO::FETCH_ASSOC);
    }
    return ['posts' => $posts, 'comments' => $comments];
}

function social_action(PDO $db, int $userId, string $action, array $input): void
{
    switch ($action) {
        case 'post_create':
            $body = trim(is_string($input['body'] ?? null) ? $input['body'] : '');
            if ($body !== '' && preg_match('/^.{1,280}$/usD', $body) !== 1)
                throw new InvalidArgumentException('Posts can contain up to 280 characters.');
            $image = post_image_upload();
            if ($body === '' && !$image) throw new InvalidArgumentException('Write a post or add an image.');
            try {
                $db->prepare('INSERT INTO posts (user_id,body,image_path) VALUES (?,?,?)')
                    ->execute([$userId, $body, $image]);
            } catch (Throwable $ex) {
                remove_post_image($image);
                throw $ex;
            }
            return;
        case 'post_update':
            $id = social_id($input);
            social_owned($db, 'posts', $id, $userId);
            $body = trim(is_string($input['body'] ?? null) ? $input['body'] : '');
            if ($body === '') {
                $check = $db->prepare('SELECT image_path FROM posts WHERE id=?');
                $check->execute([$id]);
                if (!$check->fetchColumn()) throw new InvalidArgumentException('Write a post or add an image.');
            } else {
                $body = social_body($input);
            }
            $db->prepare('UPDATE posts SET body=? WHERE id=? AND user_id=?')
                ->execute([$body, $id, $userId]);
            return;
        case 'post_delete':
            $lookup = $db->prepare('SELECT image_path FROM posts WHERE id=? AND user_id=?');
            $lookup->execute([social_id($input), $userId]);
            $image = $lookup->fetchColumn();
            $query = $db->prepare('DELETE FROM posts WHERE id=? AND user_id=?');
            $query->execute([social_id($input), $userId]);
            if (!$query->rowCount()) throw new InvalidArgumentException('Post not found or not yours.');
            remove_post_image(is_string($image) ? $image : null);
            return;
        case 'comment_create':
            $db->prepare('INSERT INTO comments (post_id,user_id,body) VALUES (?,?,?)')
                ->execute([social_id($input), $userId, social_body($input)]);
            return;
        case 'comment_update':
            social_owned($db, 'comments', social_id($input), $userId);
            $db->prepare('UPDATE comments SET body=? WHERE id=? AND user_id=?')
                ->execute([social_body($input), social_id($input), $userId]);
            return;
        case 'comment_delete':
            $query = $db->prepare('DELETE FROM comments WHERE id=? AND user_id=?');
            $query->execute([social_id($input), $userId]);
            if (!$query->rowCount()) throw new InvalidArgumentException('Comment not found or not yours.');
            return;
        case 'like':
            $db->prepare('INSERT INTO likes (user_id,post_id) VALUES (?,?) ON DUPLICATE KEY UPDATE user_id=VALUES(user_id)')
                ->execute([$userId, social_id($input)]);
            return;
        case 'unlike':
            $db->prepare('DELETE FROM likes WHERE user_id=? AND post_id=?')
                ->execute([$userId, social_id($input)]);
            return;
        case 'follow':
            $id = social_id($input);
            if ($id === $userId) throw new InvalidArgumentException('Cannot follow yourself.');
            $db->prepare('INSERT INTO follows (follower_id,following_id) VALUES (?,?) ON DUPLICATE KEY UPDATE follower_id=VALUES(follower_id)')
                ->execute([$userId, $id]);
            return;
        case 'unfollow':
            $db->prepare('DELETE FROM follows WHERE follower_id=? AND following_id=?')
                ->execute([$userId, social_id($input)]);
            return;
        default:
            throw new InvalidArgumentException('Unknown action.');
    }
}
