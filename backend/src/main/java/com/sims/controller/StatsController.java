package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sims.common.ApiResponse;
import com.sims.entity.Student;
import com.sims.mapper.*;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StudentMapper studentMapper;
    private final CollegeMapper collegeMapper;
    private final ClassInfoMapper classInfoMapper;
    private final TeacherMapper teacherMapper;
    private final MajorMapper majorMapper;
    private final NoticeMapper noticeMapper;
    private final ScoreMapper scoreMapper;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("collegeCount", collegeMapper.selectCount(null));
        data.put("teacherCount", teacherMapper.selectCount(null));
        data.put("classCount", classInfoMapper.selectCount(null));
        data.put("studentCount", studentMapper.selectCount(null));
        data.put("majorCount", majorMapper.selectCount(null));
        data.put("noticeCount", noticeMapper.selectCount(null));

        Long male = studentMapper.selectCount(new LambdaQueryWrapper<Student>().eq(Student::getGender, "男"));
        Long female = studentMapper.selectCount(new LambdaQueryWrapper<Student>().eq(Student::getGender, "女"));
        data.put("maleCount", male);
        data.put("femaleCount", female);

        List<Map<String, Object>> collegeStats = jdbcTemplate.queryForList("""
                SELECT col.id, col.name, COUNT(s.id) AS studentCount
                FROM college col
                LEFT JOIN class_info c ON c.college_id = col.id
                LEFT JOIN student s ON s.class_id = c.id
                GROUP BY col.id, col.name
                ORDER BY studentCount DESC
                """);
        data.put("collegeStudentStats", collegeStats);
        data.put("scoreDistribution", scoreMapper.scoreDistribution());

        List<Map<String, Object>> recentNotices = jdbcTemplate.queryForList("""
                SELECT id, title, college_id AS collegeId, created_at AS createdAt
                FROM notice
                ORDER BY created_at DESC
                LIMIT 5
                """);
        data.put("recentNotices", recentNotices);

        if (SecurityUtils.isStudent()) {
            data.put("roleView", "STUDENT");
        } else if (SecurityUtils.isTeacher()) {
            data.put("roleView", "TEACHER");
        } else {
            data.put("roleView", "ADMIN");
        }
        return ApiResponse.ok(data);
    }
}
