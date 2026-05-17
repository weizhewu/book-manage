-- =============================================
-- 图书管理系统数据库初始化脚本
-- 数据库名：book_manage
-- 字符集：utf8mb4
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `book_manage` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `book_manage`;

-- =============================================
-- 1. 管理员表
-- =============================================
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='管理员表';

-- =============================================
-- 2. 用户表
-- =============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `gender` TINYINT DEFAULT NULL COMMENT '性别（0女 1男）',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用 1正常）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- =============================================
-- 3. 图书分类表
-- =============================================
DROP TABLE IF EXISTS `book_category`;
CREATE TABLE `book_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='图书分类表';

-- =============================================
-- 4. 图书表
-- =============================================
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `name` VARCHAR(100) NOT NULL COMMENT '书名',
  `author` VARCHAR(100) DEFAULT NULL COMMENT '作者',
  `publisher` VARCHAR(100) DEFAULT NULL COMMENT '出版社',
  `isbn` VARCHAR(20) DEFAULT NULL COMMENT 'ISBN编号',
  `cover` VARCHAR(255) DEFAULT NULL COMMENT '封面图片地址',
  `description` TEXT DEFAULT NULL COMMENT '图书简介',
  `total_count` INT NOT NULL DEFAULT 1 COMMENT '总数量',
  `available_count` INT NOT NULL DEFAULT 1 COMMENT '可借数量',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0下架 1可借阅）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_isbn` (`isbn`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='图书表';

-- =============================================
-- 5. 借阅记录表
-- =============================================
DROP TABLE IF EXISTS `borrow_record`;
CREATE TABLE `borrow_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `book_id` BIGINT NOT NULL COMMENT '图书ID',
  `borrow_time` DATETIME DEFAULT NULL COMMENT '借阅时间',
  `due_time` DATETIME DEFAULT NULL COMMENT '应还时间',
  `return_time` DATETIME DEFAULT NULL COMMENT '实际归还时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0待审核 1借阅中 2已归还 3已拒绝 4已逾期）',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_book_id` (`book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='借阅记录表';

-- =============================================
-- 6. 公告表
-- =============================================
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告内容',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0草稿 1已发布）',
  `admin_id` BIGINT NOT NULL COMMENT '发布管理员ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_admin_id` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公告表';

-- =============================================
-- 7. 操作日志表
-- =============================================
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '操作用户名',
  `role` VARCHAR(20) DEFAULT NULL COMMENT '用户角色',
  `operation` VARCHAR(200) DEFAULT NULL COMMENT '操作描述',
  `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
  `request_url` VARCHAR(255) DEFAULT NULL COMMENT '请求URL',
  `ip` VARCHAR(50) DEFAULT NULL COMMENT '请求IP',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';


-- =============================================
-- 插入默认数据
-- =============================================

-- ----- 默认管理员（密码使用MD5加密） -----
INSERT INTO `admin` (`username`, `password`, `nickname`, `phone`, `email`) VALUES
('admin', MD5('admin123'), '系统管理员', '13800000000', 'admin@bookmanage.com');

-- ----- 默认测试用户（密码使用MD5加密） -----
INSERT INTO `user` (`username`, `password`, `real_name`, `gender`, `phone`, `email`, `status`) VALUES
('user1', MD5('123456'), '张三', 1, '13800000001', 'user1@test.com', 1),
('user2', MD5('123456'), '李四', 0, '13800000002', 'user2@test.com', 1);

-- ----- 图书分类 -----
INSERT INTO `book_category` (`id`, `name`, `description`) VALUES
(1, '文学小说', '包含国内外经典文学作品、现代小说等'),
(2, '计算机科学', '涵盖编程语言、算法、数据库、网络等计算机相关书籍'),
(3, '历史传记', '历史著作、人物传记、回忆录等'),
(4, '自然科学', '物理、化学、生物、天文等自然科学类书籍'),
(5, '经济管理', '经济学、管理学、金融投资、市场营销等'),
(6, '哲学心理', '哲学思想、心理学、自我认知等');

-- ----- 示例图书 -----
-- 文学小说（分类1）
INSERT INTO `book` (`category_id`, `name`, `author`, `publisher`, `isbn`, `description`, `total_count`, `available_count`, `status`) VALUES
(1, '活着', '余华', '作家出版社', '9787506365437', '讲述了农村人福贵悲惨的人生遭遇，展现了一个人对苦难的承受能力和乐观态度。', 5, 5, 1),
(1, '百年孤独', '加西亚·马尔克斯', '南海出版公司', '9787544253994', '魔幻现实主义文学的代表作，描写了布恩迪亚家族七代人的传奇故事。', 3, 3, 1),
(1, '红楼梦', '曹雪芹', '人民文学出版社', '9787020002207', '中国古典四大名著之一，以贾宝玉和林黛玉的爱情悲剧为主线。', 4, 4, 1),

-- 计算机科学（分类2）
(2, '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '9787111544937', '从程序员的视角详细阐述计算机系统的本质概念，涵盖硬件与软件的交互。', 3, 3, 1),
(2, '算法导论', 'Thomas H. Cormen', '机械工业出版社', '9787111407010', '全面介绍了计算机算法的设计与分析方法，是算法领域的经典教材。', 2, 2, 1),
(2, 'Java核心技术 卷I', 'Cay S. Horstmann', '机械工业出版社', '9787111547426', 'Java程序设计经典教材，全面讲解Java语言的核心概念和编程技术。', 5, 5, 1),

-- 历史传记（分类3）
(3, '人类简史', '尤瓦尔·赫拉利', '中信出版社', '9787508660752', '从认知革命、农业革命到科学革命，讲述人类如何登上食物链顶端。', 4, 4, 1),
(3, '明朝那些事儿', '当年明月', '浙江人民出版社', '9787213041808', '以通俗有趣的笔法讲述明朝三百年间的历史故事。', 6, 6, 1),

-- 自然科学（分类4）
(4, '时间简史', '史蒂芬·霍金', '湖南科学技术出版社', '9787535732309', '探索宇宙本性的科普著作，介绍了宇宙大爆炸、黑洞等概念。', 3, 3, 1),
(4, '基因传', '悉达多·穆克吉', '中信出版社', '9787508682662', '讲述基因科学的发展历程，从孟德尔到基因编辑时代的故事。', 2, 2, 1),
(4, '从一到无穷大', '乔治·伽莫夫', '科学出版社', '9787030185228', '一本经典的科普读物，以生动的语言介绍了数学和物理学的基本概念。', 3, 3, 1),

-- 经济管理（分类5）
(5, '国富论', '亚当·斯密', '商务印书馆', '9787100014137', '西方经济学的奠基之作，系统阐述了自由市场经济理论。', 3, 3, 1),
(5, '穷查理宝典', '彼得·考夫曼', '中信出版社', '9787508663326', '收录了查理·芒格的人生智慧和投资哲学。', 2, 2, 1),

-- 哲学心理（分类6）
(6, '苏菲的世界', '乔斯坦·贾德', '作家出版社', '9787506394864', '以小说的形式讲述西方哲学史，是一本生动的哲学入门读物。', 4, 4, 1),
(6, '思考，快与慢', '丹尼尔·卡尼曼', '中信出版社', '9787508633558', '诺贝尔经济学奖得主的经典著作，揭示了人类思维的两个系统。', 3, 3, 1),
(6, '被讨厌的勇气', '岸见一郎', '机械工业出版社', '9787111495482', '以对话形式阐述阿德勒心理学的核心思想，探讨自由与幸福的真谛。', 5, 5, 1);

-- ----- 示例公告 -----
INSERT INTO `notice` (`title`, `content`, `status`, `admin_id`) VALUES
('图书管理系统正式上线通知', '各位读者，图书管理系统已正式上线运行，欢迎大家注册使用。系统支持在线查询图书、申请借阅、查看借阅记录等功能。如有问题请联系管理员。', 1, 1),
('关于调整图书借阅期限的通知', '为满足广大读者的阅读需求，经研究决定，自即日起将图书借阅期限由14天调整为30天。请大家按时归还图书，逾期将影响后续借阅。', 1, 1),
('五月新书上架通知', '本月新到图书已全部上架，涵盖文学、计算机、历史等多个类别，欢迎读者前来借阅。具体书目请在系统中查询。', 1, 1);
