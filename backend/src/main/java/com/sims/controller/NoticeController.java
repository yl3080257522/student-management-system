package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.entity.ClassInfo;
import com.sims.entity.Notice;
import com.sims.entity.Student;
import com.sims.mapper.ClassInfoMapper;
import com.sims.mapper.NoticeMapper;
import com.sims.mapper.StudentMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeMapper noticeMapper;
    private final StudentMapper studentMapper;
    private final ClassInfoMapper classInfoMapper;

    @GetMapping
    public ApiResponse<PageResult<Notice>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) String title) {
        LambdaQueryWrapper<Notice> qw = new LambdaQueryWrapper<>();
        if (SecurityUtils.isStudent()) {
            Student self = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getUserId, SecurityUtils.currentUserId()));
            Long myCollegeId = null;
            if (self != null) {
                ClassInfo cls = classInfoMapper.selectById(self.getClassId());
                if (cls != null) {
                    myCollegeId = cls.getCollegeId();
                }
            }
            Long finalCollegeId = myCollegeId;
            qw.and(w -> w.isNull(Notice::getCollegeId).or().eq(finalCollegeId != null, Notice::getCollegeId, finalCollegeId));
        } else if (collegeId != null) {
            qw.and(w -> w.isNull(Notice::getCollegeId).or().eq(Notice::getCollegeId, collegeId));
        }
        qw.like(StringUtils.hasText(title), Notice::getTitle, title)
                .orderByDesc(Notice::getCreatedAt);
        Page<Notice> p = noticeMapper.selectPage(new Page<>(page, size), qw);
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Notice> detail(@PathVariable Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("通知不存在");
        }
        return ApiResponse.ok(notice);
    }

    @PostMapping
    public ApiResponse<Notice> create(@RequestBody Notice body) {
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "学生不能发布通知");
        }
        body.setPublisherId(SecurityUtils.currentUserId());
        if (!StringUtils.hasText(body.getTitle()) || !StringUtils.hasText(body.getContent())) {
            throw new BusinessException("标题和内容不能为空");
        }
        noticeMapper.insert(body);
        return ApiResponse.ok(body);
    }

    @PutMapping("/{id}")
    public ApiResponse<Notice> update(@PathVariable Long id, @RequestBody Notice body) {
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "无权限");
        }
        Notice exist = noticeMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("通知不存在");
        }
        if (!SecurityUtils.isAdmin() && !exist.getPublisherId().equals(SecurityUtils.currentUserId())) {
            throw new BusinessException(403, "只能修改自己发布的通知");
        }
        exist.setTitle(body.getTitle());
        exist.setContent(body.getContent());
        exist.setCollegeId(body.getCollegeId());
        noticeMapper.updateById(exist);
        return ApiResponse.ok(exist);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Notice exist = noticeMapper.selectById(id);
        if (exist == null) {
            return ApiResponse.ok();
        }
        if (!SecurityUtils.isAdmin() && !exist.getPublisherId().equals(SecurityUtils.currentUserId())) {
            throw new BusinessException(403, "只能删除自己发布的通知");
        }
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "无权限");
        }
        noticeMapper.deleteById(id);
        return ApiResponse.ok();
    }
}
