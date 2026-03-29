package com.zy.aiIntelligent.domain.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zy.aiIntelligent.domain.auth.vo.LoginVO;
import com.zy.aiIntelligent.domain.auth.vo.RegisterVO;
import com.zy.aiIntelligent.domain.auth.vo.UserInfoVO;
import com.zy.aiIntelligent.domain.user.entities.Permission;
import com.zy.aiIntelligent.domain.user.entities.Role;
import com.zy.aiIntelligent.domain.user.entities.RolePermission;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.entities.UserRole;
import com.zy.aiIntelligent.domain.user.mapper.RolePermissionMapper;
import com.zy.aiIntelligent.domain.user.mapper.UserRoleMapper;
import com.zy.aiIntelligent.domain.user.services.PermissionService;
import com.zy.aiIntelligent.domain.user.services.RoleService;
import com.zy.aiIntelligent.domain.user.services.UserService;
import com.zy.aiIntelligent.domain.user.vo.UserLoginCmd;
import com.zy.aiIntelligent.domain.user.vo.UserRegisterCmd;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 认证服务
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final RoleService roleService;
    private final PermissionService permissionService;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final TokenService tokenService;

    /**
     * 用户登录
     *
     * @param cmd    登录命令
     * @param request HTTP请求
     * @return 登录响应
     */
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(UserLoginCmd cmd, HttpServletRequest request) {
        log.info("用户登录，username: {}", cmd.getUsername());

        // 用户登录验证
        User user = userService.login(cmd);

        // 创建Token
        String token = tokenService.createToken(user.getId());

        // 更新最后登录信息
        String ip = getClientIp(request);
        userService.updateLastLoginInfo(user.getId(), ip);

        // 查询用户角色
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId())
        );
        List<String> roleCodes = userRoles.stream()
                .map(ur -> roleService.getById(ur.getRoleId()).getRoleCode())
                .collect(Collectors.toList());

        // 保存角色到Session
        if (!roleCodes.isEmpty()) {
            tokenService.getTokenInfo();
        }

        return LoginVO.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .expireTime(tokenService.getTokenTimeout())
                .build();
    }

    /**
     * 用户注册
     *
     * @param cmd 注册命令
     * @return 注册响应
     */
    @Transactional(rollbackFor = Exception.class)
    public RegisterVO register(UserRegisterCmd cmd) {
        log.info("用户注册，username: {}", cmd.getUsername());

        Long userId = userService.register(cmd);

        return RegisterVO.builder()
                .userId(userId)
                .username(cmd.getUsername())
                .message("注册成功")
                .build();
    }

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    public UserInfoVO getUserInfo(Long userId) {
        log.info("获取用户信息，userId: {}", userId);

        User user = userService.getById(userId);

        // 查询用户角色
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getId())
        );
        Set<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toSet());

        List<String> roleCodes = roleIds.stream()
                .map(roleId -> roleService.getById(roleId).getRoleCode())
                .collect(Collectors.toList());

        // 查询用户权限 - 通过角色权限关联表查询
        Set<Long> permissionIds = roleIds.stream()
                .flatMap(roleId -> rolePermissionMapper.selectList(
                        new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId)
                ).stream())
                .map(RolePermission::getPermissionId)
                .collect(Collectors.toSet());

        Set<String> permissions = permissionIds.stream()
                .map(permissionId -> {
                    try {
                        return permissionService.getById(permissionId);
                    } catch (Exception e) {
                        log.warn("获取权限失败，permissionId: {}", permissionId);
                        return null;
                    }
                })
                .filter(p -> p != null && p.getPerms() != null && !p.getPerms().isEmpty())
                .map(Permission::getPerms)
                .collect(Collectors.toSet());

        return UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .realName(user.getRealName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .deptId(user.getDeptId())
                .roles(roleCodes)
                .permissions(permissions.stream().toList())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    /**
     * 用户登出
     */
    public void logout() {
        log.info("用户登出，userId: {}", tokenService.getUserId());
        tokenService.logout();
    }

    /**
     * 获取客户端IP
     *
     * @param request HTTP请求
     * @return IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
