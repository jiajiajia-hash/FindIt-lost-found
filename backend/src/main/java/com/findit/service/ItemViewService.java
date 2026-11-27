package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BizConstants;
import com.findit.entity.Favorite;
import com.findit.entity.FoundItem;
import com.findit.entity.ItemCategory;
import com.findit.entity.ItemImage;
import com.findit.entity.LostItem;
import com.findit.entity.User;
import com.findit.mapper.FavoriteMapper;
import com.findit.mapper.ItemCategoryMapper;
import com.findit.mapper.ItemImageMapper;
import com.findit.mapper.UserMapper;
import com.findit.security.SecurityUtils;
import com.findit.vo.ImageVO;
import com.findit.vo.ItemBriefVO;
import com.findit.vo.ItemVO;
import com.findit.vo.UserBriefVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 将数据库实体组装为前端 VO，并集中执行私密字段脱敏和归属判断。
 */
@Service
@RequiredArgsConstructor
public class ItemViewService {

    private final ItemCategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final ItemImageMapper imageMapper;
    private final FavoriteMapper favoriteMapper;

    public List<ItemVO> toLostItems(List<LostItem> items, Long viewerId, boolean detail) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ItemCategory> categories = loadCategories(items.stream()
                .map(LostItem::getCategoryId).collect(Collectors.toSet()));
        Map<Long, User> users = loadUsers(items.stream().map(LostItem::getUserId).collect(Collectors.toSet()));
        Map<Long, List<ItemImage>> images = loadImages(BizConstants.ItemType.LOST,
                items.stream().map(LostItem::getId).collect(Collectors.toSet()));
        Map<Long, Favorite> favorites = loadFavorites(viewerId, BizConstants.ItemType.LOST,
                items.stream().map(LostItem::getId).collect(Collectors.toSet()));
        boolean admin = SecurityUtils.isAdmin();
        List<ItemVO> result = new ArrayList<>(items.size());
        for (LostItem item : items) {
            ItemVO vo = baseItem(item.getId(), BizConstants.ItemType.LOST, item.getName(),
                    item.getCategoryId(), item.getColor(), item.getLostTime(), item.getLostLocation(),
                    item.getDescription(), item.getFeatures(), item.getContact(), item.getStatus(),
                    item.getCreatedAt(), item.getUserId(), categories, users, images, favorites,
                    viewerId, detail);
            vo.setOwner(viewerId != null && viewerId.equals(item.getUserId()));
            vo.setEditable(vo.getOwner());
            result.add(vo);
        }
        return result;
    }

    public ItemVO toLostItem(LostItem item, Long viewerId, boolean detail) {
        List<ItemVO> list = toLostItems(List.of(item), viewerId, detail);
        return list.get(0);
    }

    public List<ItemVO> toFoundItems(List<FoundItem> items, Long viewerId, boolean detail) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ItemCategory> categories = loadCategories(items.stream()
                .map(FoundItem::getCategoryId).collect(Collectors.toSet()));
        Map<Long, User> users = loadUsers(items.stream().map(FoundItem::getUserId).collect(Collectors.toSet()));
        Map<Long, List<ItemImage>> images = loadImages(BizConstants.ItemType.FOUND,
                items.stream().map(FoundItem::getId).collect(Collectors.toSet()));
        Map<Long, Favorite> favorites = loadFavorites(viewerId, BizConstants.ItemType.FOUND,
                items.stream().map(FoundItem::getId).collect(Collectors.toSet()));
        boolean admin = SecurityUtils.isAdmin();
        List<ItemVO> result = new ArrayList<>(items.size());
        for (FoundItem item : items) {
            ItemVO vo = baseItem(item.getId(), BizConstants.ItemType.FOUND, item.getName(),
                    item.getCategoryId(), item.getColor(), item.getFoundTime(), item.getFoundLocation(),
                    item.getPublicDescription(), item.getPublicFeatures(), item.getContact(), item.getStatus(),
                    item.getCreatedAt(), item.getUserId(), categories, users, images, favorites,
                    viewerId, detail);
            boolean owner = viewerId != null && viewerId.equals(item.getUserId());
            vo.setOwner(owner);
            vo.setEditable(owner);
            // 私密验证特征仅对招领发布者本人和管理员返回，绝不进入公开列表、匹配理由或申请人接口。
            if (detail && (owner || admin)) {
                vo.setPrivateFeatures(item.getPrivateFeatures());
            }
            result.add(vo);
        }
        return result;
    }

    public ItemVO toFoundItem(FoundItem item, Long viewerId, boolean detail) {
        List<ItemVO> list = toFoundItems(List.of(item), viewerId, detail);
        return list.get(0);
    }

    private ItemVO baseItem(Long id, String type, String name, Long categoryId, String color,
                            java.time.LocalDateTime eventTime, String location, String description,
                            String features, String contact, String status, java.time.LocalDateTime createdAt,
                            Long ownerId, Map<Long, ItemCategory> categories, Map<Long, User> users,
                            Map<Long, List<ItemImage>> images, Map<Long, Favorite> favorites,
                            Long viewerId, boolean detail) {
        ItemVO vo = new ItemVO();
        vo.setId(id);
        vo.setType(type);
        vo.setName(name);
        vo.setCategoryId(categoryId);
        ItemCategory category = categories.get(categoryId);
        if (category != null) {
            vo.setCategoryName(category.getName());
            vo.setCategoryIcon(category.getIcon());
            vo.setCategoryColor(category.getColor());
        } else {
            vo.setCategoryName("未分类");
        }
        vo.setColor(color);
        vo.setEventTime(eventTime);
        vo.setLocation(location);
        vo.setDescription(description);
        vo.setFeatures(features);
        vo.setStatus(status);
        vo.setCreatedAt(createdAt);
        vo.setPublisher(UserBriefVO.from(users.get(ownerId)));
        List<ItemImage> itemImages = images.getOrDefault(id, Collections.emptyList());
        vo.setImages(itemImages.stream().map(ImageVO::from).collect(Collectors.toList()));
        vo.setCoverImage(itemImages.isEmpty() ? null : itemImages.get(0).getUrl());
        Favorite favorite = favorites.get(id);
        if (favorite != null) {
            vo.setFavorited(true);
            vo.setFavoriteId(favorite.getId());
        }
        // 联系方式只对登录用户展示，访客可以在登录后查看。
        if (detail && viewerId != null) {
            vo.setContact(contact);
        }
        return vo;
    }

    public List<ItemBriefVO> toLostBriefs(Collection<LostItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ItemCategory> categories = loadCategories(items.stream()
                .map(LostItem::getCategoryId).collect(Collectors.toSet()));
        Map<Long, ItemImage> covers = loadCovers(BizConstants.ItemType.LOST,
                items.stream().map(LostItem::getId).collect(Collectors.toSet()));
        return items.stream().map(item -> {
            ItemBriefVO brief = new ItemBriefVO();
            brief.setId(item.getId());
            brief.setType(BizConstants.ItemType.LOST);
            brief.setName(item.getName());
            brief.setStatus(item.getStatus());
            brief.setColor(item.getColor());
            brief.setEventTime(item.getLostTime());
            brief.setLocation(item.getLostLocation());
            brief.setOwnerId(item.getUserId());
            ItemCategory category = categories.get(item.getCategoryId());
            brief.setCategoryName(category == null ? "未分类" : category.getName());
            ItemImage image = covers.get(item.getId());
            brief.setCoverImage(image == null ? null : image.getUrl());
            return brief;
        }).collect(Collectors.toList());
    }

    public List<ItemBriefVO> toFoundBriefs(Collection<FoundItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ItemCategory> categories = loadCategories(items.stream()
                .map(FoundItem::getCategoryId).collect(Collectors.toSet()));
        Map<Long, ItemImage> covers = loadCovers(BizConstants.ItemType.FOUND,
                items.stream().map(FoundItem::getId).collect(Collectors.toSet()));
        return items.stream().map(item -> {
            ItemBriefVO brief = new ItemBriefVO();
            brief.setId(item.getId());
            brief.setType(BizConstants.ItemType.FOUND);
            brief.setName(item.getName());
            brief.setStatus(item.getStatus());
            brief.setColor(item.getColor());
            brief.setEventTime(item.getFoundTime());
            brief.setLocation(item.getFoundLocation());
            brief.setOwnerId(item.getUserId());
            ItemCategory category = categories.get(item.getCategoryId());
            brief.setCategoryName(category == null ? "未分类" : category.getName());
            ItemImage image = covers.get(item.getId());
            brief.setCoverImage(image == null ? null : image.getUrl());
            return brief;
        }).collect(Collectors.toList());
    }

    public ItemBriefVO toLostBrief(LostItem item) {
        if (item == null) {
            return null;
        }
        return toLostBriefs(List.of(item)).get(0);
    }

    public ItemBriefVO toFoundBrief(FoundItem item) {
        if (item == null) {
            return null;
        }
        return toFoundBriefs(List.of(item)).get(0);
    }

    private Map<Long, ItemCategory> loadCategories(Set<Long> ids) {
        ids.remove(null);
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return categoryMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(ItemCategory::getId, Function.identity()));
    }

    private Map<Long, User> loadUsers(Set<Long> ids) {
        ids.remove(null);
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    private Map<Long, List<ItemImage>> loadImages(String type, Set<Long> itemIds) {
        itemIds.remove(null);
        if (itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ItemImage> images = imageMapper.selectList(Wrappers.<ItemImage>lambdaQuery()
                .eq(ItemImage::getItemType, type)
                .in(ItemImage::getItemId, itemIds)
                .orderByAsc(ItemImage::getSortOrder)
                .orderByAsc(ItemImage::getId));
        return images.stream().collect(Collectors.groupingBy(ItemImage::getItemId));
    }

    private Map<Long, ItemImage> loadCovers(String type, Set<Long> itemIds) {
        Map<Long, List<ItemImage>> grouped = loadImages(type, itemIds);
        return grouped.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().get(0)));
    }

    private Map<Long, Favorite> loadFavorites(Long userId, String type, Set<Long> itemIds) {
        itemIds.remove(null);
        if (userId == null || itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Favorite> favorites = favoriteMapper.selectList(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getItemType, type)
                .in(Favorite::getItemId, itemIds));
        return favorites.stream().collect(Collectors.toMap(Favorite::getItemId, Function.identity(), (a, b) -> a));
    }
}
