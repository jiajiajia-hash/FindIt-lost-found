package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.common.PageResult;
import com.findit.security.SecurityUtils;
import com.findit.service.MatchService;
import com.findit.vo.MatchConfigVO;
import com.findit.vo.MatchVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @GetMapping
    public ApiResponse<PageResult<MatchVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(matchService.listForUser(SecurityUtils.requireUserId(), page, size));
    }

    @GetMapping("/config")
    public ApiResponse<MatchConfigVO> config() {
        return ApiResponse.success(matchService.config());
    }

    @GetMapping("/item/{type}/{itemId}")
    public ApiResponse<List<MatchVO>> byItem(@PathVariable String type, @PathVariable Long itemId) {
        return ApiResponse.success(matchService.listForItem(type.toUpperCase(),
                itemId, SecurityUtils.requireUserId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<MatchVO> detail(@PathVariable Long id) {
        return ApiResponse.success(matchService.get(id, SecurityUtils.requireUserId()));
    }

    @PostMapping("/recalculate")
    public ApiResponse<Void> recalculate() {
        matchService.recalculateForUser(SecurityUtils.requireUserId());
        return ApiResponse.success("匹配结果已重新计算", null);
    }
}
