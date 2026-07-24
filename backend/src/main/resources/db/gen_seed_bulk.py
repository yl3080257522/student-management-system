# -*- coding: utf-8 -*-
"""Generate seed_bulk.sql for multi-college demo data (with UG/PG divisions)."""
from pathlib import Path

PWD = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi"
TERM = "2024-2025-1"

SURNAMES = list("赵钱孙李周吴郑王冯陈褚卫蒋沈韩杨朱秦尤许何吕施张孔曹严华金魏陶姜戚谢邹喻")
GIVEN = [
    "伟", "芳", "娜", "敏", "静", "丽", "强", "磊", "军", "洋", "勇", "艳", "杰", "涛", "明",
    "超", "秀英", "霞", "平", "刚", "桂英", "建华", "文", "华", "红", "志强", "秀兰", "婷",
    "雪", "鹏", "宇", "欣", "慧", "博", "琳", "凯", "浩", "璐", "晨", "涵", "睿", "轩",
]

COURSES_BY_COLLEGE = {
    "CS": ["线性代数", "概率论", "计算机网络", "数据库原理", "软件工程导论"],
    "SEM": ["微观经济学", "宏观经济学", "会计学", "市场营销", "财务管理", "组织行为学", "统计学"],
    "FL": ["综合英语", "英语听力", "英语口语", "英语写作", "英美文学", "翻译理论", "跨文化交际", "第二外语"],
    "PP": ["植物病理学", "农业昆虫学", "农药学", "植物检疫", "分子生物学", "田间试验设计", "植物生理学", "普通遗传学"],
    "CE": ["电路原理", "数字逻辑", "嵌入式系统", "计算机组成", "信号与系统", "微机原理", "通信原理", "工程实践"],
    "BS": ["普通生物学", "生物化学", "细胞生物学", "遗传学", "微生物学", "生态学", "生物统计学", "分子生物学实验"],
    "SE": ["程序设计基础", "面向对象编程", "数据结构与算法", "软件需求分析", "软件测试", "Web开发", "移动应用开发", "软件项目管理"],
}

CODES_BY_COLLEGE = {
    "CS": ["MATH102", "MATH201", "CS302", "CS303", "CS304"],
    "SEM": ["SEM102", "SEM103", "SEM201", "SEM202", "SEM203", "SEM204", "SEM205"],
    "FL": ["FL101", "FL102", "FL103", "FL104", "FL201", "FL202", "FL203", "FL204"],
    "PP": ["PP101", "PP102", "PP103", "PP104", "PP201", "PP202", "PP203", "PP204"],
    "CE": ["CE101", "CE102", "CE103", "CE201", "CE202", "CE203", "CE204", "CE205"],
    "BS": ["BS101", "BS102", "BS103", "BS104", "BS201", "BS202", "BS203", "BS204"],
    "SE": ["SE101", "SE102", "SE103", "SE201", "SE202", "SE203", "SE204", "SE205"],
}

TITLES = ["助教", "讲师", "副教授", "教授", "讲师"]


def name_at(i):
    return SURNAMES[i % len(SURNAMES)] + GIVEN[i % len(GIVEN)]


def gender_at(i):
    return "男" if i % 2 == 0 else "女"


def score_at(si, ci):
    v = 55 + ((si * 17 + ci * 13 + 29) % 44) + ((si + ci) % 3) * 0.5
    return round(min(98.0, v), 1)


def div_expr(college_id, code="UG"):
    return "(SELECT id FROM division WHERE college_id=%d AND code='%s' LIMIT 1)" % (college_id, code)


lines = [
    "SET NAMES utf8mb4;",
    "SET CHARACTER SET utf8mb4;",
    "USE sims;",
    "",
    "-- Idempotent cleanup of previously inserted bulk demo (IDs >= 100)",
    "DELETE FROM score WHERE student_id >= 100 OR course_id >= 100;",
    "DELETE FROM course WHERE id >= 100;",
    "DELETE FROM student WHERE id >= 100;",
    "DELETE FROM teacher WHERE id >= 100;",
    "DELETE FROM department WHERE id >= 100;",
    "DELETE FROM class_info WHERE id >= 100;",
    "DELETE FROM major WHERE id >= 100;",
    "DELETE FROM division WHERE college_id >= 100 OR id >= 200;",
    "DELETE FROM college WHERE id >= 100;",
    "DELETE FROM sys_user WHERE id >= 100;",
    "",
    "-- Ensure base colleges have UG/PG (safe if patch/schema already did)",
    "INSERT INTO division (college_id, name, code, program_years)",
    "SELECT c.id, '本科生学部', 'UG', 4 FROM college c",
    "WHERE c.id < 100 AND NOT EXISTS (SELECT 1 FROM division d WHERE d.college_id=c.id AND d.code='UG');",
    "INSERT INTO division (college_id, name, code, program_years)",
    "SELECT c.id, '研究生学部', 'PG', 3 FROM college c",
    "WHERE c.id < 100 AND NOT EXISTS (SELECT 1 FROM division d WHERE d.college_id=c.id AND d.code='PG');",
    "",
]

