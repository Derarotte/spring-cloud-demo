-- 创建数据库
CREATE DATABASE IF NOT EXISTS microservices DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE microservices;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(20) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  email VARCHAR(50),
  phone VARCHAR(20),
  nickname VARCHAR(30),
  avatar VARCHAR(200),
  status INT DEFAULT 1 COMMENT '状态:0禁用,1启用',
  created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted INT DEFAULT 0 COMMENT '逻辑删除:0未删除,1已删除',
  INDEX idx_username (username),
  INDEX idx_email (email),
  INDEX idx_status (status),
  INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  order_no VARCHAR(50) NOT NULL UNIQUE,
  product_name VARCHAR(100) NOT NULL,
  product_price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  status INT DEFAULT 0 COMMENT '状态:0待支付,1已支付,2已发货,3已完成,4已取消',
  remark VARCHAR(200),
  created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted INT DEFAULT 0 COMMENT '逻辑删除:0未删除,1已删除',
  INDEX idx_user_id (user_id),
  INDEX idx_order_no (order_no),
  INDEX idx_status (status),
  INDEX idx_created_time (created_time),
  INDEX idx_deleted (deleted),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 插入测试数据
INSERT INTO users (id, username, password, email, phone, nickname, status) VALUES 
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIFi', 'admin@example.com', '13800138000', '管理员', 1),
(2, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIFi', 'user1@example.com', '13800138001', '用户1', 1),
(3, 'user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIFi', 'user2@example.com', '13800138002', '用户2', 1);

INSERT INTO orders (id, user_id, order_no, product_name, product_price, quantity, total_amount, status) VALUES 
(1, 2, 'ORD202312010001', 'iPhone 15', 6999.00, 1, 6999.00, 1),
(2, 2, 'ORD202312010002', 'MacBook Pro', 15999.00, 1, 15999.00, 2),
(3, 3, 'ORD202312010003', 'iPad Air', 4799.00, 2, 9598.00, 3);