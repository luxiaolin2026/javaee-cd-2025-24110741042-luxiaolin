-- =====================================================
-- 班级学生成绩管理系统 数据库初始化脚本
-- 技术栈：Struts2 + JSP + JDBC + MySQL 8.0
-- 使用方法：mysql -uroot -p < db/init.sql
-- =====================================================

DROP DATABASE IF EXISTS grade_management;
CREATE DATABASE grade_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE grade_management;

-- 1. 教师表
CREATE TABLE teacher (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    teacher_no  VARCHAR(20)  NOT NULL UNIQUE   COMMENT '工号（登录账号）',
    name        VARCHAR(50)  NOT NULL          COMMENT '姓名',
    password    VARCHAR(64)  NOT NULL          COMMENT '密码',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '教师表';

-- 2. 学生表
CREATE TABLE student (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    student_no  VARCHAR(20)  NOT NULL UNIQUE   COMMENT '学号（登录账号）',
    name        VARCHAR(50)  NOT NULL          COMMENT '姓名',
    gender      VARCHAR(2)   DEFAULT '男'      COMMENT '性别',
    class_name  VARCHAR(50)  NOT NULL          COMMENT '班级',
    password    VARCHAR(64)  NOT NULL          COMMENT '密码',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '学生表';

-- 3. 课程表
CREATE TABLE course (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    course_name VARCHAR(100) NOT NULL UNIQUE   COMMENT '课程名称',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '课程表';

-- 4. 成绩表（学生与课程的关联表，联合唯一防止重复录入）
CREATE TABLE score (
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    student_id  INT          NOT NULL          COMMENT '学生ID',
    course_id   INT          NOT NULL          COMMENT '课程ID',
    teacher_id  INT          NULL              COMMENT '录入教师ID',
    score       DECIMAL(5,1) NOT NULL          COMMENT '分数（0-100）',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_score_course  FOREIGN KEY (course_id)  REFERENCES course(id),
    CONSTRAINT fk_score_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id),
    CONSTRAINT uk_student_course UNIQUE (student_id, course_id)
) COMMENT '成绩表';

-- =====================================================
-- 测试数据
-- =====================================================

-- 教师：工号 T001 ~ T003，密码 123456
INSERT INTO teacher (teacher_no, name, password) VALUES
('T001', '王老师', '123456'),
('T002', '李老师', '123456'),
('T003', '张老师', '123456');

-- 课程
INSERT INTO course (course_name) VALUES
('JavaEE 程序设计'),
('数据结构'),
('数据库原理');

-- 学生：学号 S2026001 ~ S2026010，密码 123456
INSERT INTO student (student_no, name, gender, class_name, password) VALUES
('S2026001', '张三', '男', '软件2601', '123456'),
('S2026002', '李四', '男', '软件2601', '123456'),
('S2026003', '王五', '女', '软件2601', '123456'),
('S2026004', '赵六', '男', '软件2601', '123456'),
('S2026005', '钱七', '女', '软件2601', '123456'),
('S2026006', '孙八', '男', '软件2601', '123456'),
('S2026007', '周九', '女', '软件2602', '123456'),
('S2026008', '吴十', '男', '软件2602', '123456'),
('S2026009', '郑一', '女', '软件2602', '123456'),
('S2026010', '王二', '男', '软件2602', '123456');

-- JavaEE 程序设计成绩（10 人全部录入，8 人及格）
INSERT INTO score (student_id, course_id, teacher_id, score) VALUES
(1, 1, 1, 88.5),
(2, 1, 1, 92.0),
(3, 1, 1, 76.5),
(4, 1, 1, 59.0),
(5, 1, 1, 85.0),
(6, 1, 1, 64.0),
(7, 1, 1, 90.0),
(8, 1, 1, 47.5),
(9, 1, 1, 73.0),
(10, 1, 1, 81.5);

-- 数据结构成绩（10 人全部录入，9 人及格）
INSERT INTO score (student_id, course_id, teacher_id, score) VALUES
(1, 2, 1, 79.0),
(2, 2, 1, 68.5),
(3, 2, 1, 91.0),
(4, 2, 1, 55.5),
(5, 2, 1, 83.0),
(6, 2, 1, 72.0),
(7, 2, 1, 86.5),
(8, 2, 1, 61.0),
(9, 2, 1, 78.0),
(10, 2, 1, 67.5);

-- 数据库原理成绩（10 人全部录入，9 人及格）
INSERT INTO score (student_id, course_id, teacher_id, score) VALUES
(1, 3, 1, 82.0),
(2, 3, 1, 75.5),
(3, 3, 1, 88.0),
(4, 3, 1, 62.0),
(5, 3, 1, 91.5),
(6, 3, 1, 70.0),
(7, 3, 1, 84.5),
(8, 3, 1, 58.0),
(9, 3, 1, 79.5),
(10, 3, 1, 66.0);
