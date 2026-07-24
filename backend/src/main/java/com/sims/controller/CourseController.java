package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.Course;
import com.sims.entity.Teacher;
import com.sims.mapper.CourseMapper;
import com.sims.mapper.TeacherMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;

    @GetMapping
    public ApiResponse<PageResult<Course>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String term,
            @RequestParam(required = false) String name) {
        Long forceTeacherId = teacherId;
        if (SecurityUtils.isTeacher()) {
            Teacher t = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>()
                    .eq(Teacher::getUserId, SecurityUtils.currentUserId()));
            if (t != null) {
                forceTeacherId = t.getId();
            }
        }
        Page<Course> p = courseMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Course>()
                        .eq(collegeId != null, Course::getCollegeId, collegeId)
                        .eq(forceTeacherId != null, Course::getTeacherId, forceTeacherId)
                        .eq(StringUtils.hasText(term), Course::getTerm, term)
                        .like(StringUtils.hasText(name), Course::getName, name)
                        .orderByDesc(Course::getId));
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<Course>> all(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) String term) {
        return ApiResponse.ok(courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(collegeId != null, Course::getCollegeId, collegeId)
                .eq(StringUtils.hasText(term), Course::getTerm, term)
                .orderByAsc(Course::getId)));
    }

    @PostMapping
    public ApiResponse<Course> create(@RequestBody Course body) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
        courseMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<Course> update(@PathVariable Long id, @RequestBody Course body) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
        body.setId(id);
        courseMapper.updateById(body);
        return ApiResponse.ok(body);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
        courseMapper.deleteById(id);
        return ApiResponse.ok();
    }
}
