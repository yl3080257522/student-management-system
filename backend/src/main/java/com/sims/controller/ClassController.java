package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.ClassInfo;
import com.sims.entity.Division;
import com.sims.entity.Major;
import com.sims.entity.Student;
import com.sims.mapper.ClassInfoMapper;
import com.sims.mapper.DivisionMapper;
import com.sims.mapper.MajorMapper;
import com.sims.mapper.StudentMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassInfoMapper classInfoMapper;
    private final StudentMapper studentMapper;
    private final MajorMapper majorMapper;
    private final DivisionMapper divisionMapper;

    @GetMapping
    public ApiResponse<PageResult<ClassInfo>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Integer grade,
            @RequestParam(required = false) String name) {
        Page<ClassInfo> p = classInfoMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ClassInfo>()
                        .eq(collegeId != null, ClassInfo::getCollegeId, collegeId)
                        .eq(divisionId != null, ClassInfo::getDivisionId, divisionId)
                        .eq(majorId != null, ClassInfo::getMajorId, majorId)
                        .eq(grade != null, ClassInfo::getGrade, grade)
                        .like(StringUtils.hasText(name), ClassInfo::getName, name)
                        .orderByDesc(ClassInfo::getId));
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<ClassInfo>> all(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Integer grade) {
        return ApiResponse.ok(classInfoMapper.selectList(new LambdaQueryWrapper<ClassInfo>()
                .eq(collegeId != null, ClassInfo::getCollegeId, collegeId)
                .eq(divisionId != null, ClassInfo::getDivisionId, divisionId)
                .eq(majorId != null, ClassInfo::getMajorId, majorId)
                .eq(grade != null, ClassInfo::getGrade, grade)
                .orderByAsc(ClassInfo::getId)));
    }

    @PostMapping
    public ApiResponse<ClassInfo> create(@RequestBody ClassInfo body) {
        requireAdmin();
        fillDivision(body);
        classInfoMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<ClassInfo> update(@PathVariable Long id, @RequestBody ClassInfo body) {
        requireAdmin();
        body.setId(id);
        fillDivision(body);
        classInfoMapper.updateById(body);
        return ApiResponse.ok(body);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Long count = studentMapper.selectCount(new LambdaQueryWrapper<Student>().eq(Student::getClassId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该班级下仍有学生，无法删除");
        }
        classInfoMapper.deleteById(id);
        return ApiResponse.ok();
    }

    private void fillDivision(ClassInfo body) {
        if (body.getCollegeId() == null || body.getMajorId() == null) {
            throw new BusinessException("学院、专业不能为空");
        }
        Major major = majorMapper.selectById(body.getMajorId());
        if (major == null) {
            throw new BusinessException("专业不存在");
        }
        DivisionController.ensureDefaultDivisions(divisionMapper, body.getCollegeId());
        if (body.getDivisionId() == null) {
            body.setDivisionId(major.getDivisionId());
        }
        Division d = divisionMapper.selectById(body.getDivisionId());
        if (d == null || !d.getCollegeId().equals(body.getCollegeId())) {
            throw new BusinessException("学部与学院不匹配");
        }
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }
}
