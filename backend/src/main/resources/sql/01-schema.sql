-- FindIt 校园智能失物招领平台
-- 01-schema.sql：完整建表脚本（首次初始化会删除同名表，请勿对已有生产库执行）
-- 字符集统一 utf8mb4，存储引擎 InnoDB

CREATE DATABASE IF NOT EXISTS findit_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE findit_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS report_record;
DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS claim_record;
DROP TABLE IF EXISTS match_record;
DROP TABLE IF EXISTS item_image;
DROP TABLE IF EXISTS found_item;
DROP TABLE IF EXISTS lost_item;
DROP TABLE IF EXISTS item_category;
DROP TABLE IF EXISTS sys_user;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE sys_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username      VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    email         VARCHAR(120) NOT NULL COMMENT '邮箱',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    nickname      VARCHAR(50)  NOT NULL COMMENT '昵称',
    avatar        VARCHAR(255) DEFAULT NULL COMMENT '头像访问路径',
    contact       VARCHAR(100) DEFAULT NULL COMMENT '公开联系方式',
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    last_login_at DATETIME     DEFAULT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    UNIQUE KEY uk_user_email (email),
    KEY idx_user_status (status),
    KEY idx_user_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE item_category (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon       VARCHAR(50) DEFAULT 'package' COMMENT 'Lucide 图标标识',
    color      VARCHAR(20) DEFAULT '#7568E8' COMMENT '主题色',
    sort_order INT         NOT NULL DEFAULT 0,
    status     TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted    TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_name (name),
    KEY idx_category_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品分类表';

CREATE TABLE lost_item (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    user_id       BIGINT        NOT NULL COMMENT '发布者',
    category_id   BIGINT        NOT NULL,
    name          VARCHAR(100)  NOT NULL COMMENT '物品名称',
    color         VARCHAR(30)   DEFAULT NULL,
    lost_time     DATETIME      NOT NULL,
    lost_location VARCHAR(150)  NOT NULL,
    description   TEXT          DEFAULT NULL,
    features      TEXT          DEFAULT NULL COMMENT '公开物品特征',
    contact       VARCHAR(100)  DEFAULT NULL,
    status        VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/FOUND/CLOSED',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_lost_user (user_id),
    KEY idx_lost_category (category_id),
    KEY idx_lost_status (status),
    KEY idx_lost_time (lost_time),
    KEY idx_lost_created (created_at),
    CONSTRAINT fk_lost_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_lost_category FOREIGN KEY (category_id) REFERENCES item_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='失物信息表';

CREATE TABLE found_item (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    user_id            BIGINT       NOT NULL COMMENT '拾获者',
    category_id        BIGINT       NOT NULL,
    name               VARCHAR(100) NOT NULL,
    color              VARCHAR(30)  DEFAULT NULL,
    found_time         DATETIME     NOT NULL,
    found_location     VARCHAR(150) NOT NULL,
    public_description TEXT         DEFAULT NULL COMMENT '公开描述',
    public_features    TEXT         DEFAULT NULL COMMENT '公开特征',
    private_features   TEXT         NOT NULL COMMENT '私密验证特征，仅物主和管理员可见',
    contact            VARCHAR(100) DEFAULT NULL,
    status             VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/PENDING_HANDOVER/RETURNED/CLOSED',
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted            TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_found_user (user_id),
    KEY idx_found_category (category_id),
    KEY idx_found_status (status),
    KEY idx_found_time (found_time),
    KEY idx_found_created (created_at),
    CONSTRAINT fk_found_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_found_category FOREIGN KEY (category_id) REFERENCES item_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='招领信息表';

CREATE TABLE item_image (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    item_type     VARCHAR(10)  DEFAULT NULL COMMENT 'LOST/FOUND，为空表示尚未绑定',
    item_id       BIGINT       DEFAULT NULL,
    uploader_id   BIGINT       NOT NULL,
    url           VARCHAR(255) NOT NULL COMMENT '访问路径，不保存二进制',
    original_name VARCHAR(200) DEFAULT NULL,
    size          BIGINT       DEFAULT 0,
    content_type  VARCHAR(100) DEFAULT NULL,
    sort_order    INT          NOT NULL DEFAULT 0,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_image_item (item_type, item_id),
    KEY idx_image_uploader (uploader_id),
    CONSTRAINT fk_image_uploader FOREIGN KEY (uploader_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品图片表';

CREATE TABLE match_record (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    lost_item_id   BIGINT        NOT NULL,
    found_item_id  BIGINT        NOT NULL,
    name_score     DECIMAL(5,2)  NOT NULL DEFAULT 0,
    location_score DECIMAL(5,2)  NOT NULL DEFAULT 0,
    time_score     DECIMAL(5,2)  NOT NULL DEFAULT 0,
    color_score    DECIMAL(5,2)  NOT NULL DEFAULT 0,
    feature_score  DECIMAL(5,2)  NOT NULL DEFAULT 0,
    total_score    DECIMAL(5,2)  NOT NULL DEFAULT 0,
    level          VARCHAR(20)   NOT NULL COMMENT 'HIGH/MEDIUM/POSSIBLE',
    reasons        TEXT          DEFAULT NULL COMMENT '各维度可解释理由',
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_match_pair (lost_item_id, found_item_id),
    KEY idx_match_score (total_score),
    KEY idx_match_created (created_at),
    CONSTRAINT fk_match_lost FOREIGN KEY (lost_item_id) REFERENCES lost_item (id) ON DELETE CASCADE,
    CONSTRAINT fk_match_found FOREIGN KEY (found_item_id) REFERENCES found_item (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='智能匹配记录表';

CREATE TABLE claim_record (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    found_item_id   BIGINT       NOT NULL,
    lost_item_id    BIGINT       DEFAULT NULL COMMENT '申请人用于佐证的失物记录',
    claimant_id     BIGINT       NOT NULL COMMENT '申请人',
    owner_id        BIGINT       NOT NULL COMMENT '招领发布者',
    statement       TEXT         NOT NULL COMMENT '认领说明',
    proof           TEXT         NOT NULL COMMENT '所有权证明说明',
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/CANCELLED/COMPLETED',
    review_note     VARCHAR(500) DEFAULT NULL,
    reviewed_at     DATETIME     DEFAULT NULL,
    completed_at    DATETIME     DEFAULT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_claim_found_claimant (found_item_id, claimant_id),
    KEY idx_claim_found (found_item_id),
    KEY idx_claim_claimant (claimant_id),
    KEY idx_claim_owner (owner_id),
    KEY idx_claim_status (status),
    KEY idx_claim_created (created_at),
    CONSTRAINT fk_claim_found FOREIGN KEY (found_item_id) REFERENCES found_item (id),
    CONSTRAINT fk_claim_lost FOREIGN KEY (lost_item_id) REFERENCES lost_item (id) ON DELETE SET NULL,
    CONSTRAINT fk_claim_claimant FOREIGN KEY (claimant_id) REFERENCES sys_user (id),
    CONSTRAINT fk_claim_owner FOREIGN KEY (owner_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='认领申请表';

CREATE TABLE favorite (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    item_type  VARCHAR(10) NOT NULL COMMENT 'LOST/FOUND',
    item_id    BIGINT      NOT NULL,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_favorite_user_item (user_id, item_type, item_id),
    KEY idx_favorite_item (item_type, item_id),
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

CREATE TABLE notification (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(30)  NOT NULL COMMENT 'MATCH/CLAIM/ITEM/ANNOUNCEMENT/REPORT',
    title      VARCHAR(120) NOT NULL,
    content    VARCHAR(1000) DEFAULT NULL,
    link       VARCHAR(255) DEFAULT NULL,
    is_read    TINYINT      NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notification_user_read (user_id, is_read),
    KEY idx_notification_created (created_at),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站内通知表';

CREATE TABLE report_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    reporter_id BIGINT       NOT NULL,
    item_type   VARCHAR(10)  NOT NULL,
    item_id     BIGINT       NOT NULL,
    reason      VARCHAR(100) NOT NULL,
    description TEXT         DEFAULT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/HANDLED/REJECTED',
    handle_note VARCHAR(500) DEFAULT NULL,
    handled_by  BIGINT       DEFAULT NULL,
    handled_at  DATETIME     DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_report_status (status),
    KEY idx_report_item (item_type, item_id),
    KEY idx_report_reporter (reporter_id),
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES sys_user (id),
    CONSTRAINT fk_report_handler FOREIGN KEY (handled_by) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报表';

CREATE TABLE announcement (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    title      VARCHAR(120) NOT NULL,
    content    TEXT         NOT NULL,
    status     VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED' COMMENT 'PUBLISHED/OFFLINE',
    author_id  BIGINT       NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted    TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_announcement_status_created (status, created_at),
    CONSTRAINT fk_announcement_author FOREIGN KEY (author_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='平台公告表';

CREATE TABLE operation_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    admin_id    BIGINT       NOT NULL,
    action      VARCHAR(60)  NOT NULL,
    target_type VARCHAR(30)  DEFAULT NULL,
    target_id   BIGINT       DEFAULT NULL,
    detail      VARCHAR(1000) DEFAULT NULL,
    ip          VARCHAR(64)  DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_log_admin (admin_id),
    KEY idx_log_target (target_type, target_id),
    KEY idx_log_created (created_at),
    CONSTRAINT fk_log_admin FOREIGN KEY (admin_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='后台操作日志表';
