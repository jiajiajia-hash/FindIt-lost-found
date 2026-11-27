package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.findit.common.BusinessException;
import com.findit.common.PageResult;
import com.findit.entity.Notification;
import com.findit.mapper.NotificationMapper;
import com.findit.vo.NotificationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationMapper notificationMapper;

    @Transactional
    public void create(Long userId, String type, String title, String content, String link) {
        if (userId == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setLink(link);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    public PageResult<NotificationVO> list(Long userId, int page, int size, Boolean unreadOnly) {
        var wrapper = Wrappers.<Notification>lambdaQuery()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreatedAt)
                .orderByDesc(Notification::getId);
        if (Boolean.TRUE.equals(unreadOnly)) {
            wrapper.eq(Notification::getIsRead, 0);
        }
        Page<Notification> pageData = notificationMapper.selectPage(new Page<>(page, size), wrapper);
        List<NotificationVO> records = pageData.getRecords().stream().map(item -> {
            NotificationVO vo = new NotificationVO();
            vo.setId(item.getId());
            vo.setType(item.getType());
            vo.setTitle(item.getTitle());
            vo.setContent(item.getContent());
            vo.setLink(item.getLink());
            vo.setIsRead(item.getIsRead());
            vo.setCreatedAt(item.getCreatedAt());
            return vo;
        }).toList();
        return PageResult.of(pageData, records);
    }

    public long unreadCount(Long userId) {
        return notificationMapper.selectCount(Wrappers.<Notification>lambdaQuery()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }

    @Transactional
    public void markRead(Long userId, Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null || !userId.equals(notification.getUserId())) {
            throw BusinessException.notFound("通知不存在");
        }
        if (!Integer.valueOf(1).equals(notification.getIsRead())) {
            notification.setIsRead(1);
            notificationMapper.updateById(notification);
        }
    }

    @Transactional
    public int markAllRead(Long userId) {
        Notification update = new Notification();
        update.setIsRead(1);
        return notificationMapper.update(update, Wrappers.<Notification>lambdaUpdate()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }
}
