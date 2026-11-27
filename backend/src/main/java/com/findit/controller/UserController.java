package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.dto.ChangePasswordRequest;
import com.findit.dto.UpdateProfileRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.UserService;
import com.findit.vo.UserStatsVO;
import com.findit.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.success(userService.getMe(SecurityUtils.requireUserId()));
    }

    @PutMapping("/me")
    public ApiResponse<UserVO> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.success("资料已更新",
                userService.updateProfile(SecurityUtils.requireUserId(), request));
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(SecurityUtils.requireUserId(), request);
        return ApiResponse.success();
    }

    @GetMapping("/me/stats")
    public ApiResponse<UserStatsVO> stats() {
        return ApiResponse.success(userService.stats(SecurityUtils.requireUserId()));
    }
}
