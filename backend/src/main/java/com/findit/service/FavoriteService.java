package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.dto.FavoriteRequest;
import com.findit.entity.Favorite;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import com.findit.mapper.FavoriteMapper;
import com.findit.mapper.FoundItemMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.vo.FavoriteVO;
import com.findit.vo.ItemBriefVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final LostItemMapper lostItemMapper;
    private final FoundItemMapper foundItemMapper;
    private final ItemViewService itemViewService;

    @Transactional
    public FavoriteVO add(FavoriteRequest request, Long userId) {
        validateItemExists(request.getItemType(), request.getItemId());
        Favorite existing = favoriteMapper.selectOne(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getItemType, request.getItemType())
                .eq(Favorite::getItemId, request.getItemId())
                .last("LIMIT 1"));
        if (existing != null) {
            return toVO(existing);
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setItemType(request.getItemType());
        favorite.setItemId(request.getItemId());
        favoriteMapper.insert(favorite);
        return toVO(favoriteMapper.selectById(favorite.getId()));
    }

    @Transactional
    public void remove(Long favoriteId, Long userId) {
        Favorite favorite = favoriteMapper.selectById(favoriteId);
        if (favorite == null) {
            throw BusinessException.notFound("收藏记录不存在");
        }
        if (!userId.equals(favorite.getUserId())) {
            throw BusinessException.forbidden("不能删除他人的收藏");
        }
        favoriteMapper.deleteById(favoriteId);
    }

    public PageResult<FavoriteVO> list(Long userId, int page, int size) {
        page = Math.max(1, page);
        size = Math.min(50, Math.max(1, size));
        Page<Favorite> pageData = favoriteMapper.selectPage(new Page<>(page, size),
                Wrappers.<Favorite>lambdaQuery()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreatedAt)
                        .orderByDesc(Favorite::getId));
        List<Favorite> favorites = pageData.getRecords();
        if (favorites.isEmpty()) {
            return PageResult.of(pageData, Collections.emptyList());
        }
        Set<Long> lostIds = favorites.stream()
                .filter(f -> BizConstants.ItemType.LOST.equals(f.getItemType()))
                .map(Favorite::getItemId).collect(Collectors.toSet());
        Set<Long> foundIds = favorites.stream()
                .filter(f -> BizConstants.ItemType.FOUND.equals(f.getItemType()))
                .map(Favorite::getItemId).collect(Collectors.toSet());
        Map<Long, ItemBriefVO> lostBriefs = lostIds.isEmpty() ? Collections.emptyMap()
                : itemViewService.toLostBriefs(lostItemMapper.selectBatchIds(lostIds)).stream()
                .collect(Collectors.toMap(ItemBriefVO::getId, Function.identity()));
        Map<Long, ItemBriefVO> foundBriefs = foundIds.isEmpty() ? Collections.emptyMap()
                : itemViewService.toFoundBriefs(foundItemMapper.selectBatchIds(foundIds)).stream()
                .collect(Collectors.toMap(ItemBriefVO::getId, Function.identity()));
        List<FavoriteVO> records = new ArrayList<>();
        for (Favorite favorite : favorites) {
            ItemBriefVO item = BizConstants.ItemType.LOST.equals(favorite.getItemType())
                    ? lostBriefs.get(favorite.getItemId())
                    : foundBriefs.get(favorite.getItemId());
            if (item == null) {
                continue;
            }
            FavoriteVO vo = new FavoriteVO();
            vo.setId(favorite.getId());
            vo.setItemType(favorite.getItemType());
            vo.setItemId(favorite.getItemId());
            vo.setCreatedAt(favorite.getCreatedAt());
            vo.setItem(item);
            records.add(vo);
        }
        return PageResult.of(pageData, records);
    }

    private FavoriteVO toVO(Favorite favorite) {
        FavoriteVO vo = new FavoriteVO();
        vo.setId(favorite.getId());
        vo.setItemType(favorite.getItemType());
        vo.setItemId(favorite.getItemId());
        vo.setCreatedAt(favorite.getCreatedAt());
        if (BizConstants.ItemType.LOST.equals(favorite.getItemType())) {
            vo.setItem(itemViewService.toLostBrief(lostItemMapper.selectById(favorite.getItemId())));
        } else {
            vo.setItem(itemViewService.toFoundBrief(foundItemMapper.selectById(favorite.getItemId())));
        }
        return vo;
    }

    private void validateItemExists(String itemType, Long itemId) {
        if (BizConstants.ItemType.LOST.equals(itemType)) {
            LostItem item = lostItemMapper.selectById(itemId);
            if (item == null) {
                throw BusinessException.notFound("失物信息不存在");
            }
        } else if (BizConstants.ItemType.FOUND.equals(itemType)) {
            FoundItem item = foundItemMapper.selectById(itemId);
            if (item == null) {
                throw BusinessException.notFound("招领信息不存在");
            }
        } else {
            throw BusinessException.badRequest("物品类型不合法");
        }
    }
}
