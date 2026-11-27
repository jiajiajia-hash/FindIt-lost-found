package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.dto.AnnouncementRequest;
import com.findit.entity.Announcement;
import com.findit.entity.User;
import com.findit.mapper.AnnouncementMapper;
import com.findit.mapper.UserMapper;
import com.findit.vo.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public List<AnnouncementVO> listPublic(int limit) {
        int safeLimit = Math.min(20, Math.max(1, limit));
        return announcementMapper.selectList(Wrappers.<Announcement>lambdaQuery()
                        .eq(Announcement::getStatus, "PUBLISHED")
                        .orderByDesc(Announcement::getCreatedAt)
                        .last("LIMIT " + safeLimit))
                .stream().map(this::toVO).toList();
    }

    public List<AnnouncementVO> adminList() {
        return announcementMapper.selectList(Wrappers.<Announcement>lambdaQuery()
                        .orderByDesc(Announcement::getCreatedAt))
                .stream().map(this::toVO).toList();
    }

    @Transactional
    public AnnouncementVO create(AnnouncementRequest request, Long adminId) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle().trim());
        announcement.setContent(request.getContent().trim());
        announcement.setStatus(request.getStatus());
        announcement.setAuthorId(adminId);
        announcement.setDeleted(0);
        announcementMapper.insert(announcement);
        if ("PUBLISHED".equals(request.getStatus())) {
            broadcast(announcement);
        }
        return toVO(announcementMapper.selectById(announcement.getId()));
    }

    @Transactional
    public AnnouncementVO update(Long id, AnnouncementRequest request) {
        Announcement announcement = require(id);
        boolean shouldBroadcast = "PUBLISHED".equals(request.getStatus())
                && !"PUBLISHED".equals(announcement.getStatus());
        announcement.setTitle(request.getTitle().trim());
        announcement.setContent(request.getContent().trim());
        announcement.setStatus(request.getStatus());
        announcementMapper.updateById(announcement);
        if (shouldBroadcast) {
            broadcast(announcement);
        }
        return toVO(announcementMapper.selectById(id));
    }

    @Transactional
    public AnnouncementVO toggleStatus(Long id, String status) {
        if (!List.of("PUBLISHED", "OFFLINE").contains(status)) {
            throw BusinessException.badRequest("公告状态不合法");
        }
        Announcement announcement = require(id);
        boolean shouldBroadcast = "PUBLISHED".equals(status) && !"PUBLISHED".equals(announcement.getStatus());
        announcement.setStatus(status);
        announcementMapper.updateById(announcement);
        if (shouldBroadcast) {
            broadcast(announcement);
        }
        return toVO(announcementMapper.selectById(id));
    }

    @Transactional
    public void delete(Long id) {
        require(id);
        announcementMapper.deleteById(id);
    }

    private void broadcast(Announcement announcement) {
        List<User> users = userMapper.selectList(Wrappers.<User>lambdaQuery()
                .eq(User::getRole, BizConstants.Role.USER)
                .eq(User::getStatus, 1));
        for (User user : users) {
            notificationService.create(user.getId(), BizConstants.NotificationType.ANNOUNCEMENT,
                    "平台公告：" + announcement.getTitle(),
                    announcement.getContent().length() > 400
                            ? announcement.getContent().substring(0, 400) + "..."
                            : announcement.getContent(),
                    "/messages");
        }
    }

    private Announcement require(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw BusinessException.notFound("公告不存在");
        }
        return announcement;
    }

    private AnnouncementVO toVO(Announcement announcement) {
        AnnouncementVO vo = new AnnouncementVO();
        vo.setId(announcement.getId());
        vo.setTitle(announcement.getTitle());
        vo.setContent(announcement.getContent());
        vo.setStatus(announcement.getStatus());
        vo.setCreatedAt(announcement.getCreatedAt());
        vo.setUpdatedAt(announcement.getUpdatedAt());
        User author = userMapper.selectById(announcement.getAuthorId());
        vo.setAuthorName(author == null ? "平台管理员" : author.getNickname());
        return vo;
    }
}