new_colleges = [
    (100, "PP", "植物保护学院",
     [("植物保护", "PP01"), ("植物检疫", "PP02")],
     [("植物病理系", "PP-D1"), ("昆虫学系", "PP-D2")],
     [("植保2401班", 2024, 0, 15), ("植保2402班", 2024, 1, 15)]),
    (101, "CE", "计算机工程学院",
     [("计算机工程", "CE01"), ("物联网工程", "CE02")],
     [("硬件工程系", "CE-D1"), ("嵌入式系", "CE-D2")],
     [("计工2401班", 2024, 0, 15), ("物联2401班", 2024, 1, 15)]),
    (102, "BS", "生物科学学院",
     [("生物科学", "BS01"), ("生物技术", "BS02")],
     [("生物学系", "BS-D1"), ("生物技术系", "BS-D2")],
     [("生科2401班", 2024, 0, 15), ("生技2401班", 2024, 1, 15)]),
    (103, "SE", "软件工程学院",
     [("软件工程", "SE01"), ("软件工程（卓越）", "SE02")],
     [("软件工程系", "SE-D1"), ("应用软件系", "SE-D2")],
     [("软工示范2401班", 2024, 0, 20), ("软工2402班", 2024, 1, 10)]),
]

boost = [
    (1, "CS",
     [("人工智能", "CS03")],
     [("人工智能系", "CS-D3")],
     [("计科2302班", 2023, 1, 16), ("计科2402班", 2024, 1, 10)]),
    (2, "SEM",
     [("会计学", "SEM02")],
     [("会计系", "SEM-D2")],
     [("工商2401班", 2024, 3, 15), ("会计2401班", 2024, 100, 14)]),
    (3, "FL",
     [("商务英语", "FL02")],
     [("商务英语系", "FL-D2")],
     [("英语2401班", 2024, 4, 15), ("商英2401班", 2024, 100, 15)]),
]

major_id = dept_id = class_id = teacher_id = student_id = course_id = user_id = 100
division_id = 200

majors_sql, depts_sql, classes_sql, divisions_sql = [], [], [], []
teachers_sql, users_sql, students_sql = [], [], []
courses_sql, scores_sql = [], []
college_teachers = {}
college_courses = {}
class_students = {}
class_college = {}
showcase_class_id = None

lines.append("INSERT INTO college (id, university_id, name, code) VALUES")
lines.append(",\n".join("(%d, 1, '%s', '%s')" % (cid, name, code) for cid, code, name, *_ in new_colleges) + ";")
lines.append("")

# Fixed division IDs for new colleges
new_college_ug = {}
for cid, code, name, *_ in new_colleges:
    ug_id = division_id
    pg_id = division_id + 1
    divisions_sql.append("(%d, %d, '本科生学部', 'UG', 4)" % (ug_id, cid))
    divisions_sql.append("(%d, %d, '研究生学部', 'PG', 3)" % (pg_id, cid))
    new_college_ug[cid] = ug_id
    division_id += 2


