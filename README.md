# Twitter Clone

## Java MVC version

The [Java project](java/) uses a servlet to handle requests, JSP views to render pages, and JDBC data access objects to query MySQL. The home feed shows posts from you and people you follow.

1. Import `java/sql/schema.sql` into MySQL. This version uses a separate `twitter_clone` database.
2. Configure `TWITTER_DB_USER` and `TWITTER_DB_PASSWORD` for Tomcat. Set `TWITTER_DB_URL` if MySQL runs elsewhere.
3. From `java/`, run `mvn package` with JDK 11 or newer. Deploy `target/TwitterClone.war` to Tomcat 9 and open http://localhost:8080/TwitterClone/.

Use test accounts only. This historical version uses unsalted SHA-256 for passwords.

## Chirp for XAMPP

Plain PHP social app backed by MariaDB/MySQL. No Java, Tomcat, Maven or Docker required.

## Windows setup

1. Install XAMPP from https://www.apachefriends.org/download.html (Windows 64-bit, PHP 8.3 or newer).
2. Start Apache and MySQL in XAMPP Control Panel.
3. Copy this folder to `C:\xampp\htdocs\chirp`.
4. Open http://localhost/phpmyadmin and import `database/schema.sql` from the Import tab. The script creates the `chirp` database.
5. Open http://localhost/chirp/ and register an account.

If you already imported the original schema, import `database/add_post_images.sql` in phpMyAdmin instead of reimporting the schema. It adds the image column without removing existing posts. The app saves photos in `uploads/`, which Apache must be able to write to. Keep its `.htaccess` file in place. JPG, PNG, GIF and WebP files up to 5 MB are supported. If PHP rejects larger files, check `upload_max_filesize` and `post_max_size` in `php.ini` and restart Apache.

The app defaults to database user `root` with an empty password, matching a default local XAMPP installation. If your server has a password, configure the `CHIRP_DB_PASSWORD` environment variable for Apache. `CHIRP_DB_USER`, `CHIRP_DB_HOST`, `CHIRP_DB_PORT` and `CHIRP_DB_NAME` are also supported. Restart Apache after changing its environment.

If your standalone MariaDB service already occupies port 3306, stop that service before starting XAMPP MySQL, or configure a different port and the matching app settings. Keep a backup of any existing database before changing services.

## Features

Register, login, logout, edit or delete your account. Create, read, edit and delete your posts and comments. Like and unlike posts. Follow and unfollow users. Profiles show follower, following, post and received-like counts. The feed shows the newest 100 posts.

## Files

- `index.php` renders the basic interface.
- `db.php` provides PDO and session helpers.
- `accounts.php` handles authentication and account changes.
- `social.php` handles posts, comments, likes and follows.
- `database/schema.sql` creates the database tables.

SQL inputs use prepared statements. Forms use CSRF tokens, passwords use PHP password hashing, and displayed content is escaped. This is a local learning app. Add HTTPS, rate limiting, a restricted database account and production configuration before public deployment. Account deletion cascades to related content.

