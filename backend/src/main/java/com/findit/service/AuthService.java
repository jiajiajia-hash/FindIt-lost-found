package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BizConstants;
import com.findit.common.BusinessException;
import com.findit.dto.LoginRequest;
import com.findit.dto.RegisterRequest;
import com.findit.entity.User;
import com.findit.mapper.UserMapper;
import com.findit.security.JwtService;
import com.findit.vo.LoginVO;
import com.findit.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UserVO register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw BusinessException.badRequest("两次输入的密码不一致");
        }
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        Long count = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, username)
                .or()
                .eq(User::getEmail, email));
        if (count > 0) {
            throw BusinessException.conflict("用户名或邮箱已被注册");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname())
                ? request.getNickname().trim() : "校园用户" + System.currentTimeMillis() % 10000);
        user.setRole(BizConstants.Role.USER);
        user.setStatus(1);
        user.setDeleted(0);
        userMapper.insert(user);
        return UserVO.from(user);
    }

    @Transactional
    public LoginVO login(LoginRequest request) {
        String identifier = request.getIdentifier().trim();
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .and(wrapper -> wrapper.eq(User::getUsername, identifier)
                        .or().eq(User::getEmail, identifier.toLowerCase(Locale.ROOT)))
                .last("LIMIT 1"));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw BusinessException.unauthorized("用户名/邮箱或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw BusinessException.forbidden("账号已被禁用，请联系管理员");
        }
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);
        String token = jwtService.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(token, UserVO.from(user));
    }

    public UserVO me(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return UserVO.from(user);
    }
}
