package com.zy.aiIntelligent.config;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zy.aiIntelligent.domain.user.entities.Permission;
import com.zy.aiIntelligent.domain.user.entities.Role;
import com.zy.aiIntelligent.domain.user.entities.RolePermission;
import com.zy.aiIntelligent.domain.user.entities.UserRole;
import com.zy.aiIntelligent.domain.user.mapper.RolePermissionMapper;
import com.zy.aiIntelligent.domain.user.mapper.UserRoleMapper;
import com.zy.aiIntelligent.domain.user.services.PermissionService;
import com.zy.aiIntelligent.domain.user.services.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sa-Token权限认证接口实现
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final RoleService roleService;
    private final PermissionService permissionService;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;

    /**
     * 返回指定账号id所拥有的权限码集合
     *
     * @param loginId   账号id
     * @param loginType 账号类型
     * @return 权限码集合
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        log.debug("获取用户权限列表，userId: {}", loginId);

        Long userId = Long.parseLong(loginId.toString());

        // 查询用户角色
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        Set<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toSet());

        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询角色权限关联，获取用户拥有的权限ID
        Set<Long> permissionIds = roleIds.stream()
                .flatMap(roleId -> rolePermissionMapper.selectList(
                        new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId)
                ).stream())
                .map(RolePermission::getPermissionId)
                .collect(Collectors.toSet());

        if (permissionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 根据权限ID查询权限详情
        List<String> permissions = permissionIds.stream()
                .map(permissionId -> {
                    try {
                        Permission permission = permissionService.getById(permissionId);
                        return permission;
                    } catch (Exception e) {
                        log.warn("获取权限失败，permissionId: {}", permissionId);
                        return null;
                    }
                })
                .filter(p -> p != null && p.getPerms() != null && !p.getPerms().isEmpty())
                .map(Permission::getPerms)
                .collect(Collectors.toList());

        log.debug("用户权限列表：{}", permissions);
        return permissions;
    }

    /**
     * 返回指定账号id所拥有的角色标识集合
     *
     * @param loginId   账号id
     * @param loginType 账号类型
     * @return 角色标识集合
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        log.debug("获取用户角色列表，userId: {}", loginId);

        Long userId = Long.parseLong(loginId.toString());

        // 查询用户角色
        List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        List<String> roleCodes = userRoles.stream()
                .map(userRole -> {
                    try {
                        Role role = roleService.getById(userRole.getRoleId());
                        return role.getRoleCode();
                    } catch (Exception e) {
                        log.error("获取角色失败，roleId: {}", userRole.getRoleId(), e);
                        return null;
                    }
                })
                .filter(code -> code != null)
                .collect(Collectors.toList());

        log.debug("用户角色列表：{}", roleCodes);
        return roleCodes;
    }
}
