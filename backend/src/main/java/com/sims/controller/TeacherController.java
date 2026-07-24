package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.SysUser;
import com.sims.entity.Teacher;
import com.sims.mapper.SysUserMapper;
import com.sims.mapper.TeacherMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherMapper teacherMapper;
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ApiResponse<PageResult<Teacher>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String teacherNo,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hireDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hireDateTo) {
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "无权限");
        }
        Page<Teacher> p = teacherMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Teacher>()
                        .eq(collegeId != null, Teacher::getCollegeId, collegeId)
                        .eq(departmentId != null, Teacher::getDepartmentId, departmentId)
                        .like(StringUtils.hasText(name), Teacher::getName, name)
                        .like(StringUtils.hasText(teacherNo), Teacher::getTeacherNo, teacherNo)
                        .like(StringUtils.hasText(title), Teacher::getTitle, title)
                        .ge(hireDateFrom != null, Teacher::getHireDate, hireDateFrom)
                        .le(hireDateTo != null, Teacher::getHireDate, hireDateTo)
                        .orderByDesc(Teacher::getId));
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<Teacher>> all(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long departmentId) {
        return ApiResponse.ok(teacherMapper.selectList(new LambdaQueryWrapper<Teacher>()
                .eq(collegeId != null, Teacher::getCollegeId, collegeId)
                .eq(departmentId != null, Teacher::getDepartmentId, departmentId)
                .orderByAsc(Teacher::getId)));
    }

    @PostMapping
    public ApiResponse<Teacher> create(@RequestBody Map<String, Object> body) {
        requireAdmin();
        Teacher teacher = mapTeacher(body);
        if (teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getTeacherNo, teacher.getTeacherNo())) > 0) {
            throw new BusinessException("工号已存在");
        }
        String username = body.get("username") == null ? teacher.getTeacherNo() : body.get("username").toString();
        String password = body.get("password") == null ? "admin123" : body.get("password").toString();
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("TEACHER");
        user.setRealName(teacher.getName());
        user.setStatus(1);
        sysUserMapper.insert(user);
        teacher.setUserId(user.getId());
        teacherMapper.insert(teacher);
        return ApiResponse.ok(teacher);
    }

    @PutMapping("/{id}")
    public ApiResponse<Teacher> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        requireAdmin();
        Teacher teacher = mapTeacher(body);
        teacher.setId(id);
        teacherMapper.updateById(teacher);
        return ApiResponse.ok(teacherMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher == null) {
            return ApiResponse.ok();
        }
        teacherMapper.deleteById(id);
        if (teacher.getUserId() != null) {
            sysUserMapper.deleteById(teacher.getUserId());
        }
        return ApiResponse.ok();
    }

    private Teacher mapTeacher(Map<String, Object> body) {
        Teacher t = new Teacher();
        if (body.get("collegeId") != null) {
            t.setCollegeId(Long.valueOf(body.get("collegeId").toString()));
        }
        if (body.get("departmentId") != null && !"".equals(body.get("departmentId").toString())) {
            t.setDepartmentId(Long.valueOf(body.get("departmentId").toString()));
        } else {
            t.setDepartmentId(null);
        }
        if (body.get("teacherNo") != null) {
            t.setTeacherNo(body.get("teacherNo").toString());
        }
        if (body.get("name") != null) {
            t.setName(body.get("name").toString());
        }
        if (body.get("gender") != null) {
            t.setGender(body.get("gender").toString());
        }
        if (body.get("phone") != null) {
            t.setPhone(body.get("phone").toString());
        }
        if (body.get("title") != null) {
            t.setTitle(body.get("title").toString());
        }
        if (body.get("hireDate") != null && StringUtils.hasText(body.get("hireDate").toString())) {
            t.setHireDate(LocalDate.parse(body.get("hireDate").toString().substring(0, 10)));
        } else {
            t.setHireDate(null);
        }
        if (!StringUtils.hasText(t.getTeacherNo()) || !StringUtils.hasText(t.getName()) || t.getCollegeId() == null) {
            throw new BusinessException("工号、姓名、学院不能为空");
        }
        return t;
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }
}
