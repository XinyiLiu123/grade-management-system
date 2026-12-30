-- =============================================================
-- 大学成绩管理系统 数据库建表脚本
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4
-- 说明：为便于课程设计演示与数据维护，表间采用逻辑外键（索引 + 业务校验），
--       未建立物理外键约束，避免批量导入与删除时的级联限制。
-- =============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS `grade_manage`;
CREATE DATABASE `grade_manage` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `grade_manage`;

-- -------------------------------------------------------------
-- 1. 用户表：统一登录账号，role 区分管理员/教师/学生
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`        VARCHAR(50)  NOT NULL COMMENT '登录账号（管理员自定义/教师工号/学生学号）',
  `password`        VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
  `role`            VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN-管理员 TEACHER-教师 STUDENT-学生',
  `real_name`       VARCHAR(50)  NOT NULL COMMENT '姓名',
  `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
  `last_login_time` DATETIME     NULL COMMENT '最近登录时间',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- -------------------------------------------------------------
-- 2. 学院表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `college`;
CREATE TABLE `college` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `college_no`  VARCHAR(20) NOT NULL COMMENT '学院编号',
  `name`        VARCHAR(50) NOT NULL COMMENT '学院名称',
  `dean`        VARCHAR(30) NULL COMMENT '院长',
  `phone`       VARCHAR(20) NULL COMMENT '办公电话',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_college_no` (`college_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学院表';

-- -------------------------------------------------------------
-- 3. 专业表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `major`;
CREATE TABLE `major` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `college_id`  BIGINT      NOT NULL COMMENT '所属学院ID',
  `major_no`    VARCHAR(20) NOT NULL COMMENT '专业编号',
  `name`        VARCHAR(50) NOT NULL COMMENT '专业名称',
  `degree`      VARCHAR(20) NOT NULL DEFAULT '工学学士' COMMENT '授予学位',
  `duration`    TINYINT     NOT NULL DEFAULT 4 COMMENT '学制（年）',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_major_no` (`major_no`),
  KEY `idx_college` (`college_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

-- -------------------------------------------------------------
-- 4. 行政班级表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `clazz`;
CREATE TABLE `clazz` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `major_id`    BIGINT      NOT NULL COMMENT '所属专业ID',
  `class_no`    VARCHAR(30) NOT NULL COMMENT '班级编号',
  `name`        VARCHAR(50) NOT NULL COMMENT '班级名称',
  `grade`       SMALLINT    NOT NULL COMMENT '年级（入学年份）',
  `counselor`   VARCHAR(30) NULL COMMENT '辅导员',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_class_no` (`class_no`),
  KEY `idx_major` (`major_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行政班级表';

