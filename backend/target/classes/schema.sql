-- ═══════════════════════════════════════════════════════════
-- Digital Notice Board — MySQL Schema
-- Run: mysql -u root -p notice_board < schema.sql
-- ═══════════════════════════════════════════════════════════

CREATE DATABASE IF NOT EXISTS notice_board CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE notice_board;

-- ─── Users ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(150)  NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL COMMENT 'BCrypt hashed',
    role        ENUM('ADMIN','STAFF','USER') NOT NULL DEFAULT 'USER',
    department  VARCHAR(100),
    active      BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME      ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role  (role)
) ENGINE=InnoDB;

-- ─── Categories ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS categories (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    emoji       VARCHAR(10),
    color_hex   VARCHAR(10),
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ─── Notices ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS notices (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(300)  NOT NULL,
    content     LONGTEXT      NOT NULL,
    category    VARCHAR(50)   NOT NULL DEFAULT 'general',
    priority    ENUM('NORMAL','HIGH','CRITICAL') NOT NULL DEFAULT 'NORMAL',
    author_id   BIGINT        NOT NULL,
    pinned      BOOLEAN       NOT NULL DEFAULT FALSE,
    views       INT           NOT NULL DEFAULT 0,
    likes_count INT           NOT NULL DEFAULT 0,
    media_url   VARCHAR(500),
    media_type  ENUM('IMAGE','PDF','VIDEO'),
    scheduled   BOOLEAN       NOT NULL DEFAULT FALSE,
    publish_at  DATETIME,
    expiry_at   DATETIME,
    expired     BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME      ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_category  (category),
    INDEX idx_pinned    (pinned),
    INDEX idx_scheduled (scheduled),
    INDEX idx_expiry    (expiry_at),
    FULLTEXT INDEX ft_search (title, content)
) ENGINE=InnoDB;

-- ─── Comments ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS comments (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    notice_id   BIGINT        NOT NULL,
    user_id     BIGINT        NOT NULL,
    text        TEXT          NOT NULL,
    likes_count INT           NOT NULL DEFAULT 0,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (notice_id) REFERENCES notices(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)   REFERENCES users(id)   ON DELETE CASCADE,
    INDEX idx_notice (notice_id)
) ENGINE=InnoDB;

-- ─── Likes ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS notice_likes (
    notice_id   BIGINT  NOT NULL,
    user_id     BIGINT  NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (notice_id, user_id),
    FOREIGN KEY (notice_id) REFERENCES notices(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)   REFERENCES users(id)   ON DELETE CASCADE
) ENGINE=InnoDB;

-- ─── Comment Likes ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS comment_likes (
    comment_id  BIGINT  NOT NULL,
    user_id     BIGINT  NOT NULL,
    PRIMARY KEY (comment_id, user_id),
    FOREIGN KEY (comment_id) REFERENCES comments(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)    REFERENCES users(id)    ON DELETE CASCADE
) ENGINE=InnoDB;

-- ─── Notifications (Log) ────────────────────────────────────
CREATE TABLE IF NOT EXISTS notifications (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT,
    type        ENUM('PUSH','EMAIL','SMS','SYSTEM') NOT NULL,
    title       VARCHAR(200)  NOT NULL,
    message     TEXT          NOT NULL,
    target_role ENUM('ALL','ADMIN','STAFF','USER') DEFAULT 'ALL',
    sent_by     BIGINT,
    `read`      BOOLEAN       NOT NULL DEFAULT FALSE,
    sent_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)  REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (sent_by)  REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ─── Scheduled Posts Queue (for Spring @Scheduled) ───────────
CREATE TABLE IF NOT EXISTS scheduled_posts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    notice_id   BIGINT        NOT NULL,
    publish_at  DATETIME      NOT NULL,
    processed   BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (notice_id) REFERENCES notices(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ─── Seed Data ───────────────────────────────────────────────
INSERT IGNORE INTO categories (name, emoji, color_hex) VALUES
  ('general',   '📋', '#6c63ff'),
  ('urgent',    '🚨', '#d63031'),
  ('event',     '🎉', '#00b894'),
  ('academic',  '🎓', '#0984e3'),
  ('sports',    '⚽', '#fdcb6e'),
  ('cultural',  '🎨', '#fd79a8'),
  ('exam',      '📝', '#e17055'),
  ('placement', '💼', '#00cec9');

-- Admin user (password: admin123 BCrypt hash)
INSERT IGNORE INTO users (name, email, password, role, department, active) VALUES
  ('Admin User',   'admin@notice.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'Administration', TRUE),
  ('Staff Member', 'staff@notice.com', '$2a$10$Sl3eSUpGkBKXIuQG3c2/lOJHVv6VE/1J9dV6e1VHXKR0LW8x69Yy', 'STAFF', 'Academics',      TRUE),
  ('Regular User', 'user@notice.com',  '$2a$10$d2vXBLqNVHBnhzP3S3lxBed7yxwKLVB1.BxoK08MWgAPlNj8Pu/x6', 'USER',  'Student',        TRUE);
-- Note: Passwords above are BCrypt hashes for admin123/staff123/user123

-- Sample notices
INSERT IGNORE INTO notices (title, content, category, priority, author_id, pinned, views, likes_count, expiry_at) VALUES
  ('Annual Tech Fest 2026 — Registration Open!',
   'We are excited to announce the Annual Tech Fest 2026! Features hackathons, coding competitions, and guest lectures. Registration deadline: April 10, 2026.',
   'event', 'HIGH', 1, TRUE, 320, 42, DATE_ADD(NOW(), INTERVAL 30 DAY)),
  ('Urgent: FYP Submission Deadline Extended',
   'Due to technical issues with the submission portal, the deadline has been extended to March 28, 2026.',
   'urgent', 'CRITICAL', 2, TRUE, 654, 88, DATE_ADD(NOW(), INTERVAL 9 DAY)),
  ('Library Extended Hours During Exams',
   'The central library will remain open 24/7 during the examination period (April 1–20, 2026).',
   'academic', 'NORMAL', 2, FALSE, 298, 45, DATE_ADD(NOW(), INTERVAL 32 DAY));
