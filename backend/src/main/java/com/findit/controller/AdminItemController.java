package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.common.PageResult;
import com.findit.dto.ItemStatusRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.AdminService;
import com.findit.vo.ItemVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminItemController {

    private final AdminService adminService;

    @GetMapping("/lost")
    public ApiResponse<PageResult<ItemVO>> lost(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(adminService.adminLost(keyword, categoryId, status,
                page, size, SecurityUtils.requireUserId()));
    }

    @PutMapping("/lost/{id}/status")
    public ApiResponse<Void> updateLostStatus(@PathVariable Long id,
                                              @Valid @RequestBody ItemStatusRequest request) {
        adminService.updateLostStatus(id, request.getStatus(), SecurityUtils.requireUserId());
        return ApiResponse.success();
    }

    @DeleteMapping("/lost/{id}")
    public ApiResponse<Void> deleteLost(@PathVariable Long id) {
        adminService.deleteLost(id, SecurityUtils.requireUserId());
        return ApiResponse.success();
    }

    @GetMapping("/found")
    public ApiResponse<PageResult<ItemVO>> found(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(adminService.adminFound(keyword, categoryId, status,
                page, size, SecurityUtils.requireUserId()));
    }

    @PutMapping("/found/{id}/status")
    public ApiResponse<Void> updateFoundStatus(@PathVariable Long id,
                                               @Valid @RequestBody ItemStatusRequest request) {
        adminService.updateFoundStatus(id, request.getStatus(), SecurityUtils.requireUserId());
        return ApiResponse.success();
    }

    @DeleteMapping("/found/{id}")
    public ApiResponse<Void> deleteFound(@PathVariable Long id) {
        adminService.deleteFound(id, SecurityUtils.requireUserId());
        return ApiResponse.success();
    }
}
