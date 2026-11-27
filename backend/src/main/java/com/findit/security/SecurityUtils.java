package com.findit.security;

import com.findit.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    public static LoginUser requireUser() {
        LoginUser user = currentUserOrNull();
        if (user == null) {
            throw BusinessException.unauthorized("请先登录后再操作");
        }
        return user;
    }

    public static Long currentUserIdOrNull() {
        LoginUser user = currentUserOrNull();
        return user == null ? null : user.getId();
    }

    public static Long requireUserId() {
        return requireUser().getId();
    }

    public static boolean isAdmin() {
        LoginUser user = currentUserOrNull();
        return user != null && "ADMIN".equals(user.getRole());
    }
}
