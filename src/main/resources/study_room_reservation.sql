/*
SQLyog Ultimate v12.08 (32 bit)
MySQL - 8.0.43 : Database - study_room_reservation
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`study_room_reservation` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `study_room_reservation`;

/*Table structure for table `blacklist` */

DROP TABLE IF EXISTS `blacklist`;

CREATE TABLE `blacklist` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID（自增主键）',
  `user_id` bigint NOT NULL COMMENT '黑名单用户ID',
  `reason` varchar(200) DEFAULT NULL COMMENT '加入原因',
  `ban_start_time` datetime NOT NULL COMMENT '禁止开始时间',
  `ban_end_time` datetime DEFAULT NULL COMMENT '禁止结束时间（null表示永久禁止）',
  `operator_id` bigint NOT NULL COMMENT '操作管理员ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`) COMMENT '用户ID唯一（避免重复加入）',
  KEY `idx_ban_time` (`ban_start_time`,`ban_end_time`) COMMENT '禁止时间索引（判断是否在禁止期）',
  KEY `fk_blacklist_operator` (`operator_id`),
  CONSTRAINT `fk_blacklist_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_blacklist_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='黑名单表';

/*Data for the table `blacklist` */

/*Table structure for table `reservation` */

DROP TABLE IF EXISTS `reservation`;

CREATE TABLE `reservation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '预约ID（自增主键）',
  `user_id` bigint NOT NULL COMMENT '预约用户ID',
  `room_id` bigint NOT NULL COMMENT '预约自习室ID',
  `seat_id` bigint NOT NULL COMMENT '预约座位ID',
  `reserve_date` date NOT NULL COMMENT '预约日期（如：2025-12-01）',
  `start_time` time NOT NULL COMMENT '预约开始时间',
  `end_time` time NOT NULL COMMENT '预约结束时间',
  `reserve_status` tinyint NOT NULL COMMENT '预约状态：1-待签到，2-已签到，3-已取消，4-已完成，5-违约（未签到/超时）',
  `checkin_time` datetime DEFAULT NULL COMMENT '实际签到时间',
  `checkout_time` datetime DEFAULT NULL COMMENT '实际离开时间（暂离/结束）',
  `leave_status` tinyint DEFAULT '0' COMMENT '暂离状态：0-未暂离，1-暂离中',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`) COMMENT '用户ID索引',
  KEY `idx_room_date` (`room_id`,`reserve_date`) COMMENT '自习室+日期索引（查询预约情况）',
  KEY `idx_seat_date` (`seat_id`,`reserve_date`) COMMENT '座位+日期索引（防止重复预约）',
  KEY `idx_reserve_status` (`reserve_status`) COMMENT '预约状态索引',
  CONSTRAINT `fk_reserve_room` FOREIGN KEY (`room_id`) REFERENCES `study_room` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_reserve_seat` FOREIGN KEY (`seat_id`) REFERENCES `seat` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_reserve_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约表';

/*Data for the table `reservation` */

/*Table structure for table `reservation_rule` */

DROP TABLE IF EXISTS `reservation_rule`;

CREATE TABLE `reservation_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规则ID（自增主键）',
  `rule_name` varchar(50) NOT NULL COMMENT '规则名称（如：每日预约上限）',
  `rule_key` varchar(30) NOT NULL COMMENT '规则标识（如：daily_limit）',
  `rule_value` varchar(50) NOT NULL COMMENT '规则值（如：2-每日最多预约2次）',
  `remark` varchar(200) DEFAULT NULL COMMENT '规则说明',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rule_key` (`rule_key`) COMMENT '规则标识唯一'
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约规则表';

/*Data for the table `reservation_rule` */

insert  into `reservation_rule`(`id`,`rule_name`,`rule_key`,`rule_value`,`remark`,`update_time`) values (1,'每日预约上限','daily_limit','2','学生每日最多预约2次','2025-12-17 11:01:02'),(2,'单次预约最长时长','single_max_hour','4','单次预约不超过4小时','2025-12-17 11:01:02'),(3,'签到宽限时间（分钟）','checkin_grace_minute','5','预约开始前5分钟内签到有效','2025-12-17 11:01:02'),(4,'暂离最长时长（分钟）','leave_max_minute','30','暂离不超过30分钟，否则视为违约','2025-12-17 11:01:02');

/*Table structure for table `seat` */

DROP TABLE IF EXISTS `seat`;

