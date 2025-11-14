-- 聊天室数据库初始化脚本
-- 使用MySQL数据库

-- 创建数据库
CREATE DATABASE IF NOT EXISTS chatroom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE chatroom;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（唯一）',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    last_login DATETIME DEFAULT NULL COMMENT '最后登录时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 聊天记录表（可选，用于历史消息）
CREATE TABLE IF NOT EXISTS chat_history (
    id INT PRIMARY KEY AUTO_INCREMENT,
    sender VARCHAR(50) NOT NULL COMMENT '发送者',
    receiver VARCHAR(50) NOT NULL COMMENT '接收者（ALL表示群发）',
    message TEXT NOT NULL COMMENT '消息内容',
    send_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    INDEX idx_sender (sender),
    INDEX idx_receiver (receiver),
    INDEX idx_time (send_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天历史记录表';

-- 插入测试数据
INSERT INTO users (username, password) VALUES
('admin', '123456'),
('test1', '123456'),
('test2', '123456');

-- 查询验证
SELECT * FROM users;
