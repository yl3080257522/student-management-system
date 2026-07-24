package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.Department;
import com.sims.entity.Teacher;
import com.sims.mapper.DepartmentMapper;
import com.sims.mapper.TeacherMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentMapper departmentMapper;
    private final TeacherMapper teacherMapper;

    @GetMapping
    public ApiResponse<PageResult<Department>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) String name) {
        Page<Department> p = departmentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Department>()
                        .eq(collegeId != null, Department::getCollegeId, collegeId)
                        .like(StringUtils.hasText(name), Department::getName, name)
                        .orderByDesc(Department::getId));
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<Department>> all(@RequestParam(required = false) Long collegeId) {
        return ApiResponse.ok(departmentMapper.selectList(new LambdaQueryWrapper<Department>()
                .eq(collegeId != null, Department::getCollegeId, collegeId)
                .orderByAsc(Department::getId)));
    }

    @PostMapping
    public ApiResponse<Department> create(@RequestBody Department body) {
        requireAdmin();
        if (body.getCollegeId() == null || !StringUtils.hasText(body.getName()) || !StringUtils.hasText(body.getCode())) {
            throw new BusinessException("学院、部门名称、代码不能为空");
        }
        departmentMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<Department> update(@PathVariable Long id, @RequestBody Department body) {
        requireAdmin();
        body.setId(id);
        departmentMapper.updateById(body);
        return ApiResponse.ok(body);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Long count = teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>().eq(Teacher::getDepartmentId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该部门下仍有教师，无法删除");
        }
        departmentMapper.deleteById(id);
        return ApiResponse.ok();
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }
}
