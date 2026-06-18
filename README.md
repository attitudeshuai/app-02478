# 计算机类图书网站后端

## How to Run

```bash
# 使用 Docker Compose 一键启动
docker-compose up --build -d

# 查看日志（等待服务完全启动）
docker-compose logs -f backend

# ⚠️ 重要：执行测试前请确保服务已完全启动
# 通常需要等待 10 秒

# 一键测试所有功能
docker exec bookstore-backend /app/test_api.sh

# 停止服务
docker-compose down
```

启动后访问：
- API服务：http://localhost:8080
- Swagger文档：http://localhost:8080/swagger-ui.html

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| backend | 8080 | Spring Boot 后端API |
| mysql | 3306 | MySQL 8.0 数据库 |

## 测试账号

| 角色 | 用户名 | 密码 | 权限范围 |
|------|--------|------|----------|
| 管理员 | admin | admin123 | 后台管理（用户/图书/订单） |
| 普通用户 | user | user123 | 购物车、订单、地址 |
| 游客 | visitor | visitor123 | 图书浏览 |

## 题目内容

一、后端开发提示词（面向 AI Agent） 
核心指令 
请基于以下需求，使用指定技术栈开发计算机类图书网站的后端系统，严格遵循三层架构、接口规范和安全控制要求，结合提供的 MySQL 数据表结构完成全功能开发。 
1. 项目基础信息 
项目名称：计算机类图书网站后端 
开发目标：实现前后端分离架构的图书网站后端，支撑用户端（游客 / 普通用户）、管理端（管理员）的所有核心功能，完成身份认证、图书管理、购物车、订单、用户管理等模块的接口开发。 
开发人员信息：班级软工 232，学号 202315270216，姓名肖志民（仅用于文档标注）。 
2. 技术栈强制要求 
框架：Spring Boot 3.x 
安全认证：Spring Security + JWT（基于角色的访问控制） 
数据库操作：Mybatis Plus + Mybatis Plus Join（禁止原生 JDBC/Mybatis，除非扩展功能） 
数据库：MySQL 8.x（需适配提供的 7 张数据表结构） 
接口文档：Swagger（自动生成接口文档，支持在线调试） 
架构：严格遵循三层架构（Controller/Service/Mapper），项目包结构参考：com.bookstore.controller/service/mapper/entity/config/utils 等。 
3. 数据库设计（已提供，需基于此开发） 
系统包含 7 张核心表：sys_user（用户表）、book_category（图书分类表）、book_info（图书信息表）、user_address（用户地址表）、shopping_cart（购物车表）、order_info（订单表）、order_item（订单项表），具体表结构如下（附 SQL）： 
sql 
-- 1. 用户表 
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

-- 2. 图书分类表 
CREATE TABLE `book_category` ( 
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID', 
`category_name` VARCHAR(50) NOT NULL COMMENT '分类名称', 
`create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', 
PRIMARY KEY (`id`), 
UNIQUE KEY `uk_category_name` (`category_name`) 
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表'; 

-- 3. 图书表 
CREATE TABLE `book_info` ( 
`id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图书ID', 
`book_name` VARCHAR(100) NOT NULL COMMENT '图书名称', 
`category_id` BIGINT NOT NULL COMMENT '分类ID', 
`author` VARCHAR(50) DEFAULT '' COMMENT '作者', 
`price` DECIMAL(10,2) NOT NULL COMMENT '图书价格', 
`stock` INT DEFAULT 0 COMMENT '库存数量', 
`description` TEXT COMMENT '图书简介', 
`status` TINYINT DEFAULT 1 COMMENT '状态：1-上架，0-下架', 
`cover_url` VARCHAR(255) DEFAULT '' COMMENT '封面图片URL', 
`create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', 
`update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间', 
PRIMARY KEY (`id`), 
KEY `idx_category_id` (`category_id`), 
KEY `idx_book_name` (`book_name`), 
CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `book_category` (`id`) 
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书信息表'; 

-- 4. 用户地址表 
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

-- 5. 购物车表 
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

-- 6. 订单表 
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

-- 7. 订单项表 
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

4. 核心功能模块要求 
（1）安全认证模块（Spring Security + JWT） 
实现基于 JWT 的身份认证：登录成功生成 JWT 令牌，前端请求时在 Header 中携带 token，后端拦截验证； 
角色权限控制： 
游客（ROLE_VISITOR）：仅可访问图书浏览、图书详情接口； 
普通用户（ROLE_USER）：可访问购物车、订单、地址相关接口； 
管理员（ROLE_ADMIN）：仅可访问后台管理接口（用户 / 图书 / 订单管理）； 
密码加密：使用 BCrypt 加密用户密码，注册 / 登录时完成加密 / 验证； 
统一响应格式：所有

## 项目介绍

计算机类图书网站后端系统，基于 Spring Boot 3.x 开发。

**功能模块：**
- 认证模块：登录、注册、用户信息
- 图书模块：列表、详情、分类、搜索
- 购物车模块：增删改查
- 订单模块：创建、支付、查询
- 地址模块：收货地址管理
- 管理模块：用户/图书/分类/订单后台管理

**技术特点：**
- 三层架构（Controller → Service → Mapper）
- JWT 身份认证 + RBAC 权限控制
- MyBatis Plus Join 实现关联查询
- 全局异常处理 + AOP 日志
- Docker 跨平台部署（ARM64/AMD64）

**架构支持：**
- 支持 Apple Silicon (M1/M2/M3)
- 支持 Intel/AMD x86_64
