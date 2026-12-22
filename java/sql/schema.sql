-- TwitterClone Database Schema
-- Run this script once to initialize the database.

CREATE DATABASE IF NOT EXISTS twitter_clone
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE twitter_clone;

-- ─────────────────────────────────────────────
--  USERS
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    user_id      INT            AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)    NOT NULL UNIQUE,
    email        VARCHAR(100)   NOT NULL UNIQUE,
    password     VARCHAR(64)    NOT NULL,          -- SHA-256 hex digest
    display_name VARCHAR(100)   NOT NULL,
    bio          TEXT,
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_username (username),
    INDEX idx_email    (email)
) ENGINE=InnoDB;

-- ─────────────────────────────────────────────
--  TWEETS
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS tweets (
    tweet_id   INT        AUTO_INCREMENT PRIMARY KEY,
    user_id    INT        NOT NULL,
    content    TEXT       NOT NULL,
    image_path VARCHAR(500),
    like_count INT        NOT NULL DEFAULT 0,
    created_at TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id   (user_id),
    INDEX idx_created_at(created_at)
) ENGINE=InnoDB;

-- ─────────────────────────────────────────────
--  FOLLOWS
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS follows (
    follow_id    INT       AUTO_INCREMENT PRIMARY KEY,
    follower_id  INT       NOT NULL,
    following_id INT       NOT NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (follower_id)  REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (following_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY uq_follow (follower_id, following_id),
    INDEX idx_follower  (follower_id),
    INDEX idx_following (following_id)
) ENGINE=InnoDB;