CREATE TABLE `seat` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '座位ID（自增主键）',
  `room_id` bigint NOT NULL COMMENT '关联自习室ID',
  `seat_no` varchar(10) NOT NULL COMMENT '座位编号（如：A01、B12）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '座位状态：1-可用，0-损坏/不可用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_seat` (`room_id`,`seat_no`) COMMENT '同一自习室座位编号唯一',
  KEY `idx_room_id` (`room_id`) COMMENT '自习室ID索引',
  CONSTRAINT `fk_seat_room` FOREIGN KEY (`room_id`) REFERENCES `study_room` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=61 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='座位表';

/*Data for the table `seat` */

insert  into `seat`(`id`,`room_id`,`seat_no`,`status`,`create_time`,`update_time`) values (1,1,'A01',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(2,1,'A02',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(3,1,'A03',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(4,1,'A04',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(5,1,'A05',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(6,1,'A06',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(7,1,'A07',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(8,1,'A08',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(9,1,'A09',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(10,1,'A10',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(11,1,'A11',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(12,1,'A12',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(13,1,'A13',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(14,1,'A14',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(15,1,'A15',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(16,1,'A16',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(17,1,'A17',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(18,1,'A18',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(19,1,'A19',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(20,1,'A20',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(21,1,'A21',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(22,1,'A22',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(23,1,'A23',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(24,1,'A24',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(25,1,'A25',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(26,1,'A26',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(27,1,'A27',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(28,1,'A28',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(29,1,'A29',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(30,1,'A30',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(31,1,'A31',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(32,1,'A32',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(33,1,'A33',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(34,1,'A34',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(35,1,'A35',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(36,1,'A36',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(37,1,'A37',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(38,1,'A38',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(39,1,'A39',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(40,1,'A40',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(41,1,'A41',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(42,1,'A42',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(43,1,'A43',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(44,1,'A44',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(45,1,'A45',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(46,1,'A46',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(47,1,'A47',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(48,1,'A48',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(49,1,'A49',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(50,1,'A50',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(51,1,'A51',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(52,1,'A52',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(53,1,'A53',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(54,1,'A54',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(55,1,'A55',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(56,1,'A56',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(57,1,'A57',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(58,1,'A58',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(59,1,'A59',1,'2025-12-17 11:01:02','2025-12-17 11:01:02'),(60,1,'A60',1,'2025-12-17 11:01:02','2025-12-17 11:01:02');

/*Table structure for table `study_room` */

DROP TABLE IF EXISTS `study_room`;

CREATE TABLE `study_room` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自习室ID（自增主键）',
  `room_name` varchar(50) NOT NULL COMMENT '自习室名称（如：图书馆3楼A区）',
  `location` varchar(100) NOT NULL COMMENT '位置',
  `total_seats` int NOT NULL COMMENT '总座位数',
  `open_time` time NOT NULL COMMENT '开放时间（如：08:00）',
  `close_time` time NOT NULL COMMENT '关闭时间（如：22:00）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-开放，0-关闭（维护中）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注（如：禁止饮食）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_name` (`room_name`) COMMENT '自习室名称唯一',
  KEY `idx_status` (`status`) COMMENT '状态索引'
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='自习室表';

/*Data for the table `study_room` */

insert  into `study_room`(`id`,`room_name`,`location`,`total_seats`,`open_time`,`close_time`,`status`,`remark`,`create_time`,`update_time`) values (1,'图书馆3楼A区','图书馆3楼东侧',60,'08:00:00','22:00:00',1,'靠窗座位优先预约','2025-12-17 11:01:02','2025-12-17 11:01:02');

/*Table structure for table `sys_user` */

DROP TABLE IF EXISTS `sys_user`;

CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID（自增主键）',
  `user_no` varchar(20) NOT NULL COMMENT '用户编号（学生用学号，管理员用工号）',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '加密后的密码（默认123456，Spring Security加密）',
  `role` tinyint NOT NULL COMMENT '角色：1-学生，2-管理员',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-正常，0-禁用（黑名单用户）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_no` (`user_no`) COMMENT '用户编号唯一',
  KEY `idx_role` (`role`) COMMENT '角色索引'
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

/*Data for the table `sys_user` */

insert  into `sys_user`(`id`,`user_no`,`username`,`password`,`role`,`phone`,`email`,`status`,`create_time`,`update_time`) values (1,'admin','系统管理员','$2a$10$2BoA5hTXQRzxnt9f.zwnuOeqva/rANQS7mprvPWhQdpkBBNZYCgsG',2,NULL,NULL,1,'2025-12-17 11:01:02','2025-12-22 18:10:33'),(2,'student01','测试学生','$2a$10$zL9RAYAndq38cuHvXhCzl.ztVTxYPA2u.KFxbPnccXvL.SCNbcKAS',1,NULL,NULL,1,'2025-12-19 16:57:03','2025-12-22 18:12:20');

/*Table structure for table `violation_record` */

DROP TABLE IF EXISTS `violation_record`;

CREATE TABLE `violation_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID（自增主键）',
  `user_id` bigint NOT NULL COMMENT '违规用户ID',
  `reservation_id` bigint DEFAULT NULL COMMENT '关联预约ID（无预约违规则为null）',
  `violation_type` tinyint NOT NULL COMMENT '违规类型：1-未签到，2-超时占用，3-恶意占座',
  `violation_desc` varchar(200) DEFAULT NULL COMMENT '违规描述',
  `violation_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '违规时间',
  `processing_status` tinyint NOT NULL DEFAULT '1' COMMENT '处理状态：1-未处理，2-已处理（加入黑名单）',
  `operator_id` bigint DEFAULT NULL COMMENT '处理管理员ID',
  `update_time` datetime DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`) COMMENT '用户ID索引',
  KEY `idx_violation_type` (`violation_type`) COMMENT '违规类型索引',
  KEY `fk_violation_reserve` (`reservation_id`),
  CONSTRAINT `fk_violation_reserve` FOREIGN KEY (`reservation_id`) REFERENCES `reservation` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_violation_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='违规记录表';

/*Data for the table `violation_record` */

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
