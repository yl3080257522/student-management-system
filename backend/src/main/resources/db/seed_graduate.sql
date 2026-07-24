-- 研究生学部演示数据：专业/班级/学生 + 跨学年成绩（可重复执行）
SET NAMES utf8mb4;
USE sims;

-- 清理本脚本写入的研究生演示（ID >= 500）
DELETE FROM score WHERE student_id >= 500 OR course_id >= 500;
DELETE FROM course WHERE id >= 500;
DELETE FROM student WHERE id >= 500;
DELETE FROM class_info WHERE id >= 500;
DELETE FROM major WHERE id >= 500;

-- 确保全部学院有双学部
INSERT INTO division (college_id, name, code, program_years)
SELECT c.id, '本科生学部', 'UG', 4 FROM college c
WHERE NOT EXISTS (SELECT 1 FROM division d WHERE d.college_id = c.id AND d.code = 'UG');

INSERT INTO division (college_id, name, code, program_years)
SELECT c.id, '研究生学部', 'PG', 3 FROM college c
WHERE NOT EXISTS (SELECT 1 FROM division d WHERE d.college_id = c.id AND d.code = 'PG');

-- 若基础 schema 已有研究生专业则复用；否则插入 500+ 演示专业
INSERT INTO major (id, college_id, division_id, name, code)
SELECT 500, 1, d.id, '计算机科学与技术（研究生）', 'CS-PG01'
FROM division d
WHERE d.college_id = 1 AND d.code = 'PG'
  AND NOT EXISTS (SELECT 1 FROM major m WHERE m.college_id = 1 AND m.code = 'CS-PG01');

INSERT INTO major (id, college_id, division_id, name, code)
SELECT 501, 2, d.id, '工商管理（研究生）', 'SEM-PG01'
FROM division d
WHERE d.college_id = 2 AND d.code = 'PG'
  AND NOT EXISTS (SELECT 1 FROM major m WHERE m.college_id = 2 AND m.code = 'SEM-PG01');

INSERT INTO major (id, college_id, division_id, name, code)
SELECT 502, c.id, d.id, '软件工程（研究生）', 'SE-PG01'
FROM college c
JOIN division d ON d.college_id = c.id AND d.code = 'PG'
WHERE c.code = 'SE'
  AND NOT EXISTS (SELECT 1 FROM major m WHERE m.college_id = c.id AND m.code = 'SE-PG01');

INSERT INTO major (id, college_id, division_id, name, code)
SELECT 503, c.id, d.id, '计算机工程（研究生）', 'CE-PG01'
FROM college c
JOIN division d ON d.college_id = c.id AND d.code = 'PG'
WHERE c.code = 'CE'
  AND NOT EXISTS (SELECT 1 FROM major m WHERE m.college_id = c.id AND m.code = 'CE-PG01');

-- 班级：优先挂到对应研究生专业
INSERT INTO class_info (id, college_id, division_id, major_id, name, grade)
SELECT 500, m.college_id, m.division_id, m.id, '计科研2301班', 2023
FROM major m WHERE m.college_id = 1 AND m.code = 'CS-PG01'
ON DUPLICATE KEY UPDATE name = VALUES(name), division_id = VALUES(division_id), major_id = VALUES(major_id);

INSERT INTO class_info (id, college_id, division_id, major_id, name, grade)
SELECT 501, m.college_id, m.division_id, m.id, '工商研2301班', 2023
FROM major m WHERE m.college_id = 2 AND m.code = 'SEM-PG01'
ON DUPLICATE KEY UPDATE name = VALUES(name), division_id = VALUES(division_id), major_id = VALUES(major_id);

INSERT INTO class_info (id, college_id, division_id, major_id, name, grade)
SELECT 502, m.college_id, m.division_id, m.id, '软工研2301班', 2023
FROM major m
JOIN college c ON c.id = m.college_id AND c.code = 'SE'
WHERE m.code = 'SE-PG01'
ON DUPLICATE KEY UPDATE name = VALUES(name), division_id = VALUES(division_id), major_id = VALUES(major_id);

INSERT INTO class_info (id, college_id, division_id, major_id, name, grade)
SELECT 503, m.college_id, m.division_id, m.id, '计工研2301班', 2023
FROM major m
JOIN college c ON c.id = m.college_id AND c.code = 'CE'
WHERE m.code = 'CE-PG01'
ON DUPLICATE KEY UPDATE name = VALUES(name), division_id = VALUES(division_id), major_id = VALUES(major_id);

-- 若 schema 已有计科研/工商研班级（id 5/6），把它们标记为研究生学部
UPDATE class_info c
JOIN division d ON d.college_id = c.college_id AND d.code = 'PG'
SET c.division_id = d.id
WHERE c.id IN (5, 6) OR c.name LIKE '%研%';

UPDATE major m
JOIN division d ON d.college_id = m.college_id AND d.code = 'PG'
SET m.division_id = d.id
WHERE m.code LIKE '%-PG%' OR m.name LIKE '%研究生%';

