package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.dto.AdminResolveClaimRequest;
import com.findit.dto.CreateClaimRequest;
import com.findit.dto.ReviewClaimRequest;
import com.findit.entity.ClaimRecord;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import com.findit.entity.User;
import com.findit.mapper.ClaimRecordMapper;
import com.findit.mapper.FoundItemMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.mapper.UserMapper;
import com.findit.security.SecurityUtils;
import com.findit.vo.ClaimVO;
import com.findit.vo.ItemBriefVO;
import com.findit.vo.UserBriefVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private static final List<String> CLAIM_STATUSES = List.of(
            BizConstants.ClaimStatus.PENDING, BizConstants.ClaimStatus.APPROVED,
            BizConstants.ClaimStatus.REJECTED, BizConstants.ClaimStatus.CANCELLED,
            BizConstants.ClaimStatus.COMPLETED);

    private final ClaimRecordMapper claimRecordMapper;
    private final FoundItemMapper foundItemMapper;
    private final LostItemMapper lostItemMapper;
    private final UserMapper userMapper;
    private final ItemViewService itemViewService;
    private final NotificationService notificationService;
    private final MatchService matchService;
    private final OperationLogService operationLogService;

    @Transactional
    public ClaimVO create(CreateClaimRequest request, Long userId) {
        FoundItem found = foundItemMapper.selectById(request.getFoundItemId());
        if (found == null) {
            throw BusinessException.notFound("招领信息不存在");
        }
        if (userId.equals(found.getUserId())) {
            throw BusinessException.badRequest("不能认领自己发布的物品");
        }
        if (!BizConstants.ItemStatus.ACTIVE.equals(found.getStatus())) {
            throw BusinessException.conflict("该物品当前不可申请认领");
        }
        Long duplicate = claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getFoundItemId, found.getId())
                .eq(ClaimRecord::getClaimantId, userId));
        if (duplicate > 0) {
            throw BusinessException.conflict("你已对该招领信息提交过认领申请，请勿重复提交");
        }
        Long approved = claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getFoundItemId, found.getId())
                .in(ClaimRecord::getStatus, BizConstants.ClaimStatus.APPROVED, BizConstants.ClaimStatus.COMPLETED));
        if (approved > 0) {
            throw BusinessException.conflict("该物品已有通过审核的认领，暂时无法申请");
        }
        if (request.getLostItemId() != null) {
            LostItem lost = lostItemMapper.selectById(request.getLostItemId());
            if (lost == null || !userId.equals(lost.getUserId())) {
                throw BusinessException.forbidden("只能关联自己发布的失物信息作为佐证");
            }
        }
        ClaimRecord claim = new ClaimRecord();
        claim.setFoundItemId(found.getId());
        claim.setLostItemId(request.getLostItemId());
        claim.setClaimantId(userId);
        claim.setOwnerId(found.getUserId());
        claim.setStatement(request.getStatement().trim());
        claim.setProof(request.getProof().trim());
        claim.setStatus(BizConstants.ClaimStatus.PENDING);
        claimRecordMapper.insert(claim);

        notificationService.create(found.getUserId(), BizConstants.NotificationType.CLAIM,
                "收到新的认领申请",
                "有用户申请认领你发布的「" + found.getName() + "」，请核验申请说明与所有权证明。",
                "/profile?tab=received");
        return toVOs(List.of(claimRecordMapper.selectById(claim.getId()))).get(0);
    }

    public PageResult<ClaimVO> myClaims(Long userId, int page, int size, String status) {
        page = Math.max(1, page);
        size = Math.min(50, Math.max(1, size));
        var wrapper = Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getClaimantId, userId)
                .orderByDesc(ClaimRecord::getCreatedAt)
                .orderByDesc(ClaimRecord::getId);
        applyStatus(wrapper, status);
        Page<ClaimRecord> pageData = claimRecordMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageData, toVOs(pageData.getRecords()));
    }

    public PageResult<ClaimVO> receivedClaims(Long userId, int page, int size, String status) {
        page = Math.max(1, page);
        size = Math.min(50, Math.max(1, size));
        var wrapper = Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getOwnerId, userId)
                .orderByDesc(ClaimRecord::getCreatedAt)
                .orderByDesc(ClaimRecord::getId);
        applyStatus(wrapper, status);
        Page<ClaimRecord> pageData = claimRecordMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageData, toVOs(pageData.getRecords()));
    }

    public PageResult<ClaimVO> adminList(int page, int size, String status) {
        page = Math.max(1, page);
        size = Math.min(100, Math.max(1, size));
        var wrapper = Wrappers.<ClaimRecord>lambdaQuery()
                .orderByDesc(ClaimRecord::getCreatedAt)
                .orderByDesc(ClaimRecord::getId);
        applyStatus(wrapper, status);
        Page<ClaimRecord> pageData = claimRecordMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageData, toVOs(pageData.getRecords()));
    }

    public ClaimVO get(Long claimId, Long userId) {
        ClaimRecord claim = claimRecordMapper.selectById(claimId);
        if (claim == null) {
            throw BusinessException.notFound("认领申请不存在");
        }
        boolean allowed = SecurityUtils.isAdmin() || userId.equals(claim.getClaimantId())
                || userId.equals(claim.getOwnerId());
        if (!allowed) {
            throw BusinessException.forbidden("无权查看该认领申请");
        }
        return toVOs(List.of(claim)).get(0);
    }

    @Transactional
    public ClaimVO review(Long claimId, ReviewClaimRequest request, Long userId) {
        ClaimRecord claim = claimRecordMapper.selectByIdForUpdate(claimId);
        if (claim == null) {
            throw BusinessException.notFound("认领申请不存在");
        }
        if (!userId.equals(claim.getOwnerId())) {
            throw BusinessException.forbidden("只有招领发布者可以审核该申请");
        }
        if (!BizConstants.ClaimStatus.PENDING.equals(claim.getStatus())) {
            throw BusinessException.conflict("该认领申请已处理，不能重复审核");
        }
        if ("REJECT".equals(request.getAction())) {
            if (!StringUtils.hasText(request.getNote())) {
                throw BusinessException.badRequest("拒绝认领时请填写审核备注");
            }
            claim.setStatus(BizConstants.ClaimStatus.REJECTED);
            claim.setReviewNote(request.getNote().trim());
            claim.setReviewedAt(LocalDateTime.now());
            claimRecordMapper.updateById(claim);
            notificationService.create(claim.getClaimantId(), BizConstants.NotificationType.CLAIM,
                    "认领申请未通过", "你的认领申请未通过审核：" + claim.getReviewNote(),
                    "/profile?tab=claims");
            return toVOs(List.of(claimRecordMapper.selectById(claimId))).get(0);
        }

        // 审核通过：锁定招领记录，确保不会出现两个同时生效的认领。
        FoundItem found = foundItemMapper.selectByIdForUpdate(claim.getFoundItemId());
        if (found == null) {
            throw BusinessException.notFound("关联的招领信息不存在");
        }
        if (!BizConstants.ItemStatus.ACTIVE.equals(found.getStatus())) {
            throw BusinessException.conflict("该物品已有其他认领流程或已结束，无法通过此申请");
        }
        Long approvedCount = claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getFoundItemId, found.getId())
                .ne(ClaimRecord::getId, claim.getId())
                .in(ClaimRecord::getStatus, BizConstants.ClaimStatus.APPROVED, BizConstants.ClaimStatus.COMPLETED));
        if (approvedCount > 0) {
            throw BusinessException.conflict("该物品已有通过审核的认领，不能重复通过");
        }

        claim.setStatus(BizConstants.ClaimStatus.APPROVED);
        claim.setReviewNote(StringUtils.hasText(request.getNote()) ? request.getNote().trim() : "审核通过，等待线下核验交接");
        claim.setReviewedAt(LocalDateTime.now());
        claimRecordMapper.updateById(claim);

        found.setStatus(BizConstants.ItemStatus.PENDING_HANDOVER);
        foundItemMapper.updateById(found);
        matchService.removeForFound(found.getId());

        List<ClaimRecord> otherPending = claimRecordMapper.selectList(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getFoundItemId, found.getId())
                .ne(ClaimRecord::getId, claim.getId())
                .eq(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING));
        for (ClaimRecord other : otherPending) {
            other.setStatus(BizConstants.ClaimStatus.REJECTED);
            other.setReviewNote("该物品已有其他认领申请通过审核");
            other.setReviewedAt(LocalDateTime.now());
            claimRecordMapper.updateById(other);
            notificationService.create(other.getClaimantId(), BizConstants.NotificationType.CLAIM,
                    "认领申请未通过", "你申请认领的物品已有其他认领通过审核，请查看其他匹配信息。",
                    "/profile?tab=claims");
        }

        notificationService.create(claim.getClaimantId(), BizConstants.NotificationType.CLAIM,
                "认领申请已通过",
                "你对「" + found.getName() + "」的认领申请已通过，请与发布者约定时间完成线下核验和交接。",
                "/profile?tab=claims");
        return toVOs(List.of(claimRecordMapper.selectById(claimId))).get(0);
    }

    @Transactional
    public ClaimVO cancel(Long claimId, Long userId) {
        ClaimRecord claim = claimRecordMapper.selectByIdForUpdate(claimId);
        if (claim == null) {
            throw BusinessException.notFound("认领申请不存在");
        }
        if (!userId.equals(claim.getClaimantId())) {
            throw BusinessException.forbidden("只能取消自己提交的认领申请");
        }
        if (!BizConstants.ClaimStatus.PENDING.equals(claim.getStatus())) {
            throw BusinessException.conflict("仅待审核的申请可以取消");
        }
        claim.setStatus(BizConstants.ClaimStatus.CANCELLED);
        claim.setReviewNote("申请人主动取消");
        claimRecordMapper.updateById(claim);
        FoundItem found = foundItemMapper.selectById(claim.getFoundItemId());
        notificationService.create(claim.getOwnerId(), BizConstants.NotificationType.CLAIM,
                "认领申请已取消",
                "有申请人主动取消了「" + (found == null ? "物品" : found.getName()) + "」的认领申请。",
                "/profile?tab=received");
        return toVOs(List.of(claimRecordMapper.selectById(claimId))).get(0);
    }

    @Transactional
    public ClaimVO complete(Long claimId, Long userId) {
        ClaimRecord claim = claimRecordMapper.selectByIdForUpdate(claimId);
        if (claim == null) {
            throw BusinessException.notFound("认领申请不存在");
        }
        if (!userId.equals(claim.getOwnerId())) {
            throw BusinessException.forbidden("只有招领发布者可以确认完成交接");
        }
        if (!BizConstants.ClaimStatus.APPROVED.equals(claim.getStatus())) {
            throw BusinessException.conflict("只有审核通过且等待交接的申请可以完成");
        }
        FoundItem found = foundItemMapper.selectByIdForUpdate(claim.getFoundItemId());
        if (found == null) {
            throw BusinessException.notFound("关联的招领信息不存在");
        }
        finalizeCompletion(claim, found);
        return toVOs(List.of(claimRecordMapper.selectById(claimId))).get(0);
    }

    @Transactional
    public ClaimVO adminResolve(Long claimId, AdminResolveClaimRequest request, Long adminId) {
        ClaimRecord claim = claimRecordMapper.selectByIdForUpdate(claimId);
        if (claim == null) {
            throw BusinessException.notFound("认领申请不存在");
        }
        switch (request.getAction()) {
            case "REJECT" -> {
                if (!BizConstants.ClaimStatus.PENDING.equals(claim.getStatus())) {
                    throw BusinessException.conflict("仅待审核的申请可以由管理员拒绝");
                }
                claim.setStatus(BizConstants.ClaimStatus.REJECTED);
                claim.setReviewNote(request.getNote().trim());
                claim.setReviewedAt(LocalDateTime.now());
                claimRecordMapper.updateById(claim);
                notificationService.create(claim.getClaimantId(), BizConstants.NotificationType.CLAIM,
                        "认领申请处理结果", "管理员已处理你的认领申请：" + request.getNote().trim(),
                        "/profile?tab=claims");
            }
            case "CANCEL" -> {
                if (!BizConstants.ClaimStatus.PENDING.equals(claim.getStatus())) {
                    throw BusinessException.conflict("仅待审核的申请可以由管理员取消");
                }
                claim.setStatus(BizConstants.ClaimStatus.CANCELLED);
                claim.setReviewNote("管理员处理：" + request.getNote().trim());
                claimRecordMapper.updateById(claim);
                notificationService.create(claim.getClaimantId(), BizConstants.NotificationType.CLAIM,
                        "认领申请已取消", "管理员取消了一条认领申请：" + request.getNote().trim(),
                        "/profile?tab=claims");
            }
            case "COMPLETE" -> {
                if (!BizConstants.ClaimStatus.APPROVED.equals(claim.getStatus())) {
                    throw BusinessException.conflict("仅审核通过、等待交接的申请可以由管理员标记完成");
                }
                FoundItem found = foundItemMapper.selectByIdForUpdate(claim.getFoundItemId());
                if (found == null) {
                    throw BusinessException.notFound("关联的招领信息不存在");
                }
                claim.setReviewNote(claim.getReviewNote() == null ? "" : claim.getReviewNote());
                finalizeCompletion(claim, found);
                claim.setReviewNote("管理员处理：" + request.getNote().trim());
                claimRecordMapper.updateById(claim);
            }
            default -> throw BusinessException.badRequest("处理操作不合法");
        }
        operationLogService.log(adminId, "CLAIM_" + request.getAction(), "CLAIM", claimId,
                request.getNote());
        return toVOs(List.of(claimRecordMapper.selectById(claimId))).get(0);
    }

    private void finalizeCompletion(ClaimRecord claim, FoundItem found) {
        found.setStatus(BizConstants.ItemStatus.RETURNED);
        foundItemMapper.updateById(found);
        claim.setStatus(BizConstants.ClaimStatus.COMPLETED);
        claim.setCompletedAt(LocalDateTime.now());
        if (claim.getReviewNote() == null) {
            claim.setReviewNote("线下核验完成，物品已交接");
        }
        claimRecordMapper.updateById(claim);
        if (claim.getLostItemId() != null) {
            LostItem lost = lostItemMapper.selectById(claim.getLostItemId());
            if (lost != null) {
                lost.setStatus(BizConstants.ItemStatus.FOUND);
                lostItemMapper.updateById(lost);
            }
        }
        matchService.removeForFound(found.getId());
        notificationService.create(claim.getClaimantId(), BizConstants.NotificationType.ITEM,
                "物品交接已完成",
                "你认领的「" + found.getName() + "」已完成线下交接，物品状态已更新为已归还。",
                "/profile?tab=claims");
        notificationService.create(claim.getOwnerId(), BizConstants.NotificationType.ITEM,
                "物品交接已完成",
                "你发布的「" + found.getName() + "」已完成交接，感谢你帮助物品回到失主手中。",
                "/profile?tab=received");
    }

    private void applyStatus(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ClaimRecord> wrapper,
                             String status) {
        if (StringUtils.hasText(status)) {
            String normalized = status.trim().toUpperCase();
            if (!CLAIM_STATUSES.contains(normalized)) {
                throw BusinessException.badRequest("认领申请状态不合法");
            }
            wrapper.eq(ClaimRecord::getStatus, normalized);
        }
    }

    private List<ClaimVO> toVOs(List<ClaimRecord> claims) {
        if (claims == null || claims.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> claimantIds = claims.stream().map(ClaimRecord::getClaimantId).collect(Collectors.toSet());
        Set<Long> ownerIds = claims.stream().map(ClaimRecord::getOwnerId).collect(Collectors.toSet());
        Set<Long> userIds = new java.util.HashSet<>(claimantIds);
        userIds.addAll(ownerIds);
        Map<Long, User> users = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        Set<Long> foundIds = claims.stream().map(ClaimRecord::getFoundItemId).collect(Collectors.toSet());
        Set<Long> lostIds = claims.stream().map(ClaimRecord::getLostItemId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, ItemBriefVO> foundBriefs = itemViewService
                .toFoundBriefs(foundItemMapper.selectBatchIds(foundIds)).stream()
                .collect(Collectors.toMap(ItemBriefVO::getId, Function.identity()));
        Map<Long, ItemBriefVO> lostBriefs = lostIds.isEmpty() ? Collections.emptyMap()
                : itemViewService.toLostBriefs(lostItemMapper.selectBatchIds(lostIds)).stream()
                .collect(Collectors.toMap(ItemBriefVO::getId, Function.identity()));

        List<ClaimVO> result = new ArrayList<>(claims.size());
        for (ClaimRecord claim : claims) {
            ClaimVO vo = new ClaimVO();
            vo.setId(claim.getId());
            vo.setFoundItemId(claim.getFoundItemId());
            vo.setLostItemId(claim.getLostItemId());
            vo.setStatement(claim.getStatement());
            vo.setProof(claim.getProof());
            vo.setStatus(claim.getStatus());
            vo.setReviewNote(claim.getReviewNote());
            vo.setReviewedAt(claim.getReviewedAt());
            vo.setCompletedAt(claim.getCompletedAt());
            vo.setCreatedAt(claim.getCreatedAt());
            vo.setClaimant(UserBriefVO.from(users.get(claim.getClaimantId())));
            vo.setOwner(UserBriefVO.from(users.get(claim.getOwnerId())));
            vo.setFoundItem(foundBriefs.get(claim.getFoundItemId()));
            vo.setLostItem(claim.getLostItemId() == null ? null : lostBriefs.get(claim.getLostItemId()));
            result.add(vo);
        }
        return result;
    }
}
