package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.entity.Division;
import com.sims.entity.Major;
import com.sims.mapper.DivisionMapper;
import com.sims.mapper.MajorMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/divisions")
@RequiredArgsConstructor
public class DivisionController {

    private final DivisionMapper divisionMapper;
    private final MajorMapper majorMapper;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/all")
    public ApiResponse<List<Division>> all(
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) String code) {
        return ApiResponse.ok(divisionMapper.selectList(new LambdaQueryWrapper<Division>()
                .eq(collegeId != null, Division::getCollegeId, collegeId)
                .eq(StringUtils.hasText(code), Division::getCode, code)
                .orderByAsc(Division::getCollegeId)
                .orderByAsc(Division::getCode)));
    }

    @GetMapping("/{id}")
    public ApiResponse<Division> get(@PathVariable Long id) {
        Division d = divisionMapper.selectById(id);
        if (d == null) {
            throw new BusinessException("学部不存在");
        }
        return ApiResponse.ok(d);
    }

    @GetMapping("/summary")
    public ApiResponse<List<Map<String, Object>>> summary(@RequestParam Long collegeId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT d.id, d.college_id AS collegeId, d.name, d.code, d.program_years AS programYears,
                       (SELECT COUNT(*) FROM major m WHERE m.division_id = d.id) AS majorCount,
                       (SELECT COUNT(*) FROM class_info c WHERE c.division_id = d.id) AS classCount,
                       (SELECT COUNT(*) FROM student s
                          JOIN class_info c ON s.class_id = c.id
                         WHERE c.division_id = d.id) AS studentCount
                FROM division d
                WHERE d.college_id = ?
                ORDER BY d.code
                """, collegeId);
        return ApiResponse.ok(rows);
    }

    @PostMapping
    public ApiResponse<Division> create(@RequestBody Division body) {
        requireAdmin();
        if (body.getCollegeId() == null || !StringUtils.hasText(body.getName()) || !StringUtils.hasText(body.getCode())) {
            throw new BusinessException("学院、学部名称、代码不能为空");
        }
        if (body.getProgramYears() == null) {
            body.setProgramYears("PG".equalsIgnoreCase(body.getCode()) ? 3 : 4);
        }
        divisionMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Long count = majorMapper.selectCount(new LambdaQueryWrapper<Major>().eq(Major::getDivisionId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该学部下仍有专业，无法删除");
        }
        divisionMapper.deleteById(id);
        return ApiResponse.ok();
    }

    /** 确保学院具备本科生学部与研究生学部 */
    public static void ensureDefaultDivisions(DivisionMapper mapper, Long collegeId) {
        ensureOne(mapper, collegeId, "UG", "本科生学部", 4);
        ensureOne(mapper, collegeId, "PG", "研究生学部", 3);
    }

    private static void ensureOne(DivisionMapper mapper, Long collegeId, String code, String name, int years) {
        Long cnt = mapper.selectCount(new LambdaQueryWrapper<Division>()
                .eq(Division::getCollegeId, collegeId)
                .eq(Division::getCode, code));
        if (cnt == null || cnt == 0) {
            Division d = new Division();
            d.setCollegeId(collegeId);
            d.setCode(code);
            d.setName(name);
            d.setProgramYears(years);
            mapper.insert(d);
        }
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }
}
