USE see_again;

-- 分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `category_id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `description` varchar(200) DEFAULT NULL COMMENT '分类描述',
  `icon` varchar(100) DEFAULT NULL COMMENT '图标名称',
  `sort_order` int DEFAULT 0 COMMENT '排序顺序',
  `status` tinyint DEFAULT 1 COMMENT '状态：1启用，0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`category_id`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 问题表（简化版）
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question` (
  `question_id` bigint NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `title` varchar(200) NOT NULL COMMENT '问题标题',
  `content` text NOT NULL COMMENT '问题内容',
  `author_id` bigint NOT NULL COMMENT '作者ID',
  `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  `tags` varchar(500) DEFAULT NULL COMMENT '标签，JSON格式存储',
  `views` int DEFAULT 0 COMMENT '浏览量',
  `likes` int DEFAULT 0 COMMENT '点赞数',
  `answers` int DEFAULT 0 COMMENT '回答数',
  `is_solved` tinyint DEFAULT 0 COMMENT '是否已解决：0未解决，1已解决',
  `accepted_answer_id` bigint DEFAULT NULL COMMENT '采纳的回答ID',
  `status` tinyint DEFAULT 1 COMMENT '状态：1正常，0删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`question_id`),
  KEY `idx_author_id` (`author_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_is_solved` (`is_solved`),
  CONSTRAINT `fk_question_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_question_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`category_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问题表';

-- 回答表（简化版）
DROP TABLE IF EXISTS `answer`;
CREATE TABLE `answer` (
  `answer_id` bigint NOT NULL AUTO_INCREMENT COMMENT '回答ID',
  `question_id` bigint NOT NULL COMMENT '问题ID',
  `author_id` bigint NOT NULL COMMENT '作者ID',
  `content` text NOT NULL COMMENT '回答内容',
  `likes` int DEFAULT 0 COMMENT '点赞数',
  `is_accepted` tinyint DEFAULT 0 COMMENT '是否被采纳：0未采纳，1已采纳',
  `status` tinyint DEFAULT 1 COMMENT '状态：1正常，0删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`answer_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_author_id` (`author_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_answer_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`question_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_answer_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回答表';

-- 问题收藏表
DROP TABLE IF EXISTS `question_collect`;
CREATE TABLE `question_collect` (
  `collect_id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `question_id` bigint NOT NULL COMMENT '问题ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`collect_id`),
  UNIQUE KEY `uk_user_question` (`user_id`, `question_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问题收藏表';

-- 问题点赞表
DROP TABLE IF EXISTS `question_like`;
CREATE TABLE `question_like` (
  `like_id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `question_id` bigint NOT NULL COMMENT '问题ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`like_id`),
  UNIQUE KEY `uk_user_question` (`user_id`, `question_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问题点赞表';

-- 注意：移除了外键约束以避免级联删除问题

-- 地点表（新增）
DROP TABLE IF EXISTS `place`;
CREATE TABLE `place` (
  `place_id` bigint NOT NULL AUTO_INCREMENT COMMENT '地点ID',
  `name` varchar(100) NOT NULL COMMENT '地点名称',
  `address` varchar(200) NOT NULL COMMENT '详细地址',
  `city` varchar(50) NOT NULL COMMENT '所在城市',
  `latitude` decimal(10,8) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(11,8) DEFAULT NULL COMMENT '经度',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `image` varchar(255) DEFAULT NULL COMMENT '地点图片URL',
  `description` text COMMENT '地点描述',
  `tags` varchar(500) DEFAULT NULL COMMENT '标签，JSON格式存储',
  `score` decimal(3,1) DEFAULT 0.0 COMMENT '评分（0.0-5.0）',
  `review_count` int DEFAULT 0 COMMENT '评价数量',
  
  -- 无障碍设施字段
  `has_ramp` tinyint DEFAULT 0 COMMENT '是否有无障碍通道：0无，1有',
  `has_braille` tinyint DEFAULT 0 COMMENT '是否有盲文标识：0无，1有',
  `has_elevator` tinyint DEFAULT 0 COMMENT '是否有升降梯：0无，1有',
  `has_voice_navigation` tinyint DEFAULT 0 COMMENT '是否有语音导航：0无，1有',
  `has_accessible_restroom` tinyint DEFAULT 0 COMMENT '是否有无障碍洗手间：0无，1有',
  `has_sign_language` tinyint DEFAULT 0 COMMENT '是否提供手语服务：0无，1有',
  
  `status` tinyint DEFAULT 1 COMMENT '状态：1正常，0删除',
  `created_by` bigint DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`place_id`),
  KEY `idx_city` (`city`),
  KEY `idx_location` (`latitude`, `longitude`),
  KEY `idx_score` (`score`),
  KEY `idx_created_by` (`created_by`),
  CONSTRAINT `fk_place_creator` FOREIGN KEY (`created_by`) REFERENCES `user` (`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='无障碍地点表';

-- 地点评价表
DROP TABLE IF EXISTS `place_review`;
CREATE TABLE `place_review` (
  `review_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `place_id` bigint NOT NULL COMMENT '地点ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `score` tinyint NOT NULL COMMENT '评分（1-5）',
  `content` text COMMENT '评价内容',
  `images` varchar(1000) DEFAULT NULL COMMENT '评价图片，JSON格式存储URL数组',
  `status` tinyint DEFAULT 1 COMMENT '状态：1正常，0删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`review_id`),
  KEY `idx_place_id` (`place_id`),
  KEY `idx_user_id` (`user_id`),
  CONSTRAINT `fk_review_place` FOREIGN KEY (`place_id`) REFERENCES `place` (`place_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地点评价表';

-- 插入初始分类数据
INSERT INTO `category` (`name`, `description`, `icon`, `sort_order`) VALUES
('综合推荐', '综合推荐内容', 'Monitor', 1),
('盲文技术问答', '盲文相关技术问题讨论', 'QuestionFilled', 2),
('生活闲聊', '日常生活交流分享', 'Coffee', 3),
('资源分享', '有用资源分享', 'ChatLineSquare', 4),
('活动赛事', '线上线下活动赛事信息', 'Trophy', 5);

-- 插入示例地点数据
INSERT INTO `place` (`name`, `address`, `city`, `latitude`, `longitude`, `image`, `tags`, `score`, `has_ramp`, `has_braille`, `has_voice_navigation`, `has_accessible_restroom`, `has_sign_language`) VALUES
('朝阳区图书馆', '北京市朝阳区广渠路66号', 'beijing', 39.9042, 116.4074, 'https://images.unsplash.com/photo-1521587760476-6c12a4b040da?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["听书区","盲文阅览室"]', 4.9, 1, 1, 0, 1, 0),
('奥林匹克森林公园', '北京市朝阳区科荟路33号', 'beijing', 40.0136, 116.3897, 'https://images.unsplash.com/photo-1496070242169-b672c576566b?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["塑胶跑道","语音导航"]', 4.5, 1, 0, 1, 0, 0),
('星巴克(手语店)', '北京市西城区西单大悦城', 'beijing', 39.9075, 116.3730, 'https://images.unsplash.com/photo-1509042239860-f550ce710b93?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["手语服务","无障碍洗手间"]', 5.0, 1, 1, 0, 1, 1),
('地铁10号线-海淀黄庄', '海淀区知春路', 'beijing', 39.9847, 116.3059, 'https://images.unsplash.com/photo-1516724562728-afc824a36e84?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["升降梯","语音报站"]', 3.2, 1, 0, 1, 0, 0);
