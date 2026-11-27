package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.dto.CreateReportRequest;
import com.findit.dto.HandleReportRequest;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import com.findit.entity.ReportRecord;
import com.findit.entity.User;
import com.findit.mapper.FoundItemMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.mapper.ReportRecordMapper;
import com.findit.mapper.UserMapper;
import com.findit.vo.ReportVO;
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
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRecordMapper reportMapper;
    private final LostItemMapper lostItemMapper;
    private final FoundItemMapper foundItemMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;
    private final OperationLogService operationLogService;

    @Transactional
    public ReportVO create(CreateReportRequest request, Long userId) {
        String itemTitle = requireItemTitle(request.getItemType(), request.getItemId());
        Long duplicate = reportMapper.selectCount(Wrappers.<ReportRecord>lambdaQuery()
                .eq(ReportRecord::getReporterId, userId)
                .eq(ReportRecord::getItemType, request.getItemType())
                .eq(ReportRecord::getItemId, request.getItemId())
                .eq(ReportRecord::getStatus, BizConstants.ReportStatus.PENDING));
        if (duplicate > 0) {
            throw BusinessException.conflict("你已提交过针对该信息的举报，请等待处理");
        }
        ReportRecord report = new ReportRecord();
        report.setReporterId(userId);
        report.setItemType(request.getItemType());
        report.setItemId(request.getItemId());
        report.setReason(request.getReason().trim());
        report.setDescription(StringUtils.hasText(request.getDescription()) ? request.getDescription().trim() : null);
        report.setStatus(BizConstants.ReportStatus.PENDING);
        reportMapper.insert(report);

        List<User> admins = userMapper.selectList(Wrappers.<User>lambdaQuery()
                .eq(User::getRole, BizConstants.Role.ADMIN)
                .eq(User::getStatus, 1));
        for (User admin : admins) {
            notificationService.create(admin.getId(), BizConstants.NotificationType.REPORT,
                    "收到新的举报", "内容「" + itemTitle + "」被举报：" + report.getReason(),
                    "/admin/reports");
        }
        return toVO(report);
    }

    public PageResult<ReportVO> adminList(int page, int size, String status) {
        page = Math.max(1, page);
        size = Math.min(100, Math.max(1, size));
        var wrapper = Wrappers.<ReportRecord>lambdaQuery()
                .orderByDesc(ReportRecord::getCreatedAt)
                .orderByDesc(ReportRecord::getId);
        if (StringUtils.hasText(status)) {
            if (!List.of(BizConstants.ReportStatus.PENDING, BizConstants.ReportStatus.HANDLED,
                    BizConstants.ReportStatus.REJECTED).contains(status)) {
                throw BusinessException.badRequest("举报状态不合法");
            }
            wrapper.eq(ReportRecord::getStatus, status);
        }
        Page<ReportRecord> pageData = reportMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageData, toVOs(pageData.getRecords()));
    }

    @Transactional
    public ReportVO handle(Long reportId, HandleReportRequest request, Long adminId) {
        ReportRecord report = reportMapper.selectById(reportId);
        if (report == null) {
            throw BusinessException.notFound("举报记录不存在");
        }
        if (!BizConstants.ReportStatus.PENDING.equals(report.getStatus())) {
            throw BusinessException.conflict("该举报已处理，不能重复操作");
        }
        report.setStatus(request.getStatus());
        report.setHandleNote(request.getHandleNote().trim());
        report.setHandledBy(adminId);
        report.setHandledAt(LocalDateTime.now());
        reportMapper.updateById(report);
        notificationService.create(report.getReporterId(), BizConstants.NotificationType.REPORT,
                "你的举报已处理",
                "处理结果：" + ("HANDLED".equals(request.getStatus()) ? "举报成立" : "未通过举报")
                        + "。处理说明：" + report.getHandleNote(),
                "/messages");
        operationLogService.log(adminId, "REPORT_HANDLE", "REPORT", reportId,
                request.getStatus() + "：" + report.getHandleNote());
        return toVO(reportMapper.selectById(reportId));
    }

    private String requireItemTitle(String itemType, Long itemId) {
        if (BizConstants.ItemType.LOST.equals(itemType)) {
            LostItem item = lostItemMapper.selectById(itemId);
            if (item == null) {
                throw BusinessException.notFound("被举报的失物信息不存在");
            }
            return item.getName();
        }
        if (BizConstants.ItemType.FOUND.equals(itemType)) {
            FoundItem item = foundItemMapper.selectById(itemId);
            if (item == null) {
                throw BusinessException.notFound("被举报的招领信息不存在");
            }
            return item.getName();
        }
        throw BusinessException.badRequest("物品类型不合法");
    }

    private List<ReportVO> toVOs(List<ReportRecord> reports) {
        if (reports == null || reports.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> userIds = new java.util.HashSet<>();
        reports.forEach(r -> {
            userIds.add(r.getReporterId());
            if (r.getHandledBy() != null) {
                userIds.add(r.getHandledBy());
            }
        });
        Map<Long, User> users = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        List<ReportVO> result = new ArrayList<>();
        for (ReportRecord report : reports) {
            ReportVO vo = base(report);
            vo.setReporter(UserBriefVO.from(users.get(report.getReporterId())));
            if (report.getHandledBy() != null) {
                User admin = users.get(report.getHandledBy());
                vo.setHandledByName(admin == null ? null : admin.getNickname());
            }
            result.add(vo);
        }
        return result;
    }

    private ReportVO toVO(ReportRecord report) {
        ReportVO vo = base(report);
        User reporter = userMapper.selectById(report.getReporterId());
        vo.setReporter(UserBriefVO.from(reporter));
        if (report.getHandledBy() != null) {
            User admin = userMapper.selectById(report.getHandledBy());
            vo.setHandledByName(admin == null ? null : admin.getNickname());
        }
        return vo;
    }

    private ReportVO base(ReportRecord report) {
        ReportVO vo = new ReportVO();
        vo.setId(report.getId());
        vo.setItemType(report.getItemType());
        vo.setItemId(report.getItemId());
        vo.setReason(report.getReason());
        vo.setDescription(report.getDescription());
        vo.setStatus(report.getStatus());
        vo.setHandleNote(report.getHandleNote());
        vo.setHandledAt(report.getHandledAt());
        vo.setCreatedAt(report.getCreatedAt());
        try {
            vo.setItemTitle(requireItemTitle(report.getItemType(), report.getItemId()));
        } catch (BusinessException ex) {
            vo.setItemTitle("已删除的内容");
        }
        return vo;
    }
}
