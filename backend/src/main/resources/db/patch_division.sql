-- 增量升级：本研学部 + major/class.division_id（已有库可执行）
SET NAMES utf8mb4;
USE sims;

CREATE TABLE IF NOT EXISTS division (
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

-- major.division_id
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'sims' AND TABLE_NAME = 'major' AND COLUMN_NAME = 'division_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE major ADD COLUMN division_id BIGINT NULL AFTER college_id',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- class_info.division_id
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'sims' AND TABLE_NAME = 'class_info' AND COLUMN_NAME = 'division_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE class_info ADD COLUMN division_id BIGINT NULL AFTER college_id',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 为每个学院创建本科生学部、研究生学部
INSERT INTO division (college_id, name, code, program_years)
SELECT c.id, '本科生学部', 'UG', 4 FROM college c
WHERE NOT EXISTS (SELECT 1 FROM division d WHERE d.college_id = c.id AND d.code = 'UG');

INSERT INTO division (college_id, name, code, program_years)
SELECT c.id, '研究生学部', 'PG', 3 FROM college c
WHERE NOT EXISTS (SELECT 1 FROM division d WHERE d.college_id = c.id AND d.code = 'PG');

-- 回填：现有专业/班级默认挂本科生学部
UPDATE major m
JOIN division d ON d.college_id = m.college_id AND d.code = 'UG'
SET m.division_id = d.id
WHERE m.division_id IS NULL;

UPDATE class_info c
JOIN division d ON d.college_id = c.college_id AND d.code = 'UG'
SET c.division_id = d.id
WHERE c.division_id IS NULL;

-- 尽量补 NOT NULL（已有数据回填后）
SET @sql := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA='sims' AND TABLE_NAME='major' AND COLUMN_NAME='division_id' AND IS_NULLABLE='YES') > 0,
    'ALTER TABLE major MODIFY COLUMN division_id BIGINT NOT NULL',
    'SELECT 1'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA='sims' AND TABLE_NAME='class_info' AND COLUMN_NAME='division_id' AND IS_NULLABLE='YES') > 0,
    'ALTER TABLE class_info MODIFY COLUMN division_id BIGINT NOT NULL',
    'SELECT 1'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 外键（若不存在）
SET @fk_exists := (
  SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
  WHERE TABLE_SCHEMA='sims' AND TABLE_NAME='major' AND CONSTRAINT_NAME='fk_major_division'
);
SET @sql := IF(@fk_exists = 0,
  'ALTER TABLE major ADD CONSTRAINT fk_major_division FOREIGN KEY (division_id) REFERENCES division(id)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @fk_exists := (
  SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
  WHERE TABLE_SCHEMA='sims' AND TABLE_NAME='class_info' AND CONSTRAINT_NAME='fk_class_division'
);
SET @sql := IF(@fk_exists = 0,
  'ALTER TABLE class_info ADD CONSTRAINT fk_class_division FOREIGN KEY (division_id) REFERENCES division(id)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
