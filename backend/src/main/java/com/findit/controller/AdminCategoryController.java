package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.dto.CategoryRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.CategoryService;
import com.findit.service.OperationLogService;
import com.findit.vo.CategoryVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<CategoryVO>> list() {
        return ApiResponse.success(categoryService.listAll());
    }

    @PostMapping
    public ApiResponse<CategoryVO> create(@Valid @RequestBody CategoryRequest request) {
        CategoryVO category = categoryService.create(request);
        operationLogService.log(SecurityUtils.requireUserId(), "CATEGORY_CREATE",
                "CATEGORY", category.getId(), "新增分类「" + category.getName() + "」");
        return ApiResponse.success("分类已创建", category);
    }

    @PutMapping("/{id}")
    public ApiResponse<CategoryVO> update(@PathVariable Long id,
                                          @Valid @RequestBody CategoryRequest request) {
        CategoryVO category = categoryService.update(id, request);
        operationLogService.log(SecurityUtils.requireUserId(), "CATEGORY_UPDATE",
                "CATEGORY", id, "修改分类「" + category.getName() + "」");
        return ApiResponse.success("分类已更新", category);
    }
}
