package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.common.PageResult;
import com.findit.dto.FavoriteRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.FavoriteService;
import com.findit.vo.FavoriteVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping
    public ApiResponse<FavoriteVO> add(@Valid @RequestBody FavoriteRequest request) {
        return ApiResponse.success("收藏成功", favoriteService.add(request, SecurityUtils.requireUserId()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> remove(@PathVariable Long id) {
        favoriteService.remove(id, SecurityUtils.requireUserId());
        return ApiResponse.success();
    }

    @GetMapping
    public ApiResponse<PageResult<FavoriteVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.success(favoriteService.list(SecurityUtils.requireUserId(), page, size));
    }
}
