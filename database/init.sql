-- 会议预约管理系统 数据库初始化脚本
-- 注意: 建表顺序必须先建被外键引用的表 (meeting_room, sys_user), 再建引用表 (meeting_reservation)

-- 强制连接使用 utf8mb4, 避免容器内 mysql 客户端按 latin1 解码导致中文乱码
SET NAMES utf8mb4;

-- Table structure for table `meeting_room`
DROP TABLE IF EXISTS `meeting_room`;
CREATE TABLE `meeting_room` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会议室ID',
  `room_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会议室名称',
  `location` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会议室位置',
  `capacity` int(11) NOT NULL COMMENT '容量',
  `equipment` text COLLATE utf8mb4_unicode_ci COMMENT '设备描述',
  `status` int(11) DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会议室表';

-- Table structure for table `sys_user`
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `real_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '真实姓名',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `user_type` int(11) DEFAULT '0' COMMENT '用户类型：0-普通用户，1-管理员',
  `status` int(11) DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- Table structure for table `meeting_reservation`
DROP TABLE IF EXISTS `meeting_reservation`;
CREATE TABLE `meeting_reservation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `room_id` bigint(20) NOT NULL COMMENT '会议室ID',
  `user_id` bigint(20) NOT NULL COMMENT '预约用户ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会议主题',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '会议描述',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `attendee_count` int(11) DEFAULT '1' COMMENT '参会人数',
  `status` int(11) DEFAULT '0' COMMENT '状态：0-待审核，1-已通过，2-已拒绝，3-已取消',
  `audit_remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '审核备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `room_id` (`room_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `meeting_reservation_ibfk_1` FOREIGN KEY (`room_id`) REFERENCES `meeting_room` (`id`),
  CONSTRAINT `meeting_reservation_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约表';

-- Data for table `meeting_room`
INSERT INTO `meeting_room` VALUES (1, '会议室A', '1楼101室', 10, '投影仪、白板、音响设备', 1, '2025-09-06 15:30:30.0', '2025-09-06 15:30:30.0', 0);
INSERT INTO `meeting_room` VALUES (2, '会议室B', '2楼201室', 20, '投影仪、白板、音响设备、视频会议设备', 1, '2025-09-06 15:30:30.0', '2025-09-06 15:30:30.0', 0);
INSERT INTO `meeting_room` VALUES (3, '会议室C', '3楼301室', 30, '投影仪、白板、音响设备、视频会议设备、同声传译设备', 1, '2025-09-06 15:30:30.0', '2025-09-06 15:30:30.0', 0);
INSERT INTO `meeting_room` VALUES (4, '小会议室', '1楼102室', 6, '投影仪、白板', 1, '2025-09-06 15:30:30.0', '2025-09-06 15:30:30.0', 0);
INSERT INTO `meeting_room` VALUES (5, '大会议室', '2楼202室', 50, '投影仪、白板、音响设备、视频会议设备、同声传译设备、LED显示屏', 1, '2025-09-06 15:30:30.0', '2025-09-06 15:30:30.0', 0);
INSERT INTO `meeting_room` VALUES (6, '测试1', '1', 10, '测试1', 1, '2025-09-06 15:52:59.0', '2025-09-06 15:52:59.0', 0);

-- Data for table `sys_user`
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$VRcUnqzN7XuTS3SDtMxIZubfQw52oakGzVhYcInOkzJP.ItLQ7kFa', '系统管理员', NULL, NULL, 1, 1, '2025-09-06 15:30:30.0', '2025-09-06 15:30:30.0', 0);
INSERT INTO `sys_user` VALUES (2, 'user', '$2a$10$lVyAYdxDnkAjQeDUTyZJrOMRhhBedBXvn/5mJk2Xc2s6WaBhFMqYi', 'user', 'user@qq.com', '15915311111', 0, 1, '2025-09-06 15:56:42.0', '2025-09-06 15:56:42.0', 0);

-- Data for table `meeting_reservation`
INSERT INTO `meeting_reservation` VALUES (1, 6, 2, 'user', 'user', '2025-09-05 16:00:00.0', '2025-09-05 16:00:00.0', 4, 1, '', '2025-09-06 15:57:17.0', '2025-09-06 15:57:17.0', 0);
INSERT INTO `meeting_reservation` VALUES (2, 2, 2, 'user', 'user', '2025-09-15 16:00:00.0', '2025-09-17 16:00:00.0', 3, 0, NULL, '2025-09-06 16:00:23.0', '2025-09-06 16:00:23.0', 0);

-- 修改会议室表，添加图片字段
ALTER TABLE `meeting_room` ADD COLUMN `image_url` VARCHAR(500) NULL COMMENT '会议室图片路径' AFTER `equipment`;
