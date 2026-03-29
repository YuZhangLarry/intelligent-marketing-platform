package com.zy.aiIntelligent.domain.user.controller;

import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.services.UserService;
import com.zy.aiIntelligent.domain.user.vo.UserVO;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户信息控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/current")
    public Result<UserVO> getCurrentUser() {
        Long userId = tokenService.getUserId();
        User user = userService.getById(userId);
        return Result.success(convertToVO(user));
    }

    /**
     * 转换为VO
     *
     * @param user 用户实体
     * @return 用户VO
     */
    private UserVO convertToVO(User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .realName(user.getRealName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .deptId(user.getDeptId())
                .lastLoginAt(user.getLastLoginAt())
                .lastLoginIp(user.getLastLoginIp())
                .build();
    }
}
