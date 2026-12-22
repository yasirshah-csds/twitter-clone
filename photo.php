<?php
declare(strict_types=1);
$name = $_GET['name'] ?? '';
if (!is_string($name) || !preg_match('/^[a-f0-9]{32}\.(jpg|png|gif|webp)$/D', $name, $match)) {
    http_response_code(404);
    exit;
}
$path = __DIR__.'/uploads/'.$name;
if (!is_file($path)) {
    http_response_code(404);
    exit;
}
$types = ['jpg'=>'image/jpeg', 'png'=>'image/png', 'gif'=>'image/gif', 'webp'=>'image/webp'];
header('Content-Type: '.$types[$match[1]]);
header('X-Content-Type-Options: nosniff');
readfile($path);
