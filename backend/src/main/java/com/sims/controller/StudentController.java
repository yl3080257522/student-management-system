package com.sims.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.common.ApiResponse;
import com.sims.common.BusinessException;
import com.sims.common.PageResult;
import com.sims.dto.StudentVO;
import com.sims.entity.ClassInfo;
import com.sims.entity.Student;
import com.sims.entity.SysUser;
import com.sims.mapper.ClassInfoMapper;
import com.sims.mapper.StudentMapper;
import com.sims.mapper.SysUserMapper;
import com.sims.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentMapper studentMapper;
    private final SysUserMapper sysUserMapper;
    private final ClassInfoMapper classInfoMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public ApiResponse<PageResult<StudentVO>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer grade,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long universityId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Long divisionId) {
        if (SecurityUtils.isStudent()) {
            throw new BusinessException(403, "学生无权查看全部学生列表");
        }
        IPage<StudentVO> p = studentMapper.selectStudentPage(new Page<>(page, size),
                studentNo, name, gender, grade, classId, collegeId, universityId, majorId, divisionId);
        return ApiResponse.ok(new PageResult<>(p.getTotal(), p.getRecords()));
    }

    @GetMapping("/me/profile")
    public ApiResponse<StudentVO> me() {
        if (!SecurityUtils.isStudent()) {
            throw new BusinessException("仅学生可访问");
        }
        return ApiResponse.ok(findStudentVo(currentStudent().getId()));
    }

    /**
     * 生成下一位学号：共9位 = 入学年级4位 + 班级码3位 + 班内序号2位
     */
    @GetMapping("/next-no")
    public ApiResponse<Map<String, Object>> nextStudentNo(
            @RequestParam Long classId,
            @RequestParam(required = false) Integer grade) {
        requireAdminOrTeacher();
        ClassInfo classInfo = classInfoMapper.selectById(classId);
        if (classInfo == null) {
            throw new BusinessException("班级不存在");
        }
        int year = grade != null ? grade : classInfo.getGrade();
        String studentNo = generateStudentNo(classId, year);
        return ApiResponse.ok(Map.of(
                "studentNo", studentNo,
                "grade", year,
                "rule", "9位=学年4位+班级3位+个人序号2位"
        ));
    }

    @GetMapping("/{id}")
    public ApiResponse<StudentVO> detail(@PathVariable Long id) {
        if (SecurityUtils.isStudent()) {
            Student self = currentStudent();
            if (!self.getId().equals(id)) {
                throw new BusinessException(403, "只能查看本人信息");
            }
        }
        return ApiResponse.ok(findStudentVo(id));
    }

    @PostMapping
    public ApiResponse<Student> create(@RequestBody Map<String, Object> body) {
        requireAdmin();
        Student student = mapStudent(body, true);
        if (studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, student.getStudentNo())) > 0) {
            throw new BusinessException("学号已存在");
        }
        String username = body.get("username") == null ? student.getStudentNo() : body.get("username").toString();
        String password = body.get("password") == null ? "admin123" : body.get("password").toString();
        if (sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)) > 0) {
            throw new BusinessException("登录账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("STUDENT");
        user.setRealName(student.getName());
        user.setStatus(1);
        sysUserMapper.insert(user);
        student.setUserId(user.getId());
        studentMapper.insert(student);
        return ApiResponse.ok(student);
    }

    @PutMapping("/{id}")
    public ApiResponse<Student> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        requireAdmin();
        Student student = mapStudent(body, false);
        student.setId(id);
        // 编辑时不改学号
        Student exist = studentMapper.selectById(id);
        if (exist != null) {
            student.setStudentNo(exist.getStudentNo());
        }
        studentMapper.updateById(student);
        return ApiResponse.ok(studentMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        requireAdmin();
        Student student = studentMapper.selectById(id);
        if (student == null) {
            return ApiResponse.ok();
        }
        studentMapper.deleteById(id);
        if (student.getUserId() != null) {
            sysUserMapper.deleteById(student.getUserId());
        }
        return ApiResponse.ok();
    }

    private String generateStudentNo(Long classId, int year) {
        String prefix = String.format("%04d%03d", year, classId % 1000);
        List<Student> exists = studentMapper.selectList(new LambdaQueryWrapper<Student>()
                .likeRight(Student::getStudentNo, prefix)
                .orderByDesc(Student::getStudentNo));
        int nextSeq = 1;
        if (!exists.isEmpty()) {
            String last = exists.get(0).getStudentNo();
            if (last != null && last.length() >= 9) {
                try {
                    nextSeq = Integer.parseInt(last.substring(7, 9)) + 1;
                } catch (NumberFormatException ignored) {
                    nextSeq = exists.size() + 1;
                }
            } else {
                nextSeq = exists.size() + 1;
            }
        }
        if (nextSeq > 99) {
            throw new BusinessException("该班级当年学号序号已满（最多99人）");
        }
        return prefix + String.format("%02d", nextSeq);
    }

    private StudentVO findStudentVo(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        IPage<StudentVO> result = studentMapper.selectStudentPage(new Page<>(1, 1),
                student.getStudentNo(), null, null, null, null, null, null, null, null);
        if (result.getRecords().isEmpty()) {
            throw new BusinessException("学生不存在");
        }
        return result.getRecords().get(0);
    }

    private Student currentStudent() {
        Student self = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getUserId, SecurityUtils.currentUserId()));
        if (self == null) {
            throw new BusinessException("未绑定学生档案");
        }
        return self;
    }

    private Student mapStudent(Map<String, Object> body, boolean creating) {
        Student s = new Student();
        if (body.get("classId") != null) {
            s.setClassId(Long.valueOf(body.get("classId").toString()));
        }
        if (body.get("name") != null) {
            s.setName(body.get("name").toString());
        }
        if (body.get("gender") != null) {
            s.setGender(body.get("gender").toString());
        }
        if (body.get("grade") != null) {
            s.setGrade(Integer.valueOf(body.get("grade").toString()));
        }
        if (body.get("phone") != null) {
            s.setPhone(body.get("phone").toString());
        }
        if (s.getClassId() == null || !StringUtils.hasText(s.getName())) {
            throw new BusinessException("姓名、班级不能为空");
        }
        ClassInfo classInfo = classInfoMapper.selectById(s.getClassId());
        if (classInfo == null) {
            throw new BusinessException("班级不存在");
        }
        if (s.getGrade() == null) {
            s.setGrade(classInfo.getGrade());
        }
        String studentNo = body.get("studentNo") == null ? null : body.get("studentNo").toString().trim();
        if (!StringUtils.hasText(studentNo)) {
            if (!creating) {
                throw new BusinessException("学号不能为空");
            }
            studentNo = generateStudentNo(s.getClassId(), s.getGrade());
        }
        if (creating && !studentNo.matches("\\d{9}")) {
            throw new BusinessException("学号须为9位数字：学年4位+班级3位+个人序号2位");
        }
        s.setStudentNo(studentNo);
        return s;
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }

    private void requireAdminOrTeacher() {
        if (!SecurityUtils.isAdmin() && !SecurityUtils.isTeacher()) {
            throw new BusinessException(403, "无权限");
        }
    }
}
