package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.dto.ScoreRankVO;
import com.sims.dto.ScoreVO;
import com.sims.dto.TotalRankVO;
import com.sims.entity.Course;
import com.sims.entity.Score;
import com.sims.entity.Student;
import com.sims.entity.Teacher;
import com.sims.mapper.CourseMapper;
import com.sims.mapper.ScoreMapper;
import com.sims.mapper.StudentMapper;
import com.sims.mapper.TeacherMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/scores")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreMapper scoreMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;

    @GetMapping
    public ApiResponse<List<ScoreVO>> list(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String examTerm,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String studentName) {
        if (SecurityUtils.isStudent()) {
            Student self = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getUserId, SecurityUtils.currentUserId()));
            if (self == null) {
                throw new BusinessException("未绑定学生档案");
            }
            studentId = self.getId();
        }
        if (SecurityUtils.isTeacher() && courseId != null) {
            assertTeacherOwnsCourse(courseId);
        }
        return ApiResponse.ok(scoreMapper.selectScoreList(courseId, studentId, examTerm, studentNo, studentName, null, null, null));
    }

    /** 按学年导出：学年如 2024-2025，覆盖两学期 2024-2025-1 / 2024-2025-2 */
    @GetMapping("/export/academic-year")
    public ApiResponse<List<ScoreVO>> exportByAcademicYear(
            @RequestParam String academicYear,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long classId) {
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "学生无权导出全员成绩");
        }
        if (!org.springframework.util.StringUtils.hasText(academicYear) || !academicYear.matches("\\d{4}-\\d{4}")) {
            throw new BusinessException("学年格式应为 YYYY-YYYY，例如 2024-2025");
        }
        return ApiResponse.ok(scoreMapper.selectScoreList(null, null, null, null, null, academicYear, collegeId, classId));
    }

    @PostMapping
    public ApiResponse<Score> save(@RequestBody Score body) {
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "学生不能录入成绩");
        }
        if (SecurityUtils.isTeacher()) {
            assertTeacherOwnsCourse(body.getCourseId());
        }
        if (body.getStudentId() == null || body.getCourseId() == null || body.getScore() == null) {
            throw new BusinessException("学生、课程、成绩不能为空");
        }
        if (!org.springframework.util.StringUtils.hasText(body.getExamTerm())) {
            Course c = courseMapper.selectById(body.getCourseId());
            body.setExamTerm(c != null ? c.getTerm() : "未知学期");
        }
        Score exist = scoreMapper.selectOne(new LambdaQueryWrapper<Score>()
                .eq(Score::getStudentId, body.getStudentId())
                .eq(Score::getCourseId, body.getCourseId())
                .eq(Score::getExamTerm, body.getExamTerm()));
        if (exist != null) {
            exist.setScore(body.getScore());
            scoreMapper.updateById(exist);
            return ApiResponse.ok(exist);
        }
        scoreMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<Score> update(@PathVariable Long id, @RequestBody Score body) {
        Score exist = scoreMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("成绩不存在");
        }
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "学生不能修改成绩");
        }
        if (SecurityUtils.isTeacher()) {
            assertTeacherOwnsCourse(exist.getCourseId());
        }
        exist.setScore(body.getScore());
        if (org.springframework.util.StringUtils.hasText(body.getExamTerm())) {
            exist.setExamTerm(body.getExamTerm());
        }
        scoreMapper.updateById(exist);
        return ApiResponse.ok(exist);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可删除成绩");
        }
        scoreMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/rank/course")
    public ApiResponse<List<ScoreRankVO>> rankByCourse(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String examTerm,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false, defaultValue = "false") Boolean orderAsc) {
        if (courseId == null) {
            throw new BusinessException("请选择课程");
        }
        if (SecurityUtils.isTeacher()) {
            assertTeacherOwnsCourse(courseId);
        }
        if (SecurityUtils.isStudent()) {
            Student self = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getUserId, SecurityUtils.currentUserId()));
            if (self != null) {
                classId = self.getClassId();
            }
        }
        return ApiResponse.ok(scoreMapper.rankByCourse(courseId, examTerm, collegeId, classId, orderAsc));
    }

    @GetMapping("/rank/total")
    public ApiResponse<List<TotalRankVO>> rankByTotal(
            @RequestParam(required = false) String examTerm,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) String divisionCode,
            @RequestParam(required = false, defaultValue = "false") Boolean programAvg,
            @RequestParam(required = false, defaultValue = "avg") String sortBy,
            @RequestParam(required = false, defaultValue = "false") Boolean orderAsc) {
        if (SecurityUtils.isStudent()) {
            Student self = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getUserId, SecurityUtils.currentUserId()));
            if (self != null) {
                classId = self.getClassId();
            }
        }
        if (!"total".equals(sortBy)) {
            sortBy = "avg";
        }
        // 本科四年 / 研究生三年：按学部累计全部已有成绩，不限单学期
        if (Boolean.TRUE.equals(programAvg)) {
            examTerm = null;
            if (!org.springframework.util.StringUtils.hasText(divisionCode) && divisionId == null) {
                throw new BusinessException("培养类型累计排名需指定学部（UG/PG）");
            }
        }
        if (org.springframework.util.StringUtils.hasText(divisionCode)) {
            divisionCode = divisionCode.trim().toUpperCase();
            if (!"UG".equals(divisionCode) && !"PG".equals(divisionCode)) {
                throw new BusinessException("divisionCode 仅为 UG 或 PG");
            }
        }
        return ApiResponse.ok(scoreMapper.rankByTotal(
                examTerm, classId, collegeId, majorId, divisionId, divisionCode, sortBy, orderAsc));
    }

    private void assertTeacherOwnsCourse(Long courseId) {
        Teacher t = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getUserId, SecurityUtils.currentUserId()));
        Course c = courseMapper.selectById(courseId);
        if (t == null || c == null || c.getTeacherId() == null || !c.getTeacherId().equals(t.getId())) {
            throw new BusinessException(403, "只能操作本人任教课程");
        }
    }
}
