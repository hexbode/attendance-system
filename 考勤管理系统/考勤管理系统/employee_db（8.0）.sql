/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80012
 Source Host           : localhost:3306
 Source Schema         : employee_db

 Target Server Type    : MySQL
 Target Server Version : 80012
 File Encoding         : 65001

 Date: 25/11/2026 11:07:55
*/

CREATE DATABASE IF NOT EXISTS `employee_db` ;
USE `employee_db`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for attendance
-- ----------------------------
DROP TABLE IF EXISTS `attendance`;
CREATE TABLE `attendance`  (
  `att_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '考勤主键',
  `emp_id` int(11) NOT NULL COMMENT '职工ID',
  `att_date` date NOT NULL COMMENT '考勤日期',
  `clock_in_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `clock_out_time` datetime NULL DEFAULT NULL COMMENT '签退时间',
  `att_status` tinyint(4) NOT NULL COMMENT '考勤状态：0正常，1迟到，2早退，3旷工',
  `att_desc` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '考勤备注',
  `record_id` bigint(20) NULL DEFAULT NULL COMMENT '链上记录ID（与合约 uploadAttendance 的 recordId 对应）',
  `record_hash` varchar(66) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '链上存储的记录哈希(bytes32 的 0x hex)',
  `tx_hash` varchar(66) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '上链交易哈希',
  `block_number` bigint(20) NULL DEFAULT NULL COMMENT '落账区块号',
  `chain_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '上链状态：0未上链 1上链成功 2上链失败',
  `chain_time` datetime NULL DEFAULT NULL COMMENT '上链时间',
  PRIMARY KEY (`att_id`) USING BTREE,
  INDEX `idx_emp`(`emp_id` ASC) USING BTREE,
  INDEX `idx_tx_hash`(`tx_hash` ASC) USING BTREE,
  INDEX `idx_chain_status`(`chain_status` ASC) USING BTREE,
  CONSTRAINT `fk_att_emp` FOREIGN KEY (`emp_id`) REFERENCES `employee` (`emp_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '考勤表（含上链存证信息）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of attendance
-- ----------------------------
INSERT INTO `attendance` VALUES (1, 2, '2026-11-05', '2026-11-05 08:30:26', NULL, 0, '', NULL, NULL, NULL, NULL, 2, '2026-11-05 12:35:15');
INSERT INTO `attendance` VALUES (4, 2, '2026-11-05', '2026-11-05 08:30:26', NULL, 0, '', NULL, NULL, NULL, NULL, 2, '2026-11-05 12:40:16');
INSERT INTO `attendance` VALUES (5, 2, '2026-11-05', '2026-11-05 08:30:26', NULL, 0, '', NULL, NULL, NULL, NULL, 2, '2026-11-05 12:40:27');
INSERT INTO `attendance` VALUES (6, 2, '2026-11-05', '2026-11-05 08:30:26', NULL, 0, '', 6, '0xea97e076e7a39776aca729bad250fc8b295cd40803903dd75cc8911ff56a42b5', NULL, NULL, 1, '2026-11-05 12:45:03');
INSERT INTO `attendance` VALUES (7, 2, '2026-11-04', '2026-11-05 13:06:38', NULL, 1, '', 7, '0xe4dcc36622c9761bc2bf082611bc15aff8bd2eef46f79a3b4c4411477e69627d', NULL, NULL, 1, '2026-11-05 13:06:46');
INSERT INTO `attendance` VALUES (8, 2, '2026-11-03', '2026-11-03 13:10:27', NULL, 0, '', 8, '0x97dda88921338284866043674fb8bebef2938d7f6b3469d20e183305b841dc67', NULL, NULL, 1, '2026-11-05 13:10:36');
INSERT INTO `attendance` VALUES (9, 2, '2026-11-06', '2026-11-06 00:00:00', '2026-11-06 00:00:00', 0, '', NULL, NULL, NULL, NULL, 2, '2026-11-05 13:44:57');
INSERT INTO `attendance` VALUES (10, 2, '2026-11-01', '2026-11-01 08:00:00', '2026-11-01 18:00:00', 0, '正常', NULL, NULL, NULL, NULL, 2, '2026-11-05 14:55:19');
INSERT INTO `attendance` VALUES (11, 2, '2026-11-07', '2026-11-07 00:00:00', NULL, 0, '', NULL, NULL, NULL, NULL, 2, '2026-11-05 15:22:46');
INSERT INTO `attendance` VALUES (12, 2, '2026-11-09', '2026-11-09 12:00:00', '2026-11-09 20:11:00', 1, '', NULL, NULL, NULL, NULL, 2, '2026-11-05 15:50:42');
INSERT INTO `attendance` VALUES (13, 2, '2026-11-10', '2026-11-10 02:00:00', NULL, 0, '', NULL, NULL, NULL, NULL, 0, NULL);
INSERT INTO `attendance` VALUES (14, 2, '2026-11-11', '2026-11-11 02:00:00', '2026-11-11 22:03:00', 0, '', 14, '0xba48bd1bf5f63f1cbd171212321e5cb916216564a951155a55e428b44af1eba2', '0x812f6044e1ccf097dbcbabb12c655ef78ea690b6b17eb8565c5759f747dee059', 25, 1, '2026-11-05 16:00:27');
INSERT INTO `attendance` VALUES (15, 2, '2026-11-12', '2026-11-12 11:00:00', '2026-11-12 18:03:00', 1, '', 15, '0x724669acd668c7fa8d30e3e7bb5859911df24bea5b7b40267522d14246e53122', '0x190398f837bd4c30fcf006c5b844c1d6fa7fd245b27c92e06f51bc13599ebfba', 26, 1, '2026-11-06 15:29:43');
INSERT INTO `attendance` VALUES (16, 3, '2026-11-16', '2026-11-16 08:03:00', '2026-11-16 12:01:03', 2, 'test', 16, '0xe921da8eca943a7391bc2906415ba9122517530dd4b156fbc955a264d9bc2745', '0xaaa14c0d5c228e69bbb0aa23fe1e48adf466ca737454e7fc8d7d325386d8899d', 27, 1, '2026-11-16 14:17:54');
INSERT INTO `attendance` VALUES (17, 2, '2026-11-16', '2026-11-16 09:15:15', NULL, 1, '', 17, '0x673563bf432adbb5f8b9d2fba555694c778f22b2e0f399da19bb2bc6387381a0', '0xdb2c277aeb2598a5ff2936ec48b9f7eb5c4c333605d81ae2901c1993991c6361', 28, 1, '2026-11-16 15:52:06');
INSERT INTO `attendance` VALUES (18, 1, '2026-11-16', '2026-11-16 00:00:00', '2026-11-16 23:00:00', 0, '', 18, '0x4d76af7f6ad5e133a9a58dca0992a0dfeff750117c7f6721bce66269a23189d4', '0x15f61bbfb19eb0969cdbdaa732bd5f2175dcf89c87ea23012ce0da6c04b2fa46', 29, 1, '2026-11-16 15:57:29');
INSERT INTO `attendance` VALUES (19, 2, '2026-11-19', '2026-11-19 00:00:02', '2026-11-19 00:00:00', 0, '', 19, '0x97bd93f6b35e3129ecd639fc5bdda76cefc8096028d460219db741ff505792ff', '0x7304d4b48404d8a743a0589ed34668530320cbea31badf461061dfbb03d1f1f9', 33, 1, '2026-11-19 11:02:59');

-- ----------------------------
-- Table structure for department
-- ----------------------------
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department`  (
  `dept_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '部门主键',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '部门名称',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '部门备注',
  PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of department
-- ----------------------------
INSERT INTO `department` VALUES (1, '市场管理部', NULL);
INSERT INTO `department` VALUES (2, '研发部', '负责研发工作');
INSERT INTO `department` VALUES (3, '人事部', '负责人事调动');
INSERT INTO `department` VALUES (4, '销售部', '负责客户销售');
INSERT INTO `department` VALUES (5, '后勤部', '');

-- ----------------------------
-- Table structure for employee
-- ----------------------------
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee`  (
  `emp_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '职工主键',
  `emp_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '工号',
  `emp_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `sex` tinyint(4) NULL DEFAULT NULL COMMENT '性别 1男 2女',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `dept_id` int(11) NOT NULL COMMENT '所属部门ID',
  `entry_date` date NULL DEFAULT NULL COMMENT '入职日期',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `chain_addr` varchar(66) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职工区块链地址（可选：员工自行上链时用）',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`emp_id`) USING BTREE,
  UNIQUE INDEX `uk_emp_no`(`emp_no` ASC) USING BTREE,
  INDEX `idx_dept`(`dept_id` ASC) USING BTREE,
  CONSTRAINT `fk_emp_dept` FOREIGN KEY (`dept_id`) REFERENCES `department` (`dept_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '职工表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of employee
-- ----------------------------
INSERT INTO `employee` VALUES (1, '2026001', 'admin', 1, '13506669893', 1, '2026-11-05', NULL, NULL, NULL);
INSERT INTO `employee` VALUES (2, '2026002', '张三', 1, '13500001111', 2, '2026-11-05', '', '', NULL);
INSERT INTO `employee` VALUES (3, '2026003', 'tom', 1, '13500002222', 3, '2026-11-16', '', '', NULL);
INSERT INTO `employee` VALUES (4, '2026004', 'jack', 2, '123', 4, '2026-11-25', 'test', NULL, NULL);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '系统用户ID',
  `emp_no` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '关联职工ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录密码',
  `role` tinyint(4) NULL DEFAULT NULL COMMENT '角色 1管理员 2普通员工',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `uk_emp`(`emp_no` ASC) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  CONSTRAINT `sys_user_ibfk_1` FOREIGN KEY (`emp_no`) REFERENCES `employee` (`emp_no`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统登录用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, '2026001', 'admin', '123456', 1);
INSERT INTO `sys_user` VALUES (2, '2026002', 'zhangsan', '123456', 2);
INSERT INTO `sys_user` VALUES (3, '2026003', 'tom', '123456', 2);

SET FOREIGN_KEY_CHECKS = 1;
