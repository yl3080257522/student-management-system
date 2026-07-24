package com.sims.security;

import com.sims.entity.SysUser;
import com.sims.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username));
        if (user == null || user.getStatus() != null && user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户不存在或已禁用");
        }
        return new LoginUser(user, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())));
    }

    public static class LoginUser extends User {
        private final SysUser sysUser;

        public LoginUser(SysUser sysUser, List<SimpleGrantedAuthority> authorities) {
            super(sysUser.getUsername(), sysUser.getPassword(), authorities);
            this.sysUser = sysUser;
        }

        public SysUser getSysUser() {
            return sysUser;
        }
    }
}
