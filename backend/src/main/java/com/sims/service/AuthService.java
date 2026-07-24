package com.sims.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sims.common.BusinessException;
import com.sims.dto.LoginRequest;
import com.sims.dto.LoginResponse;
import com.sims.dto.PasswordChangeRequest;
import com.sims.entity.Student;
import com.sims.entity.SysUser;
import com.sims.entity.Teacher;
import com.sims.mapper.StudentMapper;
import com.sims.mapper.SysUserMapper;
import com.sims.mapper.TeacherMapper;
import com.sims.security.JwtUtil;
import com.sims.security.SecurityUtils;
import com.sims.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final SysUserMapper sysUserMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        UserDetailsServiceImpl.LoginUser loginUser = (UserDetailsServiceImpl.LoginUser) authentication.getPrincipal();
        SysUser user = loginUser.getSysUser();
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Long profileId = resolveProfileId(user);
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .role(user.getRole())
                .profileId(profileId)
                .build();
    }

    public LoginResponse current() {
        SysUser user = SecurityUtils.currentUser();
        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .role(user.getRole())
                .profileId(resolveProfileId(user))
                .build();
    }

    public void changePassword(PasswordChangeRequest request) {
        SysUser user = sysUserMapper.selectById(SecurityUtils.currentUserId());
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        sysUserMapper.updateById(user);
    }

    private Long resolveProfileId(SysUser user) {
        if ("STUDENT".equals(user.getRole())) {
            Student s = studentMapper.selectOne(new LambdaQueryWrapper<Student>().eq(Student::getUserId, user.getId()));
            return s == null ? null : s.getId();
        }
        if ("TEACHER".equals(user.getRole())) {
            Teacher t = teacherMapper.selectOne(new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, user.getId()));
            return t == null ? null : t.getId();
        }
        return null;
    }
}
