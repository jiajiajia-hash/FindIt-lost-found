package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.dto.FoundItemRequest;
import com.findit.entity.ClaimRecord;
import com.findit.entity.FoundItem;
import com.findit.mapper.ClaimRecordMapper;
import com.findit.mapper.FoundItemMapper;
import com.findit.vo.ItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FoundItemService {

    private final FoundItemMapper foundItemMapper;
    private final ClaimRecordMapper claimRecordMapper;
    private final CategoryService categoryService;
    private final ImageService imageService;
    private final MatchService matchService;
    private final ItemViewService itemViewService;

    public PageResult<ItemVO> list(String keyword, Long categoryId, String color, String location,
                                   String status, String sort, LocalDateTime startTime,
                                   LocalDateTime endTime, int page, int size, Long ownerId,
                                   Long viewerId) {
        page = Math.max(1, page);
        size = Math.min(50, Math.max(1, size));
        var wrapper = Wrappers.<FoundItem>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(w -> w.like(FoundItem::getName, value)
                    .or().like(FoundItem::getPublicDescription, value)
                    .or().like(FoundItem::getPublicFeatures, value)
                    .or().like(FoundItem::getFoundLocation, value));
        }
        if (categoryId != null) {
            wrapper.eq(FoundItem::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(color)) {
            wrapper.eq(FoundItem::getColor, color.trim());
        }
        if (StringUtils.hasText(location)) {
            wrapper.like(FoundItem::getFoundLocation, location.trim());
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(FoundItem::getStatus, status.trim());
        }
        if (startTime != null) {
            wrapper.ge(FoundItem::getFoundTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(FoundItem::getFoundTime, endTime);
        }
        if (ownerId != null) {
            wrapper.eq(FoundItem::getUserId, ownerId);
        }
        switch (sort == null ? "latest" : sort) {
            case "event_asc" -> wrapper.orderByAsc(FoundItem::getFoundTime);
            case "event_desc" -> wrapper.orderByDesc(FoundItem::getFoundTime);
            case "oldest" -> wrapper.orderByAsc(FoundItem::getCreatedAt);
            default -> wrapper.orderByDesc(FoundItem::getCreatedAt);
        }
        Page<FoundItem> pageData = foundItemMapper.selectPage(new Page<>(page, size), wrapper);
        List<ItemVO> records = itemViewService.toFoundItems(pageData.getRecords(), viewerId, false);
        return PageResult.of(pageData, records);
    }

    public ItemVO getDetail(Long id, Long viewerId) {
        FoundItem item = foundItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("招领信息不存在或已被删除");
        }
        return itemViewService.toFoundItem(item, viewerId, true);
    }

    @Transactional
    public ItemVO create(FoundItemRequest request, Long userId) {
        categoryService.requireActive(request.getCategoryId());
        FoundItem item = new FoundItem();
        item.setUserId(userId);
        apply(item, request);
        item.setStatus(BizConstants.ItemStatus.ACTIVE);
        item.setDeleted(0);
        foundItemMapper.insert(item);
        imageService.attachImages(BizConstants.ItemType.FOUND, item.getId(), userId, request.getImageIds());
        matchService.recalculateForFound(item.getId(), true);
        return itemViewService.toFoundItem(foundItemMapper.selectById(item.getId()), userId, true);
    }

    @Transactional
    public ItemVO update(Long id, FoundItemRequest request, Long userId) {
        FoundItem item = requireOwned(id, userId);
        categoryService.requireActive(request.getCategoryId());
        apply(item, request);
        foundItemMapper.updateById(item);
        imageService.attachImages(BizConstants.ItemType.FOUND, item.getId(), userId, request.getImageIds());
        matchService.recalculateForFound(item.getId(), true);
        return itemViewService.toFoundItem(foundItemMapper.selectById(item.getId()), userId, true);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        FoundItem item = requireOwned(id, userId);
        long activeClaims = claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getFoundItemId, id)
                .in(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING, BizConstants.ClaimStatus.APPROVED));
        if (activeClaims > 0) {
            throw BusinessException.conflict("该招领信息有进行中的认领申请，暂时不能删除");
        }
        matchService.removeForFound(id);
        imageService.removeImagesForItem(BizConstants.ItemType.FOUND, id);
        foundItemMapper.deleteById(item.getId());
    }

    @Transactional
    public void adminUpdateStatus(Long id, String status) {
        FoundItem item = foundItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("招领信息不存在");
        }
        if (!List.of(BizConstants.ItemStatus.ACTIVE, BizConstants.ItemStatus.PENDING_HANDOVER,
                BizConstants.ItemStatus.RETURNED, BizConstants.ItemStatus.CLOSED).contains(status)) {
            throw BusinessException.badRequest("招领状态不合法");
        }
        item.setStatus(status);
        foundItemMapper.updateById(item);
        matchService.recalculateForFound(id, false);
    }

    @Transactional
    public void adminDelete(Long id) {
        FoundItem item = foundItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("招领信息不存在");
        }
        long activeClaims = claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getFoundItemId, id)
                .in(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING, BizConstants.ClaimStatus.APPROVED));
        if (activeClaims > 0) {
            throw BusinessException.conflict("该招领有关联的进行中认领，请先处理相关认领申请");
        }
        matchService.removeForFound(id);
        imageService.removeImagesForItem(BizConstants.ItemType.FOUND, id);
        foundItemMapper.deleteById(id);
    }

    public FoundItem requireById(Long id) {
        FoundItem item = foundItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("招领信息不存在");
        }
        return item;
    }

    private FoundItem requireOwned(Long id, Long userId) {
        FoundItem item = foundItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("招领信息不存在");
        }
        if (!userId.equals(item.getUserId())) {
            throw BusinessException.forbidden("只能修改或删除自己发布的招领信息");
        }
        return item;
    }

    private void apply(FoundItem item, FoundItemRequest request) {
        item.setName(request.getName().trim());
        item.setCategoryId(request.getCategoryId());
        item.setColor(request.getColor().trim());
        item.setFoundTime(request.getFoundTime());
        item.setFoundLocation(request.getFoundLocation().trim());
        item.setPublicDescription(trimToNull(request.getPublicDescription()));
        item.setPublicFeatures(trimToNull(request.getPublicFeatures()));
        item.setPrivateFeatures(request.getPrivateFeatures().trim());
        item.setContact(request.getContact().trim());
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
