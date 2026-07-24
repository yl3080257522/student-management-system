SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS sims DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sims;

DROP TABLE IF EXISTS score;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS division;
DROP TABLE IF EXISTS college;
DROP TABLE IF EXISTS university;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(64)  NOT NULL UNIQUE,
    password    VARCHAR(128) NOT NULL,
    role        VARCHAR(20)  NOT NULL COMMENT 'ADMIN/TEACHER/STUDENT',
    real_name   VARCHAR(64)  DEFAULT NULL,
    status      TINYINT      NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE university (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(128) NOT NULL,
    code        VARCHAR(32)  NOT NULL UNIQUE,
    address     VARCHAR(255) DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE college (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    university_id  BIGINT       NOT NULL,
    name           VARCHAR(128) NOT NULL,
    code           VARCHAR(32)  NOT NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_college_code (university_id, code),
    CONSTRAINT fk_college_univ FOREIGN KEY (university_id) REFERENCES university(id)
) ENGINE=InnoDB;

CREATE TABLE division (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id     BIGINT       NOT NULL,
    name           VARCHAR(64)  NOT NULL COMMENT '本科生学部/研究生学部',
    code           VARCHAR(16)  NOT NULL COMMENT 'UG/PG',
    program_years  INT          NOT NULL COMMENT '学制年数：本科4，研究生3',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_division_code (college_id, code),
    CONSTRAINT fk_division_college FOREIGN KEY (college_id) REFERENCES college(id)
) ENGINE=InnoDB;

CREATE TABLE major (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id   BIGINT       NOT NULL,
    division_id  BIGINT       NOT NULL,
    name         VARCHAR(128) NOT NULL,
    code         VARCHAR(32)  NOT NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_major_code (college_id, code),
    CONSTRAINT fk_major_college FOREIGN KEY (college_id) REFERENCES college(id),
    CONSTRAINT fk_major_division FOREIGN KEY (division_id) REFERENCES division(id)
) ENGINE=InnoDB;

CREATE TABLE class_info (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id   BIGINT       NOT NULL,
    division_id  BIGINT       NOT NULL,
    major_id     BIGINT       NOT NULL,
    name         VARCHAR(128) NOT NULL,
    grade        INT          NOT NULL COMMENT '入学年级如2023',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_class_college FOREIGN KEY (college_id) REFERENCES college(id),
    CONSTRAINT fk_class_division FOREIGN KEY (division_id) REFERENCES division(id),
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major(id)
) ENGINE=InnoDB;

CREATE TABLE department (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id  BIGINT       NOT NULL,
    name        VARCHAR(128) NOT NULL,
    code        VARCHAR(32)  NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dept_code (college_id, code),
    CONSTRAINT fk_dept_college FOREIGN KEY (college_id) REFERENCES college(id)
) ENGINE=InnoDB;

CREATE TABLE teacher (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id        BIGINT       DEFAULT NULL,
    college_id     BIGINT       NOT NULL,
    department_id  BIGINT       DEFAULT NULL,
    teacher_no     VARCHAR(32)  NOT NULL UNIQUE,
    name           VARCHAR(64)  NOT NULL,
    gender         VARCHAR(10)  DEFAULT NULL,
    phone          VARCHAR(20)  DEFAULT NULL,
    title          VARCHAR(64)  DEFAULT NULL,
    hire_date      DATE         DEFAULT NULL COMMENT '入职日期',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_teacher_college FOREIGN KEY (college_id) REFERENCES college(id),
    CONSTRAINT fk_teacher_dept FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB;

CREATE TABLE student (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT       DEFAULT NULL,
    class_id    BIGINT       NOT NULL,
    student_no  VARCHAR(32)  NOT NULL UNIQUE,
    name        VARCHAR(64)  NOT NULL,
    gender      VARCHAR(10)  NOT NULL,
    grade       INT          NOT NULL,
    phone       VARCHAR(20)  DEFAULT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES class_info(id)
) ENGINE=InnoDB;

CREATE TABLE course (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id  BIGINT       NOT NULL,
    teacher_id  BIGINT       DEFAULT NULL,
    name        VARCHAR(128) NOT NULL,
    code        VARCHAR(32)  NOT NULL,
    credit      DECIMAL(4,1) NOT NULL DEFAULT 2.0,
    term        VARCHAR(32)  NOT NULL COMMENT '如2024-2025-1',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_course_code_term (code, term),
    CONSTRAINT fk_course_college FOREIGN KEY (college_id) REFERENCES college(id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id)
) ENGINE=InnoDB;

CREATE TABLE score (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id  BIGINT        NOT NULL,
    course_id   BIGINT        NOT NULL,
    score       DECIMAL(5,2)  NOT NULL,
    exam_term   VARCHAR(32)   NOT NULL,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_score (student_id, course_id, exam_term),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_score_course FOREIGN KEY (course_id) REFERENCES course(id)
) ENGINE=InnoDB;

CREATE TABLE notice (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id   BIGINT       DEFAULT NULL COMMENT 'NULL表示全校可见',
    publisher_id BIGINT       NOT NULL,
    title        VARCHAR(200) NOT NULL,
    content      TEXT         NOT NULL,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_notice_college FOREIGN KEY (college_id) REFERENCES college(id),
    CONSTRAINT fk_notice_user FOREIGN KEY (publisher_id) REFERENCES sys_user(id)
) ENGINE=InnoDB;

-- 密码均为 admin123 的 BCrypt
INSERT INTO sys_user (id, username, password, role, real_name) VALUES
(1, 'admin',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ADMIN',   '系统管理员'),
(2, 'teacher1','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'TEACHER', '张老师'),
(3, 'student1','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'STUDENT', '李明'),
(4, 'student2','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'STUDENT', '王芳'),
(5, 'student3','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'STUDENT', '赵强');

INSERT INTO university (id, name, code, address) VALUES
(1, '示例理工大学', 'SLUT', '示例市科教大道100号');

INSERT INTO college (id, university_id, name, code) VALUES
(1, 1, '计算机学院', 'CS'),
(2, 1, '经济管理学院', 'SEM'),
(3, 1, '外国语学院', 'FL');

INSERT INTO division (id, college_id, name, code, program_years) VALUES
(1, 1, '本科生学部', 'UG', 4),
(2, 1, '研究生学部', 'PG', 3),
(3, 2, '本科生学部', 'UG', 4),
(4, 2, '研究生学部', 'PG', 3),
(5, 3, '本科生学部', 'UG', 4),
(6, 3, '研究生学部', 'PG', 3);

INSERT INTO major (id, college_id, division_id, name, code) VALUES
(1, 1, 1, '计算机科学与技术', 'CS01'),
(2, 1, 1, '软件工程', 'CS02'),
(3, 2, 3, '工商管理', 'SEM01'),
(4, 3, 5, '英语', 'FL01'),
(5, 1, 2, '计算机科学与技术（研究生）', 'CS-PG01'),
(6, 2, 4, '工商管理（研究生）', 'SEM-PG01');

INSERT INTO class_info (id, college_id, division_id, major_id, name, grade) VALUES
(1, 1, 1, 1, '计科2301班', 2023),
(2, 1, 1, 2, '软工2301班', 2023),
(3, 1, 1, 1, '计科2401班', 2024),
(4, 2, 3, 3, '工商2301班', 2023),
(5, 1, 2, 5, '计科研2301班', 2023),
(6, 2, 4, 6, '工商研2301班', 2023);

INSERT INTO department (id, college_id, name, code) VALUES
(1, 1, '计算机科学系', 'CS-D1'),
(2, 1, '软件工程系', 'CS-D2'),
(3, 2, '工商管理系', 'SEM-D1'),
(4, 3, '英语系', 'FL-D1');

INSERT INTO teacher (id, user_id, college_id, department_id, teacher_no, name, gender, phone, title, hire_date) VALUES
(1, 2, 1, 1, 'T2023001', '张老师', '男', '13800000001', '副教授', '2018-09-01');

INSERT INTO student (id, user_id, class_id, student_no, name, gender, grade, phone) VALUES
(1, 3, 1, '2023010101', '李明', '男', 2023, '13900000001'),
(2, 4, 1, '2023010102', '王芳', '女', 2023, '13900000002'),
(3, 5, 2, '2023010201', '赵强', '男', 2023, '13900000003'),
(4, NULL, 3, '2024010101', '陈静', '女', 2024, '13900000004'),
(5, NULL, 4, '2023020101', '刘洋', '男', 2023, '13900000005'),
(6, NULL, 5, '202300501', '研一甲', '男', 2023, '13900000006'),
(7, NULL, 5, '202300502', '研一乙', '女', 2023, '13900000007'),
(8, NULL, 5, '202300503', '研一丙', '男', 2023, '13900000008'),
(9, NULL, 6, '202300601', '管研甲', '女', 2023, '13900000009'),
(10, NULL, 6, '202300602', '管研乙', '男', 2023, '13900000010');

INSERT INTO course (id, college_id, teacher_id, name, code, credit, term) VALUES
(1, 1, 1, '高等数学', 'MATH101', 4.0, '2024-2025-1'),
(2, 1, 1, '数据结构', 'CS201', 3.5, '2024-2025-1'),
(3, 1, 1, '操作系统', 'CS301', 3.0, '2024-2025-1'),
(4, 2, NULL, '管理学原理', 'SEM101', 3.0, '2024-2025-1'),
(5, 1, 1, '高级算法', 'CS-PG201', 3.0, '2023-2024-1'),
(6, 1, 1, '机器学习', 'CS-PG301', 3.0, '2023-2024-2'),
(7, 1, 1, '论文写作', 'CS-PG401', 2.0, '2024-2025-1'),
(8, 2, NULL, '高级管理学', 'SEM-PG101', 3.0, '2023-2024-1'),
(9, 2, NULL, '研究方法', 'SEM-PG201', 2.5, '2024-2025-1');

INSERT INTO score (student_id, course_id, score, exam_term) VALUES
(1, 1, 92.00, '2024-2025-1'),
(1, 2, 88.50, '2024-2025-1'),
(1, 3, 85.00, '2024-2025-1'),
(2, 1, 78.00, '2024-2025-1'),
(2, 2, 91.00, '2024-2025-1'),
(2, 3, 86.50, '2024-2025-1'),
(3, 1, 65.00, '2024-2025-1'),
(3, 2, 72.00, '2024-2025-1'),
(3, 3, 80.00, '2024-2025-1'),
(4, 1, 95.00, '2024-2025-1'),
(4, 2, 90.00, '2024-2025-1'),
(5, 4, 82.00, '2024-2025-1'),
(6, 5, 88.00, '2023-2024-1'),
(6, 6, 90.00, '2023-2024-2'),
(6, 7, 85.00, '2024-2025-1'),
(7, 5, 76.00, '2023-2024-1'),
(7, 6, 82.00, '2023-2024-2'),
(7, 7, 79.00, '2024-2025-1'),
(8, 5, 91.00, '2023-2024-1'),
(8, 6, 87.00, '2023-2024-2'),
(8, 7, 93.00, '2024-2025-1'),
(9, 8, 84.00, '2023-2024-1'),
(9, 9, 86.00, '2024-2025-1'),
(10, 8, 78.00, '2023-2024-1'),
(10, 9, 81.00, '2024-2025-1');

INSERT INTO notice (college_id, publisher_id, title, content) VALUES
(NULL, 1, '关于2024-2025学年第一学期期末考试安排的通知', '请各学院做好期末考试组织工作，考试时间为第17-18周。'),
(1, 1, '计算机学院选课通知', '计算机学院学生请于本周五前完成下学期选课。'),
(NULL, 2, '高等数学补考安排', '高等数学补考将于下周三下午举行，请相关同学留意。');