INSERT INTO student (id, user_id, class_id, student_no, name, gender, grade, phone) VALUES
(500, NULL, 500, '202350001', '研甲一', '男', 2023, '13900000500'),
(501, NULL, 500, '202350002', '研甲二', '女', 2023, '13900000501'),
(502, NULL, 500, '202350003', '研甲三', '男', 2023, '13900000502'),
(503, NULL, 500, '202350004', '研甲四', '女', 2023, '13900000503'),
(504, NULL, 500, '202350005', '研甲五', '男', 2023, '13900000504'),
(505, NULL, 500, '202350006', '研甲六', '女', 2023, '13900000505'),
(506, NULL, 500, '202350007', '研甲七', '男', 2023, '13900000506'),
(507, NULL, 500, '202350008', '研甲八', '女', 2023, '13900000507'),
(510, NULL, 501, '202350101', '管研一', '女', 2023, '13900000510'),
(511, NULL, 501, '202350102', '管研二', '男', 2023, '13900000511'),
(512, NULL, 501, '202350103', '管研三', '女', 2023, '13900000512'),
(513, NULL, 501, '202350104', '管研四', '男', 2023, '13900000513'),
(514, NULL, 501, '202350105', '管研五', '女', 2023, '13900000514'),
(515, NULL, 501, '202350106', '管研六', '男', 2023, '13900000515'),
(516, NULL, 501, '202350107', '管研七', '女', 2023, '13900000516'),
(517, NULL, 501, '202350108', '管研八', '男', 2023, '13900000517'),
(520, NULL, 502, '202350201', '软研一', '男', 2023, '13900000520'),
(521, NULL, 502, '202350202', '软研二', '女', 2023, '13900000521'),
(522, NULL, 502, '202350203', '软研三', '男', 2023, '13900000522'),
(523, NULL, 502, '202350204', '软研四', '女', 2023, '13900000523'),
(524, NULL, 502, '202350205', '软研五', '男', 2023, '13900000524'),
(525, NULL, 502, '202350206', '软研六', '女', 2023, '13900000525'),
(526, NULL, 502, '202350207', '软研七', '男', 2023, '13900000526'),
(527, NULL, 502, '202350208', '软研八', '女', 2023, '13900000527'),
(530, NULL, 503, '202350301', '工研一', '男', 2023, '13900000530'),
(531, NULL, 503, '202350302', '工研二', '女', 2023, '13900000531'),
(532, NULL, 503, '202350303', '工研三', '男', 2023, '13900000532'),
(533, NULL, 503, '202350304', '工研四', '女', 2023, '13900000533'),
(534, NULL, 503, '202350305', '工研五', '男', 2023, '13900000534'),
(535, NULL, 503, '202350306', '工研六', '女', 2023, '13900000535'),
(536, NULL, 503, '202350307', '工研七', '男', 2023, '13900000536'),
(537, NULL, 503, '202350308', '工研八', '女', 2023, '13900000537')
ON DUPLICATE KEY UPDATE name = VALUES(name), class_id = VALUES(class_id);

INSERT INTO course (id, college_id, teacher_id, name, code, credit, term) VALUES
(500, 1, 1, '高级算法', 'CS-PG201', 3.0, '2023-2024-1'),
(501, 1, 1, '机器学习', 'CS-PG301', 3.0, '2023-2024-2'),
(502, 1, 1, '论文写作', 'CS-PG401', 2.0, '2024-2025-1'),
(503, 2, NULL, '高级管理学', 'SEM-PG101', 3.0, '2023-2024-1'),
(504, 2, NULL, '研究方法', 'SEM-PG201', 2.5, '2024-2025-1')
ON DUPLICATE KEY UPDATE name = VALUES(name), term = VALUES(term);

INSERT INTO course (id, college_id, teacher_id, name, code, credit, term)
SELECT 505, c.id, NULL, '软件体系结构', 'SE-PG101', 3.0, '2023-2024-1'
FROM college c WHERE c.code = 'SE'
ON DUPLICATE KEY UPDATE name = VALUES(name), term = VALUES(term);

INSERT INTO course (id, college_id, teacher_id, name, code, credit, term)
SELECT 506, c.id, NULL, '智能软件工程', 'SE-PG201', 3.0, '2023-2024-2'
FROM college c WHERE c.code = 'SE'
ON DUPLICATE KEY UPDATE name = VALUES(name), term = VALUES(term);

INSERT INTO course (id, college_id, teacher_id, name, code, credit, term)
SELECT 507, c.id, NULL, '研究生开题', 'SE-PG301', 2.0, '2024-2025-1'
FROM college c WHERE c.code = 'SE'
ON DUPLICATE KEY UPDATE name = VALUES(name), term = VALUES(term);

INSERT INTO course (id, college_id, teacher_id, name, code, credit, term)
SELECT 508, c.id, NULL, '嵌入式前沿', 'CE-PG101', 3.0, '2023-2024-1'
FROM college c WHERE c.code = 'CE'
ON DUPLICATE KEY UPDATE name = VALUES(name), term = VALUES(term);

INSERT INTO course (id, college_id, teacher_id, name, code, credit, term)
SELECT 509, c.id, NULL, '系统综合实践', 'CE-PG201', 3.0, '2024-2025-1'
FROM college c WHERE c.code = 'CE'
ON DUPLICATE KEY UPDATE name = VALUES(name), term = VALUES(term);

INSERT INTO score (student_id, course_id, score, exam_term)
SELECT s.id, c.id,
       ROUND(60 + ((s.id * 7 + c.id * 3) % 35) + ((s.id + c.id) % 3) * 0.5, 1),
       c.term
FROM student s
JOIN course c ON (
  (s.class_id = 500 AND c.id BETWEEN 500 AND 502) OR
  (s.class_id = 501 AND c.id BETWEEN 503 AND 504) OR
  (s.class_id = 502 AND c.id BETWEEN 505 AND 507) OR
  (s.class_id = 503 AND c.id BETWEEN 508 AND 509)
)
WHERE s.id >= 500
ON DUPLICATE KEY UPDATE score = VALUES(score);
