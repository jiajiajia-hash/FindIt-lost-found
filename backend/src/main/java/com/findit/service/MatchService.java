package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.config.MatchProperties;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import com.findit.entity.MatchRecord;
import com.findit.mapper.FoundItemMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.mapper.MatchRecordMapper;
import com.findit.security.SecurityUtils;
import com.findit.service.matching.MatchAlgorithm;
import com.findit.service.matching.MatchResult;
import com.findit.vo.ItemBriefVO;
import com.findit.vo.MatchConfigVO;
import com.findit.vo.MatchVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchService {

    private final LostItemMapper lostItemMapper;
    private final FoundItemMapper foundItemMapper;
    private final MatchRecordMapper matchRecordMapper;
    private final MatchAlgorithm matchAlgorithm;
    private final MatchProperties properties;
    private final ItemViewService itemViewService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void recalculateForLost(Long lostId, boolean notify) {
        LostItem lost = lostItemMapper.selectById(lostId);
        if (lost == null) {
            return;
        }
        List<MatchRecord> existing = matchRecordMapper.selectList(Wrappers.<MatchRecord>lambdaQuery()
                .eq(MatchRecord::getLostItemId, lostId));
        Map<Long, MatchRecord> existingByFound = existing.stream()
                .collect(Collectors.toMap(MatchRecord::getFoundItemId, Function.identity(), (a, b) -> a));
        if (!BizConstants.ItemStatus.ACTIVE.equals(lost.getStatus())) {
            matchRecordMapper.delete(Wrappers.<MatchRecord>lambdaQuery()
                    .eq(MatchRecord::getLostItemId, lostId));
            return;
        }
        List<FoundItem> candidates = foundItemMapper.selectList(Wrappers.<FoundItem>lambdaQuery()
                .eq(FoundItem::getStatus, BizConstants.ItemStatus.ACTIVE)
                .ne(FoundItem::getUserId, lost.getUserId()));
        Set<Long> retained = new java.util.HashSet<>();
        for (FoundItem found : candidates) {
            MatchResult result = matchAlgorithm.calculate(lost, found);
            if (result.getTotalScore() < properties.getPossibleThreshold()) {
                continue;
            }
            retained.add(found.getId());
            MatchRecord record = existingByFound.get(found.getId());
            boolean isNew = record == null;
            if (record == null) {
                record = new MatchRecord();
                record.setLostItemId(lost.getId());
                record.setFoundItemId(found.getId());
            }
            fillRecord(record, result);
            if (isNew) {
                matchRecordMapper.insert(record);
                if (notify && result.getTotalScore() >= properties.getMediumThreshold()) {
                    notifyNewMatch(lost, found, result);
                }
            } else {
                matchRecordMapper.updateById(record);
            }
        }
        List<Long> toRemove = existing.stream()
                .map(MatchRecord::getFoundItemId)
                .filter(id -> !retained.contains(id))
                .toList();
        if (!toRemove.isEmpty()) {
            matchRecordMapper.delete(Wrappers.<MatchRecord>lambdaQuery()
                    .eq(MatchRecord::getLostItemId, lostId)
                    .in(MatchRecord::getFoundItemId, toRemove));
        }
    }

    @Transactional
    public void recalculateForFound(Long foundId, boolean notify) {
        FoundItem found = foundItemMapper.selectById(foundId);
        if (found == null) {
            return;
        }
        List<MatchRecord> existing = matchRecordMapper.selectList(Wrappers.<MatchRecord>lambdaQuery()
                .eq(MatchRecord::getFoundItemId, foundId));
        Map<Long, MatchRecord> existingByLost = existing.stream()
                .collect(Collectors.toMap(MatchRecord::getLostItemId, Function.identity(), (a, b) -> a));
        if (!BizConstants.ItemStatus.ACTIVE.equals(found.getStatus())) {
            matchRecordMapper.delete(Wrappers.<MatchRecord>lambdaQuery()
                    .eq(MatchRecord::getFoundItemId, foundId));
            return;
        }
        List<LostItem> candidates = lostItemMapper.selectList(Wrappers.<LostItem>lambdaQuery()
                .eq(LostItem::getStatus, BizConstants.ItemStatus.ACTIVE)
                .ne(LostItem::getUserId, found.getUserId()));
        Set<Long> retained = new java.util.HashSet<>();
        for (LostItem lost : candidates) {
            MatchResult result = matchAlgorithm.calculate(lost, found);
            if (result.getTotalScore() < properties.getPossibleThreshold()) {
                continue;
            }
            retained.add(lost.getId());
            MatchRecord record = existingByLost.get(lost.getId());
            boolean isNew = record == null;
            if (record == null) {
                record = new MatchRecord();
                record.setLostItemId(lost.getId());
                record.setFoundItemId(found.getId());
            }
            fillRecord(record, result);
            if (isNew) {
                matchRecordMapper.insert(record);
                if (notify && result.getTotalScore() >= properties.getMediumThreshold()) {
                    notifyNewMatch(lost, found, result);
                }
            } else {
                matchRecordMapper.updateById(record);
            }
        }
        List<Long> toRemove = existing.stream()
                .map(MatchRecord::getLostItemId)
                .filter(id -> !retained.contains(id))
                .toList();
        if (!toRemove.isEmpty()) {
            matchRecordMapper.delete(Wrappers.<MatchRecord>lambdaQuery()
                    .eq(MatchRecord::getFoundItemId, foundId)
                    .in(MatchRecord::getLostItemId, toRemove));
        }
    }

    private void fillRecord(MatchRecord record, MatchResult result) {
        record.setNameScore(result.getNameScore());
        record.setLocationScore(result.getLocationScore());
        record.setTimeScore(result.getTimeScore());
        record.setColorScore(result.getColorScore());
        record.setFeatureScore(result.getFeatureScore());
        record.setTotalScore(result.getTotalScore());
        record.setLevel(result.getLevel());
        record.setReasons(writeReasons(result.getReasons()));
    }

    private void notifyNewMatch(LostItem lost, FoundItem found, MatchResult result) {
        String levelLabel = levelLabel(result.getLevel());
        String content = "你的「" + lost.getName() + "」可能与「" + found.getName()
                + "」有关，综合匹配度 " + result.getTotalScore() + " 分（" + levelLabel
                + "）。匹配结果仅作为线索，请进一步核验。";
        notificationService.create(lost.getUserId(), BizConstants.NotificationType.MATCH,
                "发现一条新的智能匹配", content, "/matching");
        String foundContent = "你发布的招领「" + found.getName() + "」与一条失物信息匹配度 "
                + result.getTotalScore() + " 分（" + levelLabel + "），请留意站内认领申请。";
        notificationService.create(found.getUserId(), BizConstants.NotificationType.MATCH,
                "你的招领信息产生新匹配", foundContent, "/matching");
    }

    @Transactional
    public void recalculateForUser(Long userId) {
        List<LostItem> lostItems = lostItemMapper.selectList(Wrappers.<LostItem>lambdaQuery()
                .eq(LostItem::getUserId, userId));
        List<FoundItem> foundItems = foundItemMapper.selectList(Wrappers.<FoundItem>lambdaQuery()
                .eq(FoundItem::getUserId, userId));
        for (LostItem lost : lostItems) {
            recalculateForLost(lost.getId(), true);
        }
        for (FoundItem found : foundItems) {
            recalculateForFound(found.getId(), true);
        }
    }

    @Transactional
    public void recalculateAll(boolean notify) {
        List<LostItem> lostItems = lostItemMapper.selectList(Wrappers.lambdaQuery());
        for (LostItem lost : lostItems) {
            recalculateForLost(lost.getId(), notify);
        }
    }

    @Transactional
    public void removeForLost(Long lostId) {
        matchRecordMapper.delete(Wrappers.<MatchRecord>lambdaQuery()
                .eq(MatchRecord::getLostItemId, lostId));
    }

    @Transactional
    public void removeForFound(Long foundId) {
        matchRecordMapper.delete(Wrappers.<MatchRecord>lambdaQuery()
                .eq(MatchRecord::getFoundItemId, foundId));
    }

    public PageResult<MatchVO> listForUser(Long userId, int page, int size) {
        List<Long> lostIds = lostItemMapper.selectList(Wrappers.<LostItem>lambdaQuery()
                        .select(LostItem::getId)
                        .eq(LostItem::getUserId, userId))
                .stream().map(LostItem::getId).toList();
        List<Long> foundIds = foundItemMapper.selectList(Wrappers.<FoundItem>lambdaQuery()
                        .select(FoundItem::getId)
                        .eq(FoundItem::getUserId, userId))
                .stream().map(FoundItem::getId).toList();
        if (lostIds.isEmpty() && foundIds.isEmpty()) {
            return PageResult.of(Collections.emptyList(), 0, page, size);
        }
        var wrapper = Wrappers.<MatchRecord>lambdaQuery()
                .and(w -> {
                    if (!lostIds.isEmpty()) {
                        w.in(MatchRecord::getLostItemId, lostIds);
                    }
                    if (!foundIds.isEmpty()) {
                        if (!lostIds.isEmpty()) {
                            w.or();
                        }
                        w.in(MatchRecord::getFoundItemId, foundIds);
                    }
                })
                .orderByDesc(MatchRecord::getTotalScore)
                .orderByDesc(MatchRecord::getCreatedAt);
        Page<MatchRecord> pageData = matchRecordMapper.selectPage(new Page<>(page, size), wrapper);
        List<MatchVO> records = enrich(pageData.getRecords(), userId);
        return PageResult.of(pageData, records);
    }

    public List<MatchVO> listForItem(String type, Long itemId, Long userId) {
        Long ownerId;
        if (BizConstants.ItemType.LOST.equals(type)) {
            LostItem item = lostItemMapper.selectById(itemId);
            if (item == null) {
                throw BusinessException.notFound("失物信息不存在");
            }
            ownerId = item.getUserId();
        } else if (BizConstants.ItemType.FOUND.equals(type)) {
            FoundItem item = foundItemMapper.selectById(itemId);
            if (item == null) {
                throw BusinessException.notFound("招领信息不存在");
            }
            ownerId = item.getUserId();
        } else {
            throw BusinessException.badRequest("物品类型不合法");
        }
        if (!userId.equals(ownerId) && !SecurityUtils.isAdmin()) {
            throw BusinessException.forbidden("匹配结果仅对物品发布者可见");
        }
        var wrapper = Wrappers.<MatchRecord>lambdaQuery()
                .orderByDesc(MatchRecord::getTotalScore)
                .last("LIMIT 20");
        if (BizConstants.ItemType.LOST.equals(type)) {
            wrapper.eq(MatchRecord::getLostItemId, itemId);
        } else {
            wrapper.eq(MatchRecord::getFoundItemId, itemId);
        }
        return enrich(matchRecordMapper.selectList(wrapper), userId);
    }

    public MatchVO get(Long matchId, Long userId) {
        MatchRecord record = matchRecordMapper.selectById(matchId);
        if (record == null) {
            throw BusinessException.notFound("匹配记录不存在");
        }
        if (!SecurityUtils.isAdmin() && !isParticipant(record, userId)) {
            throw BusinessException.forbidden("无权查看该匹配记录");
        }
        List<MatchVO> list = enrich(List.of(record), userId);
        return list.isEmpty() ? null : list.get(0);
    }

    public MatchConfigVO config() {
        MatchConfigVO vo = new MatchConfigVO();
        vo.setNameWeight(properties.getNameWeight());
        vo.setLocationWeight(properties.getLocationWeight());
        vo.setTimeWeight(properties.getTimeWeight());
        vo.setColorWeight(properties.getColorWeight());
        vo.setFeatureWeight(properties.getFeatureWeight());
        vo.setHighThreshold(properties.getHighThreshold());
        vo.setMediumThreshold(properties.getMediumThreshold());
        vo.setPossibleThreshold(properties.getPossibleThreshold());
        vo.setFormula("S = 0.30N + 0.25L + 0.20T + 0.15C + 0.10D");
        return vo;
    }

    private List<MatchVO> enrich(List<MatchRecord> records, Long viewerId) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> lostIds = records.stream().map(MatchRecord::getLostItemId).collect(Collectors.toSet());
        Set<Long> foundIds = records.stream().map(MatchRecord::getFoundItemId).collect(Collectors.toSet());
        Map<Long, LostItem> lostMap = lostItemMapper.selectBatchIds(lostIds).stream()
                .collect(Collectors.toMap(LostItem::getId, Function.identity()));
        Map<Long, FoundItem> foundMap = foundItemMapper.selectBatchIds(foundIds).stream()
                .collect(Collectors.toMap(FoundItem::getId, Function.identity()));
        Map<Long, ItemBriefVO> lostBriefs = itemViewService.toLostBriefs(lostMap.values()).stream()
                .collect(Collectors.toMap(ItemBriefVO::getId, Function.identity()));
        Map<Long, ItemBriefVO> foundBriefs = itemViewService.toFoundBriefs(foundMap.values()).stream()
                .collect(Collectors.toMap(ItemBriefVO::getId, Function.identity()));
        List<MatchVO> result = new ArrayList<>();
        for (MatchRecord record : records) {
            ItemBriefVO lostBrief = lostBriefs.get(record.getLostItemId());
            ItemBriefVO foundBrief = foundBriefs.get(record.getFoundItemId());
            if (lostBrief == null || foundBrief == null) {
                continue;
            }
            MatchVO vo = new MatchVO();
            vo.setId(record.getId());
            vo.setNameScore(record.getNameScore());
            vo.setLocationScore(record.getLocationScore());
            vo.setTimeScore(record.getTimeScore());
            vo.setColorScore(record.getColorScore());
            vo.setFeatureScore(record.getFeatureScore());
            vo.setTotalScore(record.getTotalScore());
            vo.setLevel(record.getLevel());
            vo.setLevelLabel(levelLabel(record.getLevel()));
            vo.setReasons(readReasons(record.getReasons()));
            vo.setLostItem(lostBrief);
            vo.setFoundItem(foundBrief);
            vo.setCreatedAt(record.getCreatedAt());
            vo.setInvolvesMyLost(Objects.equals(lostBrief.getOwnerId(), viewerId));
            vo.setInvolvesMyFound(Objects.equals(foundBrief.getOwnerId(), viewerId));
            result.add(vo);
        }
        return result;
    }

    private boolean isParticipant(MatchRecord record, Long userId) {
        LostItem lost = lostItemMapper.selectById(record.getLostItemId());
        FoundItem found = foundItemMapper.selectById(record.getFoundItemId());
        return (lost != null && userId.equals(lost.getUserId()))
                || (found != null && userId.equals(found.getUserId()));
    }

    private String levelLabel(String level) {
        return switch (level == null ? "" : level) {
            case "HIGH" -> "高度匹配";
            case "MEDIUM" -> "较高匹配";
            case "POSSIBLE" -> "可能匹配";
            default -> "低匹配";
        };
    }

    private String writeReasons(List<String> reasons) {
        try {
            return objectMapper.writeValueAsString(reasons);
        } catch (Exception ex) {
            return String.join("；", reasons);
        }
    }

    private List<String> readReasons(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception ex) {
            return new ArrayList<>(List.of(json.split("；")));
        }
    }
}
