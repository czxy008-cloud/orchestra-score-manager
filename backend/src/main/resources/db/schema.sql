CREATE DATABASE IF NOT EXISTS orchestra_score DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE orchestra_score;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `role` VARCHAR(20) NOT NULL COMMENT '角色：CONDUCTOR指挥/MUSICIAN乐手/ADMIN管理员',
    `section_id` BIGINT DEFAULT NULL COMMENT '所属声部ID',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '电话',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `section` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(50) NOT NULL COMMENT '声部名称',
    `category` VARCHAR(30) NOT NULL COMMENT '声部分类：STRINGS弦乐/BRASS铜管/WOODWINDOW木管/PERCUSSION打击乐/OTHER其他',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='声部表';

CREATE TABLE IF NOT EXISTS `score` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '乐谱标题',
    `composer` VARCHAR(100) NOT NULL COMMENT '作曲家',
    `arranger` VARCHAR(100) DEFAULT NULL COMMENT '编曲者',
    `description` TEXT DEFAULT NULL COMMENT '乐谱描述',
    `opus_number` VARCHAR(50) DEFAULT NULL COMMENT '作品编号',
    `movement` VARCHAR(100) DEFAULT NULL COMMENT '乐章',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乐谱表';

CREATE TABLE IF NOT EXISTS `score_version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `score_id` BIGINT NOT NULL COMMENT '乐谱ID',
    `version_number` VARCHAR(20) NOT NULL COMMENT '版本号，如v1.0.0',
    `parent_version_id` BIGINT DEFAULT NULL COMMENT '父版本ID',
    `revision_notes` TEXT DEFAULT NULL COMMENT '修订说明',
    `is_draft` TINYINT NOT NULL DEFAULT 1 COMMENT '是否草稿',
    `total_pages` INT NOT NULL DEFAULT 0 COMMENT '总页数',
    `file_hash` VARCHAR(64) DEFAULT NULL COMMENT '文件哈希',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_score_id` (`score_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乐谱版本表';

CREATE TABLE IF NOT EXISTS `score_file` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version_id` BIGINT NOT NULL COMMENT '版本ID',
    `file_type` VARCHAR(20) NOT NULL COMMENT '文件类型：FULL_SCORE总谱/SECTION_PART分谱',
    `section_id` BIGINT DEFAULT NULL COMMENT '分谱所属声部ID（分谱时必填）',
    `file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_path` VARCHAR(500) NOT NULL COMMENT '存储路径',
    `file_size` BIGINT NOT NULL COMMENT '文件大小（字节）',
    `page_count` INT NOT NULL DEFAULT 0 COMMENT '页数',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_version_id` (`version_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乐谱文件表';

CREATE TABLE IF NOT EXISTS `rehearsal_schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '排练标题',
    `description` TEXT DEFAULT NULL COMMENT '排练说明',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `location` VARCHAR(200) DEFAULT NULL COMMENT '排练地点',
    `score_id` BIGINT DEFAULT NULL COMMENT '关联乐谱ID',
    `version_id` BIGINT DEFAULT NULL COMMENT '关联版本ID',
    `conductor_id` BIGINT NOT NULL COMMENT '指挥ID',
    `has_conflict` TINYINT NOT NULL DEFAULT 0 COMMENT '是否有冲突',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排练日程表';

CREATE TABLE IF NOT EXISTS `rehearsal_section` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `schedule_id` BIGINT NOT NULL COMMENT '排练日程ID',
    `section_id` BIGINT NOT NULL COMMENT '声部ID',
    `call_time` DATETIME DEFAULT NULL COMMENT '声部集合时间',
    `dismiss_time` DATETIME DEFAULT NULL COMMENT '声部解散时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_schedule_section` (`schedule_id`, `section_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排练声部关联表';

CREATE TABLE IF NOT EXISTS `schedule_conflict` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `schedule_id` BIGINT NOT NULL COMMENT '排练日程ID',
    `conflict_type` VARCHAR(50) NOT NULL COMMENT '冲突类型：SECTION_TIME声部时间/MEMBER_TIME成员时间',
    `section_id` BIGINT DEFAULT NULL COMMENT '冲突声部ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '冲突成员ID',
    `conflict_detail` TEXT DEFAULT NULL COMMENT '冲突详情',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_schedule_id` (`schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日程冲突记录表';

CREATE TABLE IF NOT EXISTS `annotation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version_id` BIGINT NOT NULL COMMENT '乐谱版本ID',
    `file_id` BIGINT NOT NULL COMMENT '乐谱文件ID',
    `page_number` INT NOT NULL COMMENT '页码',
    `x_position` FLOAT DEFAULT NULL COMMENT 'X坐标（比例0-1）',
    `y_position` FLOAT DEFAULT NULL COMMENT 'Y坐标（比例0-1）',
    `annotation_type` VARCHAR(20) NOT NULL COMMENT '批注类型：GLOBAL全局/PERSONAL个人',
    `content` TEXT NOT NULL COMMENT '批注内容',
    `color` VARCHAR(20) DEFAULT '#FFE066' COMMENT '标记颜色',
    `created_by` BIGINT NOT NULL COMMENT '创建人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_version_file` (`version_id`, `file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乐谱批注表';

INSERT INTO `section` (`name`, `category`, `description`) VALUES
('第一小提琴', 'STRINGS', '弦乐组第一小提琴声部'),
('第二小提琴', 'STRINGS', '弦乐组第二小提琴声部'),
('中提琴', 'STRINGS', '弦乐组中提琴声部'),
('大提琴', 'STRINGS', '弦乐组大提琴声部'),
('低音提琴', 'STRINGS', '弦乐组低音提琴声部'),
('竖琴', 'STRINGS', '弦乐组竖琴声部'),
('长笛', 'WOODWINDOW', '木管组长笛声部'),
('短笛', 'WOODWINDOW', '木管组短笛声部'),
('双簧管', 'WOODWINDOW', '木管组双簧管声部'),
('单簧管', 'WOODWINDOW', '木管组单簧管声部'),
('低音单簧管', 'WOODWINDOW', '木管组低音单簧管声部'),
('大管', 'WOODWINDOW', '木管组大管声部'),
('低音大管', 'WOODWINDOW', '木管组低音大管声部'),
('圆号', 'BRASS', '铜管组圆号声部'),
('小号', 'BRASS', '铜管组小号声部'),
('长号', 'BRASS', '铜管组长号声部'),
('低音长号', 'BRASS', '铜管组低音长号声部'),
('大号', 'BRASS', '铜管组大号声部'),
('定音鼓', 'PERCUSSION', '打击乐组定音鼓声部'),
('小军鼓', 'PERCUSSION', '打击乐组小军鼓声部'),
('大鼓', 'PERCUSSION', '打击乐组大鼓声部'),
('钹', 'PERCUSSION', '打击乐组钹声部'),
('三角铁', 'PERCUSSION', '打击乐组三角铁声部'),
('钢琴', 'OTHER', '钢琴/键盘乐器声部');

INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `section_id`, `email`, `phone`) VALUES
('conductor', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张指挥', 'CONDUCTOR', NULL, 'conductor@orchestra.com', '13800000001'),
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李管理', 'ADMIN', NULL, 'admin@orchestra.com', '13800000002'),
('violin1_1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '王第一', 'MUSICIAN', 1, 'violin1_1@orchestra.com', '13800000011'),
('violin1_2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '赵第二', 'MUSICIAN', 1, 'violin1_2@orchestra.com', '13800000012'),
('cello1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '钱大提', 'MUSICIAN', 4, 'cello1@orchestra.com', '13800000041'),
('trumpet1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '孙小号', 'MUSICIAN', 16, 'trumpet1@orchestra.com', '13800000161');
