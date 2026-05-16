package com.zy.aiIntelligent.domain.user.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.user.entities.Role;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.services.RoleService;
import com.zy.aiIntelligent.domain.user.services.UserService;
import com.zy.aiIntelligent.domain.user.vo.AdminCreateUserCmd;
import com.zy.aiIntelligent.domain.user.vo.AdminUpdateUserCmd;
import com.zy.aiIntelligent.domain.user.vo.UserVO;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final TokenService tokenService;
    private final RoleService roleService;

    /**
     * 分页查询用户列表
     *
     * @param page     页码
     * @param size     每页大小
     * @param username 用户名（可选）
     * @param roleId   角色ID（可选）
     * @return 用户分页数据
     */
    @GetMapping("/page")
    @SaCheckRole("ROLE_ADMIN")
    public Result<IPage<UserVO>> pageUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long roleId) {

        log.info("分页查询用户列表，page: {}, size: {}, username: {}, roleId: {}", page, size, username, roleId);

        IPage<User> userPage = userService.page(page, size, username, roleId);

        // 转换为VO
        IPage<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        voPage.setRecords(userPage.getRecords().stream().map(this::convertToVO).toList());

        return Result.success(voPage);
    }

    /**
     * 根据ID查询用户
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<UserVO> getUserById(@PathVariable Long userId) {
        log.info("查询用户信息，userId: {}", userId);
        User user = userService.getById(userId);
        return Result.success(convertToVO(user));
    }

    /**
     * 更新用户状态
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 成功响应
     */
    @PutMapping("/{userId}/status")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam Integer status) {

        log.info("更新用户状态，userId: {}, status: {}", userId, status);
        userService.updateStatus(userId, status);
        return Result.success();
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 成功响应
     */
    @DeleteMapping("/{userId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> deleteUser(@PathVariable Long userId) {
        log.info("删除用户，userId: {}", userId);

        // 不允许删除当前登录用户
        if (tokenService.getUserId().equals(userId)) {
            return Result.error("不能删除当前登录用户");
        }

        userService.delete(userId);
        return Result.success();
    }

    /**
     * 创建用户（管理员）
     *
     * @param cmd 创建用户命令
     * @return 用户ID
     */
    @PostMapping("/create")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Long> createUser(@Valid @RequestBody AdminCreateUserCmd cmd) {
        log.info("管理员创建用户，username: {}", cmd.getUsername());
        Long userId = userService.createUserByAdmin(cmd);
        return Result.success(userId);
    }

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param cmd    更新命令
     * @return 成功响应
     */
    @PutMapping("/{userId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> updateUser(
            @PathVariable Long userId,
            @RequestBody AdminUpdateUserCmd cmd) {
        log.info("更新用户信息，userId: {}", userId);
        userService.updateUserByAdmin(userId, cmd);
        return Result.success();
    }

    /**
     * 为用户分配角色
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     * @return 成功响应
     */
    @PostMapping("/{userId}/roles")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> assignRoles(
            @PathVariable Long userId,
            @RequestBody List<Long> roleIds) {
        log.info("为用户分配角色，userId: {}, roleIds: {}", userId, roleIds);
        userService.assignRoles(userId, roleIds);
        return Result.success();
    }

    /**
     * 获取用户的角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @GetMapping("/{userId}/roles")
    @SaCheckRole("ROLE_ADMIN")
    public Result<List<Role>> getUserRoles(@PathVariable Long userId) {
        log.info("查询用户角色，userId: {}", userId);
        List<Role> roles = userService.getUserRoles(userId);
        return Result.success(roles);
    }

    /**
     * 重置用户密码
     *
     * @param userId 用户ID
     * @return 成功响应
     */
    @PostMapping("/{userId}/reset-password")
    @SaCheckRole("ROLE_ADMIN")
    public Result<String> resetPassword(@PathVariable Long userId) {
        log.info("重置用户密码，userId: {}", userId);
        String newPassword = userService.resetPassword(userId);
        return Result.success(newPassword);
    }

    /**
     * 转换为VO
     *
     * @param user 用户实体
     * @return 用户VO
     */
    private UserVO convertToVO(User user) {
        // 获取用户角色
        List<UserVO.RoleVO> roles = userService.getUserRoles(user.getId()).stream()
                .map(role -> UserVO.RoleVO.builder()
                        .id(role.getId())
                        .roleCode(role.getRoleCode())
                        .roleName(role.getRoleName())
                        .build())
                .collect(Collectors.toList());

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
                .roles(roles)
                .lastLoginAt(user.getLastLoginAt())
                .lastLoginIp(user.getLastLoginIp())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
