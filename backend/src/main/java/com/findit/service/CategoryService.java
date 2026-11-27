package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BusinessException;
import com.findit.dto.CategoryRequest;
import com.findit.entity.ItemCategory;
import com.findit.mapper.ItemCategoryMapper;
import com.findit.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ItemCategoryMapper categoryMapper;

    public List<CategoryVO> listPublic() {
        return categoryMapper.selectList(Wrappers.<ItemCategory>lambdaQuery()
                        .eq(ItemCategory::getStatus, 1)
                        .orderByAsc(ItemCategory::getSortOrder)
                        .orderByAsc(ItemCategory::getId))
                .stream().map(CategoryVO::from).toList();
    }

    public List<CategoryVO> listAll() {
        return categoryMapper.selectList(Wrappers.<ItemCategory>lambdaQuery()
                        .orderByAsc(ItemCategory::getSortOrder)
                        .orderByAsc(ItemCategory::getId))
                .stream().map(CategoryVO::from).toList();
    }

    public ItemCategory requireActive(Long id) {
        ItemCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw BusinessException.badRequest("所选分类不存在");
        }
        if (!Integer.valueOf(1).equals(category.getStatus())) {
            throw BusinessException.badRequest("所选分类已停用");
        }
        return category;
    }

    public ItemCategory get(Long id) {
        ItemCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw BusinessException.notFound("分类不存在");
        }
        return category;
    }

    @Transactional
    public CategoryVO create(CategoryRequest request) {
        ensureNameAvailable(request.getName().trim(), null);
        validateColor(request.getColor());
        ItemCategory category = new ItemCategory();
        apply(category, request);
        category.setDeleted(0);
        categoryMapper.insert(category);
        return CategoryVO.from(category);
    }

    @Transactional
    public CategoryVO update(Long id, CategoryRequest request) {
        ItemCategory category = get(id);
        ensureNameAvailable(request.getName().trim(), id);
        validateColor(request.getColor());
        apply(category, request);
        categoryMapper.updateById(category);
        return CategoryVO.from(category);
    }

    private void apply(ItemCategory category, CategoryRequest request) {
        category.setName(request.getName().trim());
        category.setIcon(StringUtils.hasText(request.getIcon()) ? request.getIcon().trim() : "Package");
        category.setColor(StringUtils.hasText(request.getColor()) ? request.getColor().trim() : "#7568E8");
        category.setSortOrder(request.getSortOrder());
        category.setStatus(request.getStatus());
    }

    private void ensureNameAvailable(String name, Long excludeId) {
        var wrapper = Wrappers.<ItemCategory>lambdaQuery().eq(ItemCategory::getName, name);
        if (excludeId != null) {
            wrapper.ne(ItemCategory::getId, excludeId);
        }
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw BusinessException.conflict("分类名称已存在");
        }
    }

    private void validateColor(String color) {
        if (StringUtils.hasText(color) && !color.matches("^#[0-9a-fA-F]{6}$")) {
            throw BusinessException.badRequest("分类颜色需使用 #RRGGBB 格式");
        }
    }
}
