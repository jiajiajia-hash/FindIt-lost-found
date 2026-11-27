package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.common.PageResult;
import com.findit.dto.FoundItemRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.FoundItemService;
import com.findit.vo.ItemVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/found")
@RequiredArgsConstructor
public class FoundItemController {

    private final FoundItemService foundItemService;

    @GetMapping
    public ApiResponse<PageResult<ItemVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "latest") String sort,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.success(foundItemService.list(keyword, categoryId, color, location, status,
                sort, startTime, endTime, page, size, null, SecurityUtils.currentUserIdOrNull()));
    }

    @GetMapping("/my")
    public ApiResponse<PageResult<ItemVO>> my(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.requireUserId();
        return ApiResponse.success(foundItemService.list(null, null, null, null, status,
                "latest", null, null, page, size, userId, userId));
    }

    @GetMapping("/{id}")
    public ApiResponse<ItemVO> detail(@PathVariable Long id) {
        return ApiResponse.success(foundItemService.getDetail(id, SecurityUtils.currentUserIdOrNull()));
    }

    @PostMapping
    public ApiResponse<ItemVO> create(@Valid @RequestBody FoundItemRequest request) {
        return ApiResponse.success("发布成功", foundItemService.create(request, SecurityUtils.requireUserId()));
    }

    @PutMapping("/{id}")
    public ApiResponse<ItemVO> update(@PathVariable Long id, @Valid @RequestBody FoundItemRequest request) {
        return ApiResponse.success("修改成功", foundItemService.update(id, request, SecurityUtils.requireUserId()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        foundItemService.delete(id, SecurityUtils.requireUserId());
        return ApiResponse.success();
    }
}
