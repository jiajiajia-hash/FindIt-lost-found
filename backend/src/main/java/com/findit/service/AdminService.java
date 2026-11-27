package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.entity.ClaimRecord;
import com.findit.entity.FoundItem;
import com.findit.entity.ItemCategory;
import com.findit.entity.LostItem;
import com.findit.entity.MatchRecord;
import com.findit.entity.OperationLog;
import com.findit.entity.User;
import com.findit.mapper.ClaimRecordMapper;
import com.findit.mapper.FoundItemMapper;
import com.findit.mapper.ItemCategoryMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.mapper.MatchRecordMapper;
import com.findit.mapper.OperationLogMapper;
import com.findit.mapper.UserMapper;
import com.findit.vo.AdminDashboardVO;
import com.findit.vo.AdminUserVO;
import com.findit.vo.ItemVO;
import com.findit.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final LostItemMapper lostItemMapper;
    private final FoundItemMapper foundItemMapper;
    private final MatchRecordMapper matchRecordMapper;
    private final ClaimRecordMapper claimRecordMapper;
    private final ItemCategoryMapper categoryMapper;
    private final OperationLogMapper operationLogMapper;
    private final LostItemService lostItemService;
    private final FoundItemService foundItemService;
    private final OperationLogService operationLogService;
    private final NotificationService notificationService;

    public AdminDashboardVO dashboard() {
        AdminDashboardVO vo = new AdminDashboardVO();
        AdminDashboardVO.Totals totals = vo.getTotals();
        totals.setUserCount(userMapper.selectCount(null));
        totals.setLostCount(lostItemMapper.selectCount(null));
        totals.setFoundCount(foundItemMapper.selectCount(null));
        totals.setReturnedCount(foundItemMapper.selectCount(Wrappers.<FoundItem>lambdaQuery()
                .eq(FoundItem::getStatus, BizConstants.ItemStatus.RETURNED)));
        totals.setPendingClaimCount(claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING)));
        totals.setActiveMatchCount(matchRecordMapper.selectCount(null));

        DateTimeFormatter labelFormat = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = start.plusDays(1);
            AdminDashboardVO.TrendPoint point = new AdminDashboardVO.TrendPoint();
            point.setDate(date.format(labelFormat));
            point.setLostCount(lostItemMapper.selectCount(Wrappers.<LostItem>lambdaQuery()
                    .ge(LostItem::getCreatedAt, start).lt(LostItem::getCreatedAt, end)));
            point.setFoundCount(foundItemMapper.selectCount(Wrappers.<FoundItem>lambdaQuery()
                    .ge(FoundItem::getCreatedAt, start).lt(FoundItem::getCreatedAt, end)));
            vo.getTrend().add(point);
        }

        List<ItemCategory> categories = categoryMapper.selectList(Wrappers.<ItemCategory>lambdaQuery()
                .orderByAsc(ItemCategory::getSortOrder));
        for (ItemCategory category : categories) {
            AdminDashboardVO.CategoryStat stat = new AdminDashboardVO.CategoryStat();
            stat.setName(category.getName());
            stat.setLostCount(lostItemMapper.selectCount(Wrappers.<LostItem>lambdaQuery()
                    .eq(LostItem::getCategoryId, category.getId())));
            stat.setFoundCount(foundItemMapper.selectCount(Wrappers.<FoundItem>lambdaQuery()
                    .eq(FoundItem::getCategoryId, category.getId())));
            vo.getCategoryStats().add(stat);
        }
        return vo;
    }

    public PageResult<AdminUserVO> users(String keyword, Integer status, int page, int size) {
        page = Math.max(1, page);
        size = Math.min(100, Math.max(1, size));
        var wrapper = Wrappers.<User>lambdaQuery()
                .orderByDesc(User::getCreatedAt);
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(w -> w.like(User::getUsername, value)
                    .or().like(User::getEmail, value)
                    .or().like(User::getNickname, value));
        }
        if (status != null) {
            if (status != 0 && status != 1) {
                throw BusinessException.badRequest("用户状态不合法");
            }
            wrapper.eq(User::getStatus, status);
        }
        Page<User> pageData = userMapper.selectPage(new Page<>(page, size), wrapper);
        List<AdminUserVO> records = pageData.getRecords().stream()
                .map(this::toAdminUserVO).toList();
        return PageResult.of(pageData, records);
    }

    public AdminUserVO userDetail(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return toAdminUserVO(user);
    }

    @Transactional
    public void updateUserStatus(Long id, Integer status, Long adminId) {
        if (status == null || (status != 0 && status != 1)) {
            throw BusinessException.badRequest("用户状态不合法");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (BizConstants.Role.ADMIN.equals(user.getRole())) {
            throw BusinessException.forbidden("管理员账号状态受保护，不能在此处禁用");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        operationLogService.log(adminId, "USER_STATUS", "USER", id,
                status == 1 ? "启用账号" : "禁用账号");
    }

    public PageResult<ItemVO> adminLost(String keyword, Long categoryId, String status,
                                        int page, int size, Long adminId) {
        return lostItemService.list(keyword, categoryId, null, null, status,
                "latest", null, null, page, size, null, adminId);
    }

    public PageResult<ItemVO> adminFound(String keyword, Long categoryId, String status,
                                         int page, int size, Long adminId) {
        return foundItemService.list(keyword, categoryId, null, null, status,
                "latest", null, null, page, size, null, adminId);
    }

    @Transactional
    public void updateLostStatus(Long id, String status, Long adminId) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("失物信息不存在");
        }
        lostItemService.adminUpdateStatus(id, status);
        operationLogService.log(adminId, "LOST_STATUS", "LOST", id, "状态调整为 " + status);
        notificationService.create(item.getUserId(), BizConstants.NotificationType.ITEM,
                "失物信息状态已更新", "你发布的「" + item.getName() + "」状态已调整为：" + statusLabel(status),
                "/lost/" + id);
    }

    @Transactional
    public void updateFoundStatus(Long id, String status, Long adminId) {
        FoundItem item = foundItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("招领信息不存在");
        }
        foundItemService.adminUpdateStatus(id, status);
        operationLogService.log(adminId, "FOUND_STATUS", "FOUND", id, "状态调整为 " + status);
        notificationService.create(item.getUserId(), BizConstants.NotificationType.ITEM,
                "招领信息状态已更新", "你发布的「" + item.getName() + "」状态已调整为：" + statusLabel(status),
                "/found/" + id);
    }

    @Transactional
    public void deleteLost(Long id, Long adminId) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("失物信息不存在");
        }
        lostItemService.adminDelete(id);
        operationLogService.log(adminId, "LOST_DELETE", "LOST", id, "删除违规/失效信息「" + item.getName() + "」");
    }

    @Transactional
    public void deleteFound(Long id, Long adminId) {
        FoundItem item = foundItemMapper.selectById(id);
        if (item == null) {
            throw BusinessException.notFound("招领信息不存在");
        }
        foundItemService.adminDelete(id);
        operationLogService.log(adminId, "FOUND_DELETE", "FOUND", id, "删除违规/失效信息「" + item.getName() + "」");
    }

    public PageResult<OperationLogVO> logs(int page, int size) {
        page = Math.max(1, page);
        size = Math.min(100, Math.max(1, size));
        Page<OperationLog> pageData = operationLogMapper.selectPage(new Page<>(page, size),
                Wrappers.<OperationLog>lambdaQuery().orderByDesc(OperationLog::getCreatedAt));
        Set<Long> adminIds = pageData.getRecords().stream()
                .map(OperationLog::getAdminId).collect(Collectors.toSet());
        Map<Long, User> admins = adminIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectBatchIds(adminIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        List<OperationLogVO> records = new ArrayList<>();
        for (OperationLog log : pageData.getRecords()) {
            OperationLogVO vo = new OperationLogVO();
            vo.setId(log.getId());
            vo.setAdminId(log.getAdminId());
            User admin = admins.get(log.getAdminId());
            vo.setAdminName(admin == null ? "未知管理员" : admin.getNickname());
            vo.setAction(log.getAction());
            vo.setTargetType(log.getTargetType());
            vo.setTargetId(log.getTargetId());
            vo.setDetail(log.getDetail());
            vo.setIp(log.getIp());
            vo.setCreatedAt(log.getCreatedAt());
            records.add(vo);
        }
        return PageResult.of(pageData, records);
    }

    private AdminUserVO toAdminUserVO(User user) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setContact(user.getContact());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setLastLoginAt(user.getLastLoginAt());
        vo.setCreatedAt(user.getCreatedAt());
        vo.setLostCount(lostItemMapper.selectCount(Wrappers.<LostItem>lambdaQuery()
                .eq(LostItem::getUserId, user.getId())));
        vo.setFoundCount(foundItemMapper.selectCount(Wrappers.<FoundItem>lambdaQuery()
                .eq(FoundItem::getUserId, user.getId())));
        return vo;
    }

    private String statusLabel(String status) {
        return switch (status) {
            case "ACTIVE" -> "进行中";
            case "FOUND" -> "已找回";
            case "PENDING_HANDOVER" -> "等待交接";
            case "RETURNED" -> "已归还";
            case "CLOSED" -> "已关闭";
            default -> status;
        };
    }
}