-- -------------------------------------------------------------
-- 5. 学生表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT      NOT NULL COMMENT '关联用户ID',
  `student_no`  VARCHAR(20) NOT NULL COMMENT '学号',
  `name`        VARCHAR(50) NOT NULL COMMENT '姓名',
  `gender`      CHAR(2)     NOT NULL DEFAULT '男' COMMENT '性别',
  `class_id`    BIGINT      NOT NULL COMMENT '所属班级ID',
  `enroll_year` SMALLINT    NOT NULL COMMENT '入学年份',
  `phone`       VARCHAR(20) NULL COMMENT '联系电话',
  `email`       VARCHAR(60) NULL COMMENT '邮箱',
  `status`      VARCHAR(10) NOT NULL DEFAULT '在读' COMMENT '学籍状态：在读/休学/毕业',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_no` (`student_no`),
  UNIQUE KEY `uk_student_user` (`user_id`),
  KEY `idx_class` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- -------------------------------------------------------------
-- 6. 教师表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT      NOT NULL COMMENT '关联用户ID',
  `teacher_no`  VARCHAR(20) NOT NULL COMMENT '工号',
  `name`        VARCHAR(50) NOT NULL COMMENT '姓名',
  `gender`      CHAR(2)     NOT NULL DEFAULT '男' COMMENT '性别',
  `college_id`  BIGINT      NOT NULL COMMENT '所属学院ID',
  `title`       VARCHAR(20) NOT NULL DEFAULT '讲师' COMMENT '职称：教授/副教授/讲师/助教',
  `phone`       VARCHAR(20) NULL COMMENT '联系电话',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_no` (`teacher_no`),
  UNIQUE KEY `uk_teacher_user` (`user_id`),
  KEY `idx_college` (`college_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师信息表';

-- -------------------------------------------------------------
-- 7. 课程表（课程库，与具体开课学期无关）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `course_no`   VARCHAR(20)  NOT NULL COMMENT '课程编号',
  `name`        VARCHAR(60)  NOT NULL COMMENT '课程名称',
  `credit`      DECIMAL(3,1) NOT NULL COMMENT '学分',
  `hours`       SMALLINT     NOT NULL COMMENT '总学时',
  `course_type` VARCHAR(10)  NOT NULL DEFAULT '必修' COMMENT '课程性质：必修/选修/公选',
  `college_id`  BIGINT       NOT NULL COMMENT '开课学院ID',
  `description` VARCHAR(200) NULL COMMENT '课程简介',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_no` (`course_no`),
  KEY `idx_college` (`college_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- -------------------------------------------------------------
-- 8. 学期表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `semester`;
CREATE TABLE `semester` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(30) NOT NULL COMMENT '学期名称，如 2026-2027学年第一学期',
  `start_date`  DATE        NOT NULL COMMENT '开始日期',
  `end_date`    DATE        NOT NULL COMMENT '结束日期',
  `is_current`  TINYINT     NOT NULL DEFAULT 0 COMMENT '是否当前学期：1-是 0-否',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_semester_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表';

-- -------------------------------------------------------------
-- 9. 教学班表（某学期由某教师为某行政班开设某门课程）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `teaching_class`;
CREATE TABLE `teaching_class` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `class_code`  VARCHAR(30) NOT NULL COMMENT '教学班代码',
  `course_id`   BIGINT      NOT NULL COMMENT '课程ID',
  `teacher_id`  BIGINT      NOT NULL COMMENT '任课教师ID',
  `semester_id` BIGINT      NOT NULL COMMENT '学期ID',
  `class_id`    BIGINT      NOT NULL COMMENT '授课行政班ID',
  `capacity`    SMALLINT    NOT NULL DEFAULT 60 COMMENT '容量',
  `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：0-未开课 1-进行中 2-已结课',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_class_code` (`class_code`),
  KEY `idx_course` (`course_id`),
  KEY `idx_teacher` (`teacher_id`),
  KEY `idx_semester` (`semester_id`),
  KEY `idx_class` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学班（开课）表';

-- -------------------------------------------------------------
-- 10. 成绩表（教学班名单 + 成绩，创建教学班时自动生成待录入记录）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `score`;
CREATE TABLE `score` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id`       BIGINT       NOT NULL COMMENT '学生ID',
  `teaching_class_id` BIGINT      NOT NULL COMMENT '教学班ID',
  `usual_score`      DECIMAL(5,1) NULL COMMENT '平时成绩（百分制）',
  `exam_score`       DECIMAL(5,1) NULL COMMENT '期末成绩（百分制）',
  `total_score`      DECIMAL(5,1) NULL COMMENT '总评成绩 = 平时*30% + 期末*70%',
  `grade_point`      DECIMAL(3,2) NULL COMMENT '绩点 = (总评-50)/10，总评<60 记 0',
  `status`           TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-待录入 1-已提交 2-已发布 3-已退回',
  `submit_time`      DATETIME     NULL COMMENT '提交时间',
  `publish_time`     DATETIME     NULL COMMENT '发布时间',
  `remark`           VARCHAR(200) NULL COMMENT '备注（缓考、作弊、重修等）',
  `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_tc` (`student_id`, `teaching_class_id`),
  KEY `idx_tc` (`teaching_class_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生成绩表';

-- -------------------------------------------------------------
-- 11. 操作日志表（记录关键业务操作，便于审计）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT       NULL COMMENT '操作人ID',
  `username`    VARCHAR(50)  NULL COMMENT '操作人账号',
  `role`        VARCHAR(20)  NULL COMMENT '操作人角色',
  `operation`   VARCHAR(100) NOT NULL COMMENT '操作描述',
  `method`      VARCHAR(200) NULL COMMENT '请求方法与路径',
  `ip`          VARCHAR(50)  NULL COMMENT '客户端IP',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

SET FOREIGN_KEY_CHECKS = 1;
