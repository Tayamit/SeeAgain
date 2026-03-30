USE see_again;

-- =====================================================
-- See Again 论坛系统 - 完整数据库初始化脚本
-- 包含用户、问答、社区分类等完整数据
-- =====================================================

-- -----------------------------------------------------
-- 1. 用户表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `name` varchar(50) NOT NULL COMMENT '昵称',
  `username` varchar(30) NOT NULL COMMENT '用户名(唯一)',
  `password` varchar(100) NOT NULL COMMENT '密码(MD5加密)',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `mail` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `openid` varchar(100) DEFAULT NULL COMMENT '微信OpenID',
  `profile` varchar(500) DEFAULT NULL COMMENT '个人简介',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_mail` (`mail`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -----------------------------------------------------
-- 2. 分类表
-- -----------------------------------------------------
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

-- -----------------------------------------------------
-- 3. 问题表
-- -----------------------------------------------------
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
  KEY `idx_likes` (`likes`),
  CONSTRAINT `fk_question_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_question_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`category_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问题表';

-- -----------------------------------------------------
-- 4. 回答表
-- -----------------------------------------------------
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
  KEY `idx_likes` (`likes`),
  CONSTRAINT `fk_answer_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`question_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_answer_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回答表';

-- -----------------------------------------------------
-- 5. 问题收藏表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `question_collect`;
CREATE TABLE `question_collect` (
  `collect_id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `question_id` bigint NOT NULL COMMENT '问题ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`collect_id`),
  UNIQUE KEY `uk_user_question` (`user_id`, `question_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_question_id` (`question_id`),
  CONSTRAINT `fk_collect_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_collect_question` FOREIGN KEY (`question_id`) REFERENCES `question` (`question_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问题收藏表';

-- -----------------------------------------------------
-- 7. 问题点赞表
-- -----------------------------------------------------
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

-- -----------------------------------------------------
-- 6. 管理员表
-- -----------------------------------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `admin_id` int NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `username` varchar(30) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码(MD5)',
  `permission_level` int DEFAULT NULL COMMENT '权限等级:1=超级管理员,2=普通管理员',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_user` int DEFAULT NULL COMMENT '创建者ID',
  `update_user` int DEFAULT NULL COMMENT '更新者ID',
  PRIMARY KEY (`admin_id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- -----------------------------------------------------
-- 7. 地点表（保留但前端已不使用）
-- -----------------------------------------------------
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

-- -----------------------------------------------------
-- 8. 地点评价表
-- -----------------------------------------------------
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

-- =====================================================
-- 初始数据
-- =====================================================

-- 插入测试用户（密码均为：test，MD5: 098f6bcd4621d373cade4e832627b4f6）
INSERT INTO `user` (`name`, `username`, `password`, `avatar`, `mail`, `profile`) VALUES
('测试用户', 'test', '098f6bcd4621d373cade4e832627b4f6', NULL, 'test@example.com', '我是测试用户，欢迎交流！'),
('张小明', 'zhangxm', '098f6bcd4621d373cade4e832627b4f6', NULL, 'zhang@example.com', '热爱盲文学习，希望帮助更多人'),
('李晓华', 'lixh', '098f6bcd4621d373cade4e832627b4f6', NULL, 'li@example.com', '无障碍设施探访者'),
('王志强', 'wangzq', '098f6bcd4621d373cade4e832627b4f6', NULL, 'wang@example.com', '盲文教师，10年教学经验'),
('陈美玲', 'chenml', '098f6bcd4621d373cade4e832627b4f6', NULL, 'chen@example.com', '科技助盲爱好者');

-- 插入分类数据
INSERT INTO `category` (`name`, `description`, `icon`, `sort_order`) VALUES
('综合推荐', '综合推荐内容', 'Monitor', 1),
('盲文技术问答', '盲文相关技术问题讨论', 'QuestionFilled', 2),
('生活闲聊', '日常生活交流分享', 'Coffee', 3),
('资源分享', '有用资源分享', 'ChatLineSquare', 4),
('活动赛事', '线上线下活动赛事信息', 'Trophy', 5);

-- 插入示例问题
INSERT INTO `question` (`title`, `content`, `author_id`, `category_id`, `tags`, `views`, `likes`, `answers`, `is_solved`, `create_time`) VALUES
('如何使用读屏软件浏览网页？', '<p>我是一名视障人士，最近刚开始学习使用电脑。听说读屏软件可以帮助我浏览网页，但我不知道如何开始。请问有没有好心人可以教教我？</p><p>我主要想了解：</p><ol><li>读屏软件有哪些推荐？</li><li>如何安装和设置？</li><li>有什么入门教程吗？</li></ol>', 2, 2, '["读屏软件","无障碍","新手入门"]', 120, 5, 3, 1, '2024-01-15 10:30:00'),

('北京有哪些无障碍设施完善的公园？', '<p>下个月我想和家人去公园野餐，但担心有些公园的无障碍设施不够完善。请问大家有没有推荐的公园？最好是：</p><ul><li>有盲道</li><li>有无障碍卫生间</li><li>轮椅可以方便通行</li></ul><p>我在朝阳区这边，最好不要太远。谢谢大家！</p>', 3, 1, '["无障碍公园","北京","轮椅出行"]', 230, 8, 2, 0, '2024-01-14 14:20:00'),

('盲文学习有什么好的入门方法？', '<p>我是一名盲校的教师，最近在教一些零基础的学生学习盲文。感觉传统的教学方法比较枯燥，学生们兴趣不高。</p><p>请问各位老师有什么好的教学方法和资源推荐吗？有没有什么有趣的练习方式可以分享？</p>', 4, 2, '["盲文教学","教学方法","教育资源"]', 450, 12, 5, 1, '2024-01-13 09:15:00'),

('推荐一些适合视障人士的手机APP', '<p>大家好！我想给大家推荐一些我平时常用的、对视障人士比较友好的手机APP，同时也想听听大家有什么好的推荐。</p><p>我先抛砖引玉：</p><ul><li><strong>支付宝</strong> - 无障碍做得很好，支付功能都能用</li><li><strong>微信</strong> - 基本无障碍，语音输入很方便</li><li><strong>得到</strong> - 听书APP，内容丰富</li></ul>', 5, 4, '["APP推荐","手机软件","无障碍"]', 680, 15, 7, 1, '2024-01-12 16:45:00'),

('有没有上海的盲文爱好者可以线下交流？', '<p>我是上海的一名视障者，最近在学习盲文，感觉一个人学习有点孤单。想找一些同好者一起交流学习心得。</p><p>不知道有没有上海的群或者线下活动可以参加？或者我们可以组织一个小型的读书会？</p>', 1, 3, '["上海","线下交流","盲文学习"]', 95, 3, 1, 0, '2024-01-11 20:00:00'),

('汉语盲文和英语盲文有什么区别？', '<p>我之前学过一点英语盲文（布莱叶盲文），现在想学习汉语盲文。请问两者有什么区别？我需要注意什么？</p><p>特别是点位规则方面，有什么不同的地方吗？</p>', 2, 2, '["汉语盲文","英语盲文","盲文规则"]', 180, 6, 2, 0, '2024-01-10 11:30:00');

-- 插入示例回答
INSERT INTO `answer` (`question_id`, `author_id`, `content`, `likes`, `is_accepted`, `create_time`) VALUES
-- 问题1的回答
(1, 4, '<p>你好！我来回答你的问题。</p><p><strong>1. 读屏软件推荐</strong></p><ul><li><strong>Windows系统</strong>：推荐使用NVDA（免费开源）或JAWS（商业软件）</li><li><strong>Mac系统</strong>：内置的VoiceOver就很不错，完全免费</li><li><strong>手机</strong>：iOS的VoiceOver和Android的TalkBack</li></ul><p><strong>2. 安装设置</strong></p><p>以NVDA为例，你可以去官网下载安装包，安装过程很简单。安装完成后，按Ctrl+Alt+N启动读屏。</p><p><strong>3. 入门教程</strong></p><p>推荐你看看这个系列视频：[教程链接]，讲得很详细，适合新手。</p><p>有什么不懂的可以继续问我！</p>', 15, 1, '2024-01-15 11:00:00'),
(1, 5, '<p>补充一下，如果你用的是手机，iOS的VoiceOver真的很好用！手势操作学会之后就很方便了。</p><p>推荐先从单指操作开始练习：</p><ul><li>单击：朗读当前内容</li><li>向左/右滑动：切换到上一个/下一个元素</li><li>双击：激活当前元素</li></ul>', 8, 0, '2024-01-15 12:30:00'),
(1, 2, '<p>谢谢楼上两位的回复！我已经开始尝试使用NVDA了，感觉确实很实用！</p>', 2, 0, '2024-01-15 14:00:00'),

-- 问题3的回答
(3, 2, '<p>作为过来人，我分享一下我的学习经验：</p><p><strong>1. 从基础开始</strong></p><p>先让学生熟悉6个点位的位置，可以用触觉卡片练习。建议用透明塑料片制作，方便清洁和重复使用。</p><p><strong>2. 趣味练习</strong></p><p>推荐使用「点显器配合电脑」的方式，学生可以自己练习，错了也有即时反馈。</p><p><strong>3. 推荐资源</strong></p><ul><li>《盲文基础教程》- 中国盲文出版社</li><li>「中国盲文图书馆」网站，有很多免费资源</li></ul>', 12, 1, '2024-01-13 10:30:00'),
(3, 1, '<p>我儿子今年8岁，也在学盲文。我们用的是一款叫「盲文小助手」的手机APP，里面有很多小游戏，孩子很喜欢。</p><p>另外，建议可以组织一些盲文拼写比赛，能提高学习积极性。</p>', 5, 0, '2024-01-13 15:45:00'),

-- 问题4的回答
(4, 3, '<p>我也来推荐几个我常用的：</p><ul><li><strong>高德地图</strong> - 无障碍导航很实用，可以设置避开台阶</li><li><strong>喜马拉雅</strong> - 听书听相声很方便</li><li><strong>滴滴出行</strong> - 打车无障碍做得不错</li></ul>', 10, 0, '2024-01-12 18:00:00'),

-- 问题6的回答
(6, 4, '<p>这个问题很好！汉语盲文和英语盲文确实有一些区别：</p><p><strong>1. 点位数量</strong></p><p>英语盲文用完整的6点，而汉语盲文很多情况下可以用4点来表示（声母）。</p><p><strong>2. 拼写规则</strong></p><p>英语是逐字母拼写，而汉语盲文是拼音方案，需要先转换成拼音再拼写。</p><p><strong>3. 特殊规则</strong></p><p>汉语盲文有「标调」规则，需要用第6点表示声调。</p><p>建议先学习汉语拼音，再学习盲文点位规则，会更容易理解。</p>', 8, 0, '2024-01-10 14:00:00');

-- 更新问题的回答数量和采纳答案
UPDATE `question` SET `answers` = 3 WHERE `question_id` = 1;
UPDATE `question` SET `accepted_answer_id` = 1 WHERE `question_id` = 1;
UPDATE `question` SET `answers` = 2 WHERE `question_id` = 3;
UPDATE `question` SET `accepted_answer_id` = (SELECT `answer_id` FROM `answer` WHERE `question_id` = 3 AND `is_accepted` = 1 LIMIT 1) WHERE `question_id` = 3;
UPDATE `question` SET `answers` = 2 WHERE `question_id` = 4;
UPDATE `question` SET `accepted_answer_id` = (SELECT `answer_id` FROM `answer` WHERE `question_id` = 4 AND `is_accepted` = 1 LIMIT 1) WHERE `question_id` = 4;

-- 插入管理员数据
INSERT INTO `admin` (`name`, `username`, `password`, `permission_level`) VALUES
('超级管理员', 'admin', '098f6bcd4621d373cade4e832627b4f6', 1),
('普通管理员', 'manager', '098f6bcd4621d373cade4e832627b4f6', 2);

-- 插入示例地点数据（保留但不推荐使用）
INSERT INTO `place` (`name`, `address`, `city`, `latitude`, `longitude`, `image`, `tags`, `score`, `has_ramp`, `has_braille`, `has_voice_navigation`, `has_accessible_restroom`, `has_sign_language`) VALUES
('朝阳区图书馆', '北京市朝阳区广渠路66号', 'beijing', 39.9042, 116.4074, 'https://images.unsplash.com/photo-1521587760476-6c12a4b040da?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["听书区","盲文阅览室"]', 4.9, 1, 1, 0, 1, 0),
('奥林匹克森林公园', '北京市朝阳区科荟路33号', 'beijing', 40.0136, 116.3897, 'https://images.unsplash.com/photo-1496070242169-b672c576566b?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["塑胶跑道","语音导航"]', 4.5, 1, 0, 1, 0, 0),
('星巴克(手语店)', '北京市西城区西单大悦城', 'beijing', 39.9075, 116.3730, 'https://images.unsplash.com/photo-1509042239860-f550ce710b93?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["手语服务","无障碍洗手间"]', 5.0, 1, 1, 0, 1, 1),
('地铁10号线-海淀黄庄', '海淀区知春路', 'beijing', 39.9847, 116.3059, 'https://images.unsplash.com/photo-1516724562728-afc824a36e84?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60', '["升降梯","语音报站"]', 3.2, 1, 0, 1, 0, 0);

-- 插入地点评价
INSERT INTO `place_review` (`place_id`, `user_id`, `score`, `content`) VALUES
(1, 1, 5, '图书馆的无障碍设施非常完善，工作人员也很热心。强烈推荐！'),
(1, 2, 5, '盲文书籍很多，但是希望能多一些有声读物。'),
(2, 3, 4, '公园很大，轮椅通行没问题。但是语音导航有时候不准。'),
(3, 5, 5, '手语服务太棒了！店员都会手语，沟通无障碍。');

-- 更新地点评分
UPDATE `place` SET `review_count` = 2 WHERE `place_id` = 1;
UPDATE `place` SET `review_count` = 1 WHERE `place_id` = 2;
UPDATE `place` SET `review_count` = 1 WHERE `place_id` = 3;

-- =====================================================
-- 9. 图片上传记录表（用于图像转盲文功能）
-- =====================================================
DROP TABLE IF EXISTS `image_upload`;
CREATE TABLE `image_upload` (
  `upload_id` bigint NOT NULL AUTO_INCREMENT COMMENT '上传记录ID',
  `original_filename` varchar(255) NOT NULL COMMENT '原始文件名',
  `stored_filename` varchar(255) NOT NULL COMMENT '存储文件名（唯一，防止重名冲突）',
  `file_path` varchar(500) NOT NULL COMMENT '文件存储路径',
  `result_image_path` varchar(500) DEFAULT NULL COMMENT '结果图片路径（盲文图片）',
  `result_text` text DEFAULT NULL COMMENT '普通文本识别结果',
  `result_braille` text DEFAULT NULL COMMENT '盲文识别结果',
  `user_id` bigint DEFAULT NULL COMMENT '上传用户ID（可选）',
  `status` tinyint DEFAULT 1 COMMENT '处理状态：0处理中，1处理成功，2处理失败',
  `error_message` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`upload_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_stored_filename` (`stored_filename`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图片上传记录表';

-- =====================================================
-- 初始化完成
-- =====================================================

-- 验证数据
SELECT '=== 用户数据 ===' as '';
SELECT user_id, name, username, mail FROM user;

SELECT '=== 分类数据 ===' as '';
SELECT category_id, name, description FROM category;

SELECT '=== 问题数据 ===' as '';
SELECT q.question_id, q.title, u.name as author, c.name as category, q.answers, q.is_solved 
FROM question q 
LEFT JOIN user u ON q.author_id = u.user_id 
LEFT JOIN category c ON q.category_id = c.category_id;

SELECT '=== 回答数据 ===' as '';
SELECT a.answer_id, a.question_id, u.name as author, a.likes, a.is_accepted 
FROM answer a 
LEFT JOIN user u ON a.author_id = u.user_id;

SELECT '=== 统计信息 ===' as '';
SELECT 
  (SELECT COUNT(*) FROM user) as user_count,
  (SELECT COUNT(*) FROM question) as question_count,
  (SELECT COUNT(*) FROM answer) as answer_count,
  (SELECT COUNT(*) FROM category) as category_count;
