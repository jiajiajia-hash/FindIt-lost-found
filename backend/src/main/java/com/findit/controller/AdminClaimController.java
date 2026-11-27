package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.common.PageResult;
import com.findit.dto.AdminResolveClaimRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.ClaimService;
import com.findit.vo.ClaimVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/claims")
@RequiredArgsConstructor
public class AdminClaimController {

    private final ClaimService claimService;

    @GetMapping
    public ApiResponse<PageResult<ClaimVO>> list(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(claimService.adminList(page, size, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<ClaimVO> detail(@PathVariable Long id) {
        return ApiResponse.success(claimService.get(id, SecurityUtils.requireUserId()));
    }

    @PutMapping("/{id}/resolve")
    public ApiResponse<ClaimVO> resolve(@PathVariable Long id,
                                        @Valid @RequestBody AdminResolveClaimRequest request) {
        return ApiResponse.success("处理完成",
                claimService.adminResolve(id, request, SecurityUtils.requireUserId()));
    }
}
