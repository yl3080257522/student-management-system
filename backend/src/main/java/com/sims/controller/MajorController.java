package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.ClassInfo;
import com.sims.entity.Division;
import com.sims.entity.Major;
import com.sims.mapper.ClassInfoMapper;
import com.sims.mapper.DivisionMapper;
import com.sims.mapper.MajorMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/majors")
@RequiredArgsConstructor
public class MajorController {

    private final MajorMapper majorMapper;
    private final ClassInfoMapper classInfoMapper;
    private final DivisionMapper divisionMapper;

    @GetMapping
    public ApiResponse<PageResult<Major>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) String name) {
        Page<Major> p = majorMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Major>()
                        .eq(collegeId != null, Major::getCollegeId, collegeId)
                        .eq(divisionId != null, Major::getDivisionId, divisionId)
                        .like(StringUtils.hasText(name), Major::getName, name)
                        .orderByDesc(Major::getId));
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/all")
    public ApiResponse<List<Major>> all(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long divisionId) {
        return ApiResponse.ok(majorMapper.selectList(new LambdaQueryWrapper<Major>()
                .eq(collegeId != null, Major::getCollegeId, collegeId)
                .eq(divisionId != null, Major::getDivisionId, divisionId)
                .orderByAsc(Major::getId)));
    }

    @PostMapping
    public ApiResponse<Major> create(@RequestBody Major body) {
        requireAdmin();
        fillDivision(body);
        majorMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<Major> update(@PathVariable Long id, @RequestBody Major body) {
        requireAdmin();
        body.setId(id);
        fillDivision(body);
        majorMapper.updateById(body);
        return ApiResponse.ok(body);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Long count = classInfoMapper.selectCount(new LambdaQueryWrapper<ClassInfo>().eq(ClassInfo::getMajorId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该专业下仍有班级，无法删除");
        }
        majorMapper.deleteById(id);
        return ApiResponse.ok();
    }

    private void fillDivision(Major body) {
        if (body.getCollegeId() == null) {
            throw new BusinessException("学院不能为空");
        }
        DivisionController.ensureDefaultDivisions(divisionMapper, body.getCollegeId());
        if (body.getDivisionId() == null) {
            Division ug = divisionMapper.selectOne(new LambdaQueryWrapper<Division>()
                    .eq(Division::getCollegeId, body.getCollegeId())
                    .eq(Division::getCode, "UG"));
            if (ug == null) {
                throw new BusinessException("本科生学部不存在");
            }
            body.setDivisionId(ug.getId());
        } else {
            Division d = divisionMapper.selectById(body.getDivisionId());
            if (d == null || !d.getCollegeId().equals(body.getCollegeId())) {
                throw new BusinessException("学部与学院不匹配");
            }
        }
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }
}
