<?php
declare(strict_types=1);
require __DIR__.'/db.php';
require __DIR__.'/accounts.php';
require __DIR__.'/social.php';

$user = current_user();
$error = $_SESSION['error'] ?? '';
unset($_SESSION['error']);
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    try {
        verify_csrf();
        $action = (string)($_POST['action'] ?? '');
        if (in_array($action, ['register','login','logout','account_update','account_delete'], true)) {
            account_action($action);
        } else {
            $user = require_user();
            social_action(db(), (int)$user['id'], $action, $_POST);
        }
        redirect_to('index.php');
    } catch (InvalidArgumentException $ex) {
        $error = $ex->getMessage();
    } catch (PDOException $ex) {
        $error = 'Database operation failed. Check your input and database setup.';
    }
    $user = current_user();
}
function action_form(string $action, array $fields, string $label): void {
    echo '<form method="post"'.($action === 'post_create' ? ' enctype="multipart/form-data"' : '').'><input type="hidden" name="csrf" value="'.e(csrf_token()).'">';
    echo '<input type="hidden" name="action" value="'.e($action).'">';
    foreach ($fields as $key => $value) {
        if ($key === 'id') {
            echo '<input type="hidden" name="id" value="'.e($value).'">';
        } elseif ($key === 'body' || $key === 'bio') {
            echo '<label>'.e($key).' <textarea name="'.e($key).'" maxlength="'.($key === 'body' ? 280 : 500).'">'.e($value).'</textarea></label>';
        } else {
            echo '<label>'.e($key).' <input name="'.e($key).'" type="'.($key === 'password' ? 'password' : 'text').'" value="'.e($value).'"></label>';
        }
    }
    if ($action === 'post_create') echo '<label class="upload">Photo <input type="file" name="image" accept="image/jpeg,image/png,image/gif,image/webp"></label>';
    echo '<button>'.e($label).'</button></form>';
}
$data = ['posts'=>[], 'comments'=>[]];
$profile = null;
if ($user) {
    try {
        $id = isset($_GET['user']) ? filter_var($_GET['user'], FILTER_VALIDATE_INT, ['options'=>['min_range'=>1]]) : null;
        if ($id === false) throw new InvalidArgumentException('Invalid profile ID');
        $data = feed(db(), $id);
        if ($id !== null) $profile = profile(db(), $id);
    } catch (InvalidArgumentException | PDOException $ex) {
        $error = 'Could not load this page. Check the profile or database setup.';
    }
}
?>
<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Chirp</title>
<style>
*{box-sizing:border-box}
body{font:14px Arial,Helvetica,sans-serif;margin:0;color:#333;background:#e6f3fa}
header{background:#45a8df;border-bottom:1px solid #2786bb}
.bar{max-width:760px;margin:auto;display:flex;align-items:center;gap:10px;padding:8px 14px}
.brand{font-size:27px;font-weight:bold;color:white;text-decoration:none}
.bird{width:43px;height:38px}
main{max-width:760px;margin:18px auto;padding:14px;background:white;border:1px solid #b5d3e3}
nav{background:#eef8fd;border-bottom:1px solid #beddeb;padding:9px}
article,section{border:1px solid #c7dfe9;padding:12px;margin:12px 0}
article{border-width:0 0 1px;margin:0;padding:14px 4px}
h2{font-size:19px;color:#247aa7;margin:12px 0}
h3{font-size:14px;margin:10px 0 4px}
form{margin:5px 0}label{display:inline-block;margin:3px}
button,input,textarea{font:inherit;padding:5px}
button{background:#319bd4;color:white;border:1px solid #2485b8;border-radius:3px;cursor:pointer}
textarea{vertical-align:middle;max-width:100%;width:340px;border:1px solid #abc9d8}
a{color:#1675a5}small{color:#666}.error{color:#a00}
.post-photo{display:block;max-width:100%;max-height:420px;margin:8px 0}
article form{display:inline-block;margin:3px}
article button{font-size:12px}
</style></head><body>
<header><div class="bar"><img class="bird" src="bird.svg" alt=""><a class="brand" href="index.php">Chirp</a></div></header>
<main>
<?php if ($error): ?><p class="error"><?=e($error)?></p><?php endif; ?>
<?php if (!$user): ?>
<section><h2>Login</h2><?php action_form('login',['username'=>'','password'=>''],'Login'); ?></section>
<section><h2>Register</h2><?php action_form('register',['username'=>'','password'=>''],'Register'); ?></section>
<?php else: ?>
<nav><a href="index.php">Feed</a> | <a href="?user=<?=e($user['id'])?>">My profile</a></nav>
<?php action_form('logout',[],'Logout'); ?>
<?php if (isset($_GET['user'])): ?>
<section>
<?php if ($profile): ?>
<h2><?=e($profile['username'])?></h2><p><?=e($profile['bio'])?></p>
<p>Followers <?=e($profile['followers'])?> | Following <?=e($profile['following'])?> | Likes <?=e($profile['likes'])?> | Posts <?=e($profile['posts'])?></p>
<?php if ($profile['id'] == $user['id']): ?>
<h3>Edit account</h3>
<?php action_form('account_update',['username'=>$profile['username'],'bio'=>$profile['bio'],'password'=>''],'Save account');
action_form('account_delete',[],'Delete account permanently'); ?>
<?php else: ?>
<?php action_form('follow',['id'=>$profile['id']],'Follow'); action_form('unfollow',['id'=>$profile['id']],'Unfollow'); ?>
<?php endif; ?>
<?php else: ?><p>Profile not found.</p><?php endif; ?>
</section>
<?php endif; ?>
<section><h2>New post</h2><?php action_form('post_create',['body'=>''],'Post'); ?></section>
<h2><?=isset($_GET['user'])?'User posts':'Recent posts'?></h2>
<?php foreach ($data['posts'] as $p): ?>
<article>
<strong><a href="?user=<?=e($p['user_id'])?>"><?=e($p['username'])?></a></strong>
<p><?=nl2br(e($p['body']))?></p><small><?=e($p['created_at'])?> | Likes <?=e($p['likes'])?></small>
<?php if ($p['image_path']): ?><img class="post-photo" src="photo.php?name=<?=e(rawurlencode($p['image_path']))?>" alt="Post photo" loading="lazy"><?php endif; ?>
<?php action_form('like',['id'=>$p['id']],'Like'); action_form('unlike',['id'=>$p['id']],'Unlike');
if ($p['user_id'] == $user['id']) {
    action_form('post_update',['id'=>$p['id'],'body'=>$p['body']],'Save post');
    action_form('post_delete',['id'=>$p['id']],'Delete post');
} ?>
<h3>Comments</h3>
<?php foreach ($data['comments'] as $c): if ($c['post_id'] != $p['id']) continue; ?>
<div><strong><?=e($c['username'])?></strong> <?=e($c['body'])?>
<?php if ($c['user_id'] == $user['id']) {
    action_form('comment_update',['id'=>$c['id'],'body'=>$c['body']],'Save comment');
    action_form('comment_delete',['id'=>$c['id']],'Delete comment');
} ?></div>
<?php endforeach; ?>
<?php action_form('comment_create',['id'=>$p['id'],'body'=>''],'Comment'); ?>
</article>
<?php endforeach; endif; ?>
</main></body></html>
