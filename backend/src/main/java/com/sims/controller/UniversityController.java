package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.College;
import com.sims.entity.University;
import com.sims.mapper.CollegeMapper;
import com.sims.mapper.UniversityMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/universities")
@RequiredArgsConstructor
public class UniversityController {

    private final UniversityMapper universityMapper;
    private final CollegeMapper collegeMapper;

    @GetMapping
    public ApiResponse<PageResult<University>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String name) {
        Page<University> p = universityMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<University>()
                        .like(StringUtils.hasText(name), University::getName, name)
                        .orderByDesc(University::getId));
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<University>> all() {
        return ApiResponse.ok(universityMapper.selectList(new LambdaQueryWrapper<University>().orderByAsc(University::getId)));
    }

    @GetMapping("/{id}")
    public ApiResponse<University> get(@PathVariable Long id) {
        return ApiResponse.ok(universityMapper.selectById(id));
    }

    @PostMapping
    public ApiResponse<University> create(@RequestBody University body) {
        requireAdmin();
        universityMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<University> update(@PathVariable Long id, @RequestBody University body) {
        requireAdmin();
        body.setId(id);
        universityMapper.updateById(body);
        return ApiResponse.ok(body);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Long count = collegeMapper.selectCount(new LambdaQueryWrapper<College>().eq(College::getUniversityId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该院校下仍有学院，无法删除");
        }
        universityMapper.deleteById(id);
        return ApiResponse.ok();
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }
}