def process(cid, code, major_specs, dept_specs, class_specs, is_new, ug_div):
    global major_id, dept_id, class_id, teacher_id, student_id, course_id, user_id, showcase_class_id

    if ug_div is None:
        ug_ref = div_expr(cid, "UG")
    else:
        ug_ref = str(ug_div)

    new_major_ids = []
    for mname, mcode in major_specs:
        majors_sql.append("(%d, %d, %s, '%s', '%s')" % (major_id, cid, ug_ref, mname, mcode))
        new_major_ids.append(major_id)
        major_id += 1

    new_dept_ids = []
    for dname, dcode in dept_specs:
        depts_sql.append("(%d, %d, '%s', '%s')" % (dept_id, cid, dname, dcode))
        new_dept_ids.append(dept_id)
        dept_id += 1

    need_teachers = 4 if cid == 1 else 5
    college_teachers[cid] = [1] if cid == 1 else []
    for ti in range(need_teachers):
        tname = name_at(teacher_id)
        title = TITLES[ti % len(TITLES)]
        dept = new_dept_ids[ti % len(new_dept_ids)]
        uid = "NULL"
        if ti == 0 and is_new:
            users_sql.append("(%d, 'teacher_%s', '%s', 'TEACHER', '%s')" % (user_id, code.lower(), PWD, tname))
            uid = str(user_id)
            user_id += 1
        hire = "201%d-0%d-15" % (ti % 9, (ti % 9) + 1)
        teachers_sql.append(
            "(%d, %s, %d, %d, 'T%d', '%s', '%s', '138%08d', '%s', '%s')" % (
                teacher_id, uid, cid, dept, 2024000 + teacher_id, tname,
                gender_at(teacher_id), teacher_id, title, hire)
        )
        college_teachers[cid].append(teacher_id)
        teacher_id += 1

    for idx, (cname, grade, major_ref, scount) in enumerate(class_specs):
        if is_new:
            mid = new_major_ids[min(major_ref, len(new_major_ids) - 1)]
        else:
            mid = new_major_ids[0] if major_ref == 100 else major_ref
        classes_sql.append("(%d, %d, %s, %d, '%s', %d)" % (class_id, cid, ug_ref, mid, cname, grade))
        class_college[class_id] = cid
        class_students[class_id] = []
        class_seq = class_id % 1000
        for si in range(1, scount + 1):
            sname = name_at(student_id + si * 3)
            sno = "%d%03d%02d" % (grade, class_seq, si)
            students_sql.append(
                "(%d, NULL, %d, '%s', '%s', '%s', %d, '139%08d')" % (
                    student_id, class_id, sno, sname, gender_at(student_id), grade, student_id)
            )
            class_students[class_id].append(student_id)
            student_id += 1
        if cname == "软工示范2401班":
            showcase_class_id = class_id
        class_id += 1

    pairs = list(zip(COURSES_BY_COLLEGE[code], CODES_BY_COLLEGE[code]))
    college_courses[cid] = []
    if cid == 1:
        college_courses[cid] = [1, 2, 3]
    elif cid == 2:
        college_courses[cid] = [4]

    tlist = college_teachers[cid]
    for i, (cname, ccode) in enumerate(pairs):
        tid = tlist[i % len(tlist)]
        courses_sql.append(
            "(%d, %d, %d, '%s', '%s', %.1f, '%s')" % (
                course_id, cid, tid, cname, ccode, 2.0 + (i % 4) * 0.5, TERM)
        )
        college_courses[cid].append(course_id)
        course_id += 1


for cid, code, name, majors, depts, classes in new_colleges:
    process(cid, code, majors, depts, classes, True, new_college_ug[cid])

for cid, code, majors, depts, classes in boost:
    process(cid, code, majors, depts, classes, False, None)

for clsid, sids in class_students.items():
    cid = class_college[clsid]
    for sid in sids:
        for i, coid in enumerate(college_courses[cid]):
            scores_sql.append("(%d, %d, %.1f, '%s')" % (sid, coid, score_at(sid, i), TERM))

for sid, cid in [(1, 1), (2, 1), (3, 1), (4, 1), (5, 2)]:
    for i, coid in enumerate(college_courses[cid]):
        if coid <= 4:
            continue
        scores_sql.append("(%d, %d, %.1f, '%s')" % (sid, coid, score_at(sid, i), TERM))


def emit(table, cols, rows, chunk=300):
    if not rows:
        return
    for i in range(0, len(rows), chunk):
        part = rows[i:i + chunk]
        lines.append("INSERT INTO %s (%s) VALUES" % (table, cols))
        lines.append(",\n".join(part) + ";")
        lines.append("")


emit("sys_user", "id, username, password, role, real_name", users_sql)
emit("division", "id, college_id, name, code, program_years", divisions_sql)
emit("major", "id, college_id, division_id, name, code", majors_sql)
emit("department", "id, college_id, name, code", depts_sql)
emit("class_info", "id, college_id, division_id, major_id, name, grade", classes_sql)
emit("teacher", "id, user_id, college_id, department_id, teacher_no, name, gender, phone, title, hire_date", teachers_sql)
emit("student", "id, user_id, class_id, student_no, name, gender, grade, phone", students_sql)
emit("course", "id, college_id, teacher_id, name, code, credit, term", courses_sql)
emit("score", "student_id, course_id, score, exam_term", scores_sql)

out = Path(__file__).with_name("seed_bulk.sql")
out.write_text("\n".join(lines), encoding="utf-8")
print("Wrote", out)
print("divisions=%d majors=%d classes=%d teachers=%d students=%d courses=%d scores=%d" % (
    len(divisions_sql), len(majors_sql), len(classes_sql), len(teachers_sql),
    len(students_sql), len(courses_sql), len(scores_sql)))
print("showcase_class_id=%s" % showcase_class_id)
