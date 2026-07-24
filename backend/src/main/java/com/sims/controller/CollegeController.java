package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.College;
import com.sims.entity.Division;
import com.sims.entity.Major;
import com.sims.mapper.CollegeMapper;
import com.sims.mapper.DivisionMapper;
import com.sims.mapper.MajorMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/colleges")
@RequiredArgsConstructor
public class CollegeController {

    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final DivisionMapper divisionMapper;

    @GetMapping
    public ApiResponse<PageResult<College>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long universityId,
            @RequestParam(required = false) String name) {
        Page<College> p = collegeMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<College>()
                        .eq(universityId != null, College::getUniversityId, universityId)
                        .like(StringUtils.hasText(name), College::getName, name)
                        .orderByDesc(College::getId));
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<College>> all(@RequestParam(required = false) Long universityId) {
        return ApiResponse.ok(collegeMapper.selectList(new LambdaQueryWrapper<College>()
                .eq(universityId != null, College::getUniversityId, universityId)
                .orderByAsc(College::getId)));
    }

    @GetMapping("/{id}")
    public ApiResponse<College> get(@PathVariable Long id) {
        College college = collegeMapper.selectById(id);
        if (college == null) {
            throw new BusinessException("学院不存在");
        }
        return ApiResponse.ok(college);
    }

    @PostMapping
    public ApiResponse<College> create(@RequestBody College body) {
        requireAdmin();
        collegeMapper.insert(body);
        DivisionController.ensureDefaultDivisions(divisionMapper, body.getId());
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<College> update(@PathVariable Long id, @RequestBody College body) {
        requireAdmin();
        body.setId(id);
        collegeMapper.updateById(body);
        return ApiResponse.ok(body);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Long count = majorMapper.selectCount(new LambdaQueryWrapper<Major>().eq(Major::getCollegeId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该学院下仍有专业，无法删除");
        }
        divisionMapper.delete(new LambdaQueryWrapper<Division>().eq(Division::getCollegeId, id));
        collegeMapper.deleteById(id);
        return ApiResponse.ok();
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }
}
