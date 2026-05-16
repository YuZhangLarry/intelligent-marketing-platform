package com.zy.aiIntelligent.domain.user.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zy.aiIntelligent.domain.user.entities.Role;
import com.zy.aiIntelligent.domain.user.services.RoleService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /**
     * 创建角色
     *
     * @param role 角色信息
     * @return 角色
     */
    @PostMapping
    @SaCheckRole("ROLE_ADMIN")
    public Result<Role> createRole(@RequestBody Role role) {
        log.info("创建角色，roleCode: {}", role.getRoleCode());
        Role createdRole = roleService.create(role);
        return Result.success(createdRole);
    }

    /**
     * 更新角色
     *
     * @param role 角色信息
     * @return 角色
     */
    @PutMapping
    @SaCheckRole("ROLE_ADMIN")
    public Result<Role> updateRole(@RequestBody Role role) {
        log.info("更新角色，roleId: {}", role.getId());
        Role updatedRole = roleService.update(role);
        return Result.success(updatedRole);
    }

    /**
     * 根据ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    @GetMapping("/{roleId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Role> getRoleById(@PathVariable Long roleId) {
        log.info("查询角色信息，roleId: {}", roleId);
        Role role = roleService.getById(roleId);
        return Result.success(role);
    }

    /**
     * 分页查询角色列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 角色分页数据
     */
    @GetMapping("/page")
    @SaCheckRole("ROLE_ADMIN")
    public Result<IPage<Role>> pageRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("分页查询角色列表，page: {}, size: {}", page, size);

        IPage<Role> rolePage = roleService.page(page, size);

        return Result.success(rolePage);
    }

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    @GetMapping("/list")
    public Result<java.util.List<Role>> listAllRoles() {
        log.info("查询所有角色");
        java.util.List<Role> roles = roleService.listAll();
        return Result.success(roles);
    }

    /**
     * 删除角色
     *
     * @param roleId 角色ID
     * @return 成功响应
     */
    @DeleteMapping("/{roleId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> deleteRole(@PathVariable Long roleId) {
        log.info("删除角色，roleId: {}", roleId);
        roleService.delete(roleId);
        return Result.success();
    }

    /**
     * 获取角色的权限ID列表
     *
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    @GetMapping("/{roleId}/permissions")
    @SaCheckRole("ROLE_ADMIN")
    public Result<List<Long>> getRolePermissions(@PathVariable Long roleId) {
        log.info("获取角色权限，roleId: {}", roleId);
        return Result.success(roleService.getPermissionIdsByRoleId(roleId));
    }

    /**
     * 为角色分配权限
     *
     * @param roleId       角色ID
     * @param permissionIds 权限ID列表
     * @return 成功响应
     */
    @PutMapping("/{roleId}/permissions")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> assignPermissions(@PathVariable Long roleId, @RequestBody List<Long> permissionIds) {
        log.info("分配角色权限，roleId: {}, count: {}", roleId, permissionIds.size());
        roleService.assignPermissions(roleId, permissionIds);
        return Result.success();
    }
}
