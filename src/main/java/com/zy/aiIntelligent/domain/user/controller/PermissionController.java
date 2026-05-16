package com.zy.aiIntelligent.domain.user.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zy.aiIntelligent.domain.user.entities.Permission;
import com.zy.aiIntelligent.domain.user.services.PermissionService;
import com.zy.aiIntelligent.shared.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    /**
     * 创建权限
     *
     * @param permission 权限信息
     * @return 权限
     */
    @PostMapping
    @SaCheckRole("ROLE_ADMIN")
    public Result<Permission> createPermission(@RequestBody Permission permission) {
        log.info("创建权限，permissionCode: {}", permission.getPermissionCode());
        Permission createdPermission = permissionService.create(permission);
        return Result.success(createdPermission);
    }

    /**
     * 更新权限
     *
     * @param permission 权限信息
     * @return 权限
     */
    @PutMapping
    @SaCheckRole("ROLE_ADMIN")
    public Result<Permission> updatePermission(@RequestBody Permission permission) {
        log.info("更新权限，permissionId: {}", permission.getId());
        Permission updatedPermission = permissionService.update(permission);
        return Result.success(updatedPermission);
    }

    /**
     * 根据ID查询权限
     *
     * @param permissionId 权限ID
     * @return 权限信息
     */
    @GetMapping("/{permissionId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Permission> getPermissionById(@PathVariable Long permissionId) {
        log.info("查询权限信息，permissionId: {}", permissionId);
        Permission permission = permissionService.getById(permissionId);
        return Result.success(permission);
    }

    /**
     * 根据父权限ID查询子权限列表
     *
     * @param parentId 父权限ID
     * @return 权限列表
     */
    @GetMapping("/children/{parentId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<List<Permission>> getPermissionsByParentId(@PathVariable Long parentId) {
        log.info("查询子权限列表，parentId: {}", parentId);
        List<Permission> permissions = permissionService.listByParentId(parentId);
        return Result.success(permissions);
    }

    /**
     * 分页查询权限列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 权限分页数据
     */
    @GetMapping("/page")
    @SaCheckRole("ROLE_ADMIN")
    public Result<IPage<Permission>> pagePermissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("分页查询权限列表，page: {}, size: {}", page, size);

        IPage<Permission> permissionPage = permissionService.page(page, size);

        return Result.success(permissionPage);
    }

    /**
     * 查询所有权限
     *
     * @return 权限列表
     */
    @GetMapping("/list")
    @SaCheckRole("ROLE_ADMIN")
    public Result<List<Permission>> listAllPermissions() {
        log.info("查询所有权限");
        List<Permission> permissions = permissionService.listAll();
        return Result.success(permissions);
    }

    /**
     * 删除权限
     *
     * @param permissionId 权限ID
     * @return 成功响应
     */
    @DeleteMapping("/{permissionId}")
    @SaCheckRole("ROLE_ADMIN")
    public Result<Void> deletePermission(@PathVariable Long permissionId) {
        log.info("删除权限，permissionId: {}", permissionId);
        permissionService.delete(permissionId);
        return Result.success();
    }
}
