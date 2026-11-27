package com.findit.vo;

import com.findit.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBriefVO {
    private Long id;
    private String nickname;
    private String avatar;

    public static UserBriefVO from(User user) {
        if (user == null) {
            return null;
        }
        return new UserBriefVO(user.getId(), user.getNickname(), user.getAvatar());
    }
}
