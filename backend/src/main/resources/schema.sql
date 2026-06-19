-- ============================================================
-- 计算机类图书网站数据库初始化脚本
-- 开发人员：班级软工232，学号202315270216，姓名肖志民
-- ============================================================

CREATE DATABASE IF NOT EXISTS bookstore DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bookstore;

-- 删除已存在的表（按外键依赖顺序）
DROP TABLE IF EXISTS `order_item`;
DROP TABLE IF EXISTS `order_info`;
DROP TABLE IF EXISTS `user_favorite`;
DROP TABLE IF EXISTS `shopping_cart`;
DROP TABLE IF EXISTS `user_address`;
DROP TABLE IF EXISTS `book_info`;
DROP TABLE IF EXISTS `book_category`;
DROP TABLE IF EXISTS `sys_user`;

-- ============================================================
-- 1. 用户表
-- ============================================================
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '加密密码（BCrypt）',
    `role` VARCHAR(20) NOT NULL COMMENT '角色：ROLE_VISITOR/ROLE_USER/ROLE_ADMIN',
    `status` TINYINT DEFAULT 1 COMMENT '账号状态：1-启用，0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- ============================================================
-- 2. 图书分类表
-- ============================================================
CREATE TABLE `book_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表';

-- ============================================================
-- 3. 图书信息表
-- ============================================================
CREATE TABLE `book_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图书ID',
    `book_name` VARCHAR(100) NOT NULL COMMENT '图书名称',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `author` VARCHAR(50) DEFAULT '' COMMENT '作者',
    `price` DECIMAL(10,2) NOT NULL COMMENT '图书价格',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `stock_warning` INT DEFAULT 10 COMMENT '库存预警阈值',
    `description` TEXT COMMENT '图书简介',
    `status` TINYINT DEFAULT 1 COMMENT '上架状态：1-上架，0-下架',
    `cover_url` VARCHAR(255) DEFAULT '' COMMENT '封面图片URL',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_book_name` (`book_name`),
    CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `book_category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书信息表';

-- ============================================================
-- 4. 用户地址表
-- ============================================================
CREATE TABLE `user_address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `recipient` VARCHAR(20) NOT NULL COMMENT '收件人姓名',
    `phone` VARCHAR(11) NOT NULL COMMENT '联系电话',
    `address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址：1-是，0-否',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- ============================================================
-- 5. 购物车表
-- ============================================================
CREATE TABLE `shopping_cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `quantity` INT DEFAULT 1 COMMENT '图书数量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_book` (`user_id`, `book_id`),
    KEY `idx_book_id` (`book_id`),
    CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_cart_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ============================================================
-- 6. 订单表
-- ============================================================
CREATE TABLE `order_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `address_id` BIGINT NOT NULL COMMENT '地址ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `pay_status` TINYINT DEFAULT 0 COMMENT '支付状态：0-未支付，1-已支付',
    `order_status` VARCHAR(20) DEFAULT '待发货' COMMENT '订单状态：待发货/已发货/已完成',
    `pay_time` DATETIME COMMENT '支付时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_pay_status` (`pay_status`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`),
    CONSTRAINT `fk_order_address` FOREIGN KEY (`address_id`) REFERENCES `user_address` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================================
-- 7. 订单项表
-- ============================================================
CREATE TABLE `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `book_name` VARCHAR(100) NOT NULL COMMENT '图书名称（冗余）',
    `price` DECIMAL(10,2) NOT NULL COMMENT '购买单价',
    `quantity` INT NOT NULL COMMENT '购买数量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    CONSTRAINT `fk_item_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_item_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项明细表';

-- ============================================================
-- 8. 用户收藏表
-- ============================================================
CREATE TABLE `user_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_book` (`user_id`, `book_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_book_id` (`book_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_favorite_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- ============================================================
-- 初始化测试数据
-- 注意：测试用户由 DataInitializer 在应用启动时自动创建
-- ============================================================

-- 图书分类
INSERT INTO `book_category` (`category_name`) VALUES
('编程语言'),
('数据库'),
('操作系统'),
('网络技术'),
('人工智能'),
('软件工程');

-- 图书数据
INSERT INTO `book_info` (`book_name`, `category_id`, `author`, `price`, `stock`, `stock_warning`, `description`, `status`, `cover_url`) VALUES
('Java核心技术 卷I', 1, 'Cay S. Horstmann', 119.00, 100, 10, 'Java领域最有影响力和价值的著作之一', 1, ''),
('深入理解Java虚拟机', 1, '周志明', 129.00, 80, 10, '全面讲解JVM的经典著作', 1, ''),
('Python编程：从入门到实践', 1, 'Eric Matthes', 89.00, 150, 10, 'Python入门经典教程', 1, ''),
('MySQL必知必会', 2, 'Ben Forta', 59.00, 200, 10, 'MySQL入门首选', 1, ''),
('高性能MySQL', 2, 'Baron Schwartz', 128.00, 60, 10, 'MySQL性能优化权威指南', 1, ''),
('鸟哥的Linux私房菜', 3, '鸟哥', 118.00, 90, 10, 'Linux入门经典', 1, ''),
('TCP/IP详解 卷1', 4, 'W.Richard Stevens', 99.00, 70, 10, '网络协议经典著作', 1, ''),
('深度学习', 5, 'Ian Goodfellow', 168.00, 50, 10, '深度学习领域奠基性经典', 1, ''),
('代码整洁之道', 6, 'Robert C. Martin', 69.00, 120, 10, '编写整洁代码的艺术', 1, ''),
('设计模式', 6, 'GoF', 89.00, 85, 10, '软件设计模式经典', 1, '');
