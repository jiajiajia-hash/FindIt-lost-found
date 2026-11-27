package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.dto.ChangePasswordRequest;
import com.findit.dto.UpdateProfileRequest;
import com.findit.entity.ClaimRecord;
import com.findit.entity.Favorite;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import com.findit.entity.Notification;
import com.findit.entity.User;
import com.findit.mapper.ClaimRecordMapper;
import com.findit.mapper.FavoriteMapper;
import com.findit.mapper.FoundItemMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.mapper.NotificationMapper;
import com.findit.mapper.UserMapper;
import com.findit.vo.UserStatsVO;
import com.findit.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final LostItemMapper lostItemMapper;
    private final FoundItemMapper foundItemMapper;
    private final FavoriteMapper favoriteMapper;
    private final ClaimRecordMapper claimRecordMapper;
    private final NotificationMapper notificationMapper;
    private final PasswordEncoder passwordEncoder;

    public UserVO getMe(Long userId) {
        User user = requireUser(userId);
        return UserVO.from(user);
    }

    @Transactional
    public UserVO updateProfile(Long userId, UpdateProfileRequest request) {
        User user = requireUser(userId);
        user.setNickname(request.getNickname().trim());
        String avatar = request.getAvatar();
        if (!StringUtils.hasText(avatar)) {
            user.setAvatar(null);
        } else {
            String trimmed = avatar.trim();
            if (!trimmed.startsWith("/uploads/") && !trimmed.startsWith("/demo/")) {
                throw BusinessException.badRequest("头像地址不合法，请重新上传");
            }
            user.setAvatar(trimmed);
        }
        user.setContact(StringUtils.hasText(request.getContact()) ? request.getContact().trim() : null);
        userMapper.updateById(user);
        return UserVO.from(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw BusinessException.badRequest("两次输入的新密码不一致");
        }
        User user = requireUser(userId);
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw BusinessException.badRequest("当前密码不正确");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw BusinessException.badRequest("新密码不能与当前密码相同");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    public UserStatsVO stats(Long userId) {
        UserStatsVO vo = new UserStatsVO();
        vo.setLostCount(lostItemMapper.selectCount(Wrappers.<LostItem>lambdaQuery()
                .eq(LostItem::getUserId, userId)));
        vo.setFoundCount(foundItemMapper.selectCount(Wrappers.<FoundItem>lambdaQuery()
                .eq(FoundItem::getUserId, userId)));
        vo.setFavoriteCount(favoriteMapper.selectCount(Wrappers.<Favorite>lambdaQuery()
                .eq(Favorite::getUserId, userId)));
        vo.setClaimCount(claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getClaimantId, userId)));
        vo.setReceivedPendingCount(claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getOwnerId, userId)
                .eq(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING)));
        vo.setUnreadCount(notificationMapper.selectCount(Wrappers.<Notification>lambdaQuery()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)));
        return vo;
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return user;
    }
}
