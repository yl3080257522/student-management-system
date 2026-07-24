-- 增量升级：部门 + 教师入职日期（已有库可执行）
USE sims;

CREATE TABLE IF NOT EXISTS department (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id  BIGINT       NOT NULL,
    name        VARCHAR(128) NOT NULL,
    code        VARCHAR(32)  NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dept_code (college_id, code),
    CONSTRAINT fk_dept_college FOREIGN KEY (college_id) REFERENCES college(id)
) ENGINE=InnoDB;

SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'sims' AND TABLE_NAME = 'teacher' AND COLUMN_NAME = 'department_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE teacher ADD COLUMN department_id BIGINT DEFAULT NULL AFTER college_id',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'sims' AND TABLE_NAME = 'teacher' AND COLUMN_NAME = 'hire_date'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE teacher ADD COLUMN hire_date DATE DEFAULT NULL COMMENT ''入职日期'' AFTER title',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO department (id, college_id, name, code) VALUES
(1, 1, '计算机科学系', 'CS-D1'),
(2, 1, '软件工程系', 'CS-D2'),
(3, 2, '工商管理系', 'SEM-D1'),
(4, 3, '英语系', 'FL-D1')
ON DUPLICATE KEY UPDATE name = VALUES(name);

UPDATE teacher SET department_id = 1, hire_date = '2018-09-01' WHERE id = 1 AND (department_id IS NULL OR hire_date IS NULL);
