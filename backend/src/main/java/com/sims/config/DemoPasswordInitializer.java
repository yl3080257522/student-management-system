package com.sims.config;

import com.sims.entity.SysUser;
import com.sims.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** 确保演示账号密码为 admin123（避免 SQL 中 BCrypt 哈希不一致） */
@Component
@RequiredArgsConstructor
public class DemoPasswordInitializer implements ApplicationRunner {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        String encoded = passwordEncoder.encode("admin123");
        List<SysUser> users = sysUserMapper.selectList(null);
        for (SysUser user : users) {
            if (!passwordEncoder.matches("admin123", user.getPassword())) {
                user.setPassword(encoded);
                sysUserMapper.updateById(user);
            }
        }
    }
}
