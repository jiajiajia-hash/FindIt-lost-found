package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.common.PageResult;
import com.findit.dto.CreateClaimRequest;
import com.findit.dto.ReviewClaimRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.ClaimService;
import com.findit.vo.ClaimVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    public ApiResponse<ClaimVO> create(@Valid @RequestBody CreateClaimRequest request) {
        return ApiResponse.success("认领申请已提交",
                claimService.create(request, SecurityUtils.requireUserId()));
    }

    @GetMapping("/my")
    public ApiResponse<PageResult<ClaimVO>> my(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(claimService.myClaims(SecurityUtils.requireUserId(), page, size, status));
    }

    @GetMapping("/received")
    public ApiResponse<PageResult<ClaimVO>> received(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(claimService.receivedClaims(SecurityUtils.requireUserId(), page, size, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<ClaimVO> detail(@PathVariable Long id) {
        return ApiResponse.success(claimService.get(id, SecurityUtils.requireUserId()));
    }

    @PutMapping("/{id}/review")
    public ApiResponse<ClaimVO> review(@PathVariable Long id,
                                       @Valid @RequestBody ReviewClaimRequest request) {
        return ApiResponse.success("审核完成",
                claimService.review(id, request, SecurityUtils.requireUserId()));
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<ClaimVO> cancel(@PathVariable Long id) {
        return ApiResponse.success("认领申请已取消",
                claimService.cancel(id, SecurityUtils.requireUserId()));
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<ClaimVO> complete(@PathVariable Long id) {
        return ApiResponse.success("交接已完成",
                claimService.complete(id, SecurityUtils.requireUserId()));
    }
}
