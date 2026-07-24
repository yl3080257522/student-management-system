package com.sims.security;

import com.sims.common.BusinessException;
import com.sims.entity.SysUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    public static SysUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetailsServiceImpl.LoginUser loginUser)) {
            throw new BusinessException(401, "未登录");
        }
        return loginUser.getSysUser();
    }

    public static Long currentUserId() {
        return currentUser().getId();
    }

    public static String currentRole() {
        return currentUser().getRole();
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(currentRole());
    }

    public static boolean isTeacher() {
        return "TEACHER".equals(currentRole());
    }

    public static boolean isStudent() {
        return "STUDENT".equals(currentRole());
    }
}
