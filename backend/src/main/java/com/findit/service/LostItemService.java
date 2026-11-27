package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.dto.LostItemRequest;
import com.findit.entity.ClaimRecord;
import com.findit.entity.LostItem;
import com.findit.mapper.ClaimRecordMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.vo.ItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LostItemService {

    private final LostItemMapper lostItemMapper;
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
        var wrapper = Wrappers.<LostItem>lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(w -> w.like(LostItem::getName, value)
                    .or().like(LostItem::getDescription, value)
                    .or().like(LostItem::getLostLocation, value)
                    .or().like(LostItem::getFeatures, value));
        }
        if (categoryId != null) {
            wrapper.eq(LostItem::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(color)) {
            wrapper.eq(LostItem::getColor, color.trim());
        }
        if (StringUtils.hasText(location)) {
            wrapper.like(LostItem::getLostLocation, location.trim());
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(LostItem::getStatus, status.trim());
        }
        if (startTime != null) {
            wrapper.ge(LostItem::getLostTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(LostItem::getLostTime, endTime);
        }
        if (ownerId != null) {
            wrapper.eq(LostItem::getUserId, ownerId);
        }
        switch (sort == null ? "latest" : sort) {
            case "event_asc" -> wrapper.orderByAsc(LostItem::getLostTime);
            case "event_desc" -> wrapper.orderByDesc(LostItem::getLostTime);
            case "oldest" -> wrapper.orderByAsc(LostItem::getCreatedAt);
            default -> wrapper.orderByDesc(LostItem::getCreatedAt);
        }
        Page<LostItem> pageData = lostItemMapper.selectPage(new Page<>(page, size), wrapper);
        List<ItemVO> records = itemViewService.toLostItems(pageData.getRecords(), viewerId, false);
        return PageResult.of(pageData, records);
    }

    public ItemVO getDetail(Long id, Long viewerId) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("失物信息不存在或已被删除");
        }
        return itemViewService.toLostItem(item, viewerId, true);
    }

    @Transactional
    public ItemVO create(LostItemRequest request, Long userId) {
        categoryService.requireActive(request.getCategoryId());
        LostItem item = new LostItem();
        item.setUserId(userId);
        apply(item, request);
        item.setStatus(BizConstants.ItemStatus.ACTIVE);
        item.setDeleted(0);
        lostItemMapper.insert(item);
        imageService.attachImages(BizConstants.ItemType.LOST, item.getId(), userId, request.getImageIds());
        matchService.recalculateForLost(item.getId(), true);
        return itemViewService.toLostItem(lostItemMapper.selectById(item.getId()), userId, true);
    }

    @Transactional
    public ItemVO update(Long id, LostItemRequest request, Long userId) {
        LostItem item = requireOwned(id, userId);
        categoryService.requireActive(request.getCategoryId());
        apply(item, request);
        lostItemMapper.updateById(item);
        imageService.attachImages(BizConstants.ItemType.LOST, item.getId(), userId, request.getImageIds());
        matchService.recalculateForLost(item.getId(), true);
        return itemViewService.toLostItem(lostItemMapper.selectById(item.getId()), userId, true);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        LostItem item = requireOwned(id, userId);
        long activeClaims = claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getLostItemId, id)
                .in(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING, BizConstants.ClaimStatus.APPROVED));
        if (activeClaims > 0) {
            throw BusinessException.conflict("该失物记录关联了进行中的认领流程，暂时不能删除");
        }
        matchService.removeForLost(id);
        imageService.removeImagesForItem(BizConstants.ItemType.LOST, id);
        lostItemMapper.deleteById(item.getId());
    }

    @Transactional
    public void adminUpdateStatus(Long id, String status) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("失物信息不存在");
        }
        if (!List.of(BizConstants.ItemStatus.ACTIVE, BizConstants.ItemStatus.FOUND,
                BizConstants.ItemStatus.CLOSED).contains(status)) {
            throw BusinessException.badRequest("失物状态不合法");
        }
        item.setStatus(status);
        lostItemMapper.updateById(item);
        matchService.recalculateForLost(id, false);
    }

    @Transactional
    public void adminDelete(Long id) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("失物信息不存在");
        }
        long activeClaims = claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getLostItemId, id)
                .in(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING, BizConstants.ClaimStatus.APPROVED));
        if (activeClaims > 0) {
            throw BusinessException.conflict("该失物关联进行中的认领，请先处理相关认领申请");
        }
        matchService.removeForLost(id);
        imageService.removeImagesForItem(BizConstants.ItemType.LOST, id);
        lostItemMapper.deleteById(id);
    }

    public LostItem requireById(Long id) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("失物信息不存在");
        }
        return item;
    }

    private LostItem requireOwned(Long id, Long userId) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("失物信息不存在");
        }
        if (!userId.equals(item.getUserId())) {
            throw BusinessException.forbidden("只能修改或删除自己发布的失物信息");
        }
        return item;
    }

    private void apply(LostItem item, LostItemRequest request) {
        item.setName(request.getName().trim());
        item.setCategoryId(request.getCategoryId());
        item.setColor(request.getColor().trim());
        item.setLostTime(request.getLostTime());
        item.setLostLocation(request.getLostLocation().trim());
        item.setDescription(trimToNull(request.getDescription()));
        item.setFeatures(trimToNull(request.getFeatures()));
        item.setContact(request.getContact().trim());
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
