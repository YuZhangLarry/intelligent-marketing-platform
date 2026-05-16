package com.zy.aiIntelligent.domain.user.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.user.entities.Permission;
import com.zy.aiIntelligent.domain.user.entities.RolePermission;
import com.zy.aiIntelligent.domain.user.mapper.PermissionMapper;
import com.zy.aiIntelligent.domain.user.mapper.RolePermissionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 权限服务
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    /**
     * 创建权限
     *
     * @param permission 权限信息
     * @return 权限
     */
    @Transactional(rollbackFor = Exception.class)
    public Permission create(Permission permission) {
        log.info("创建权限，permissionCode: {}", permission.getPermissionCode());

        // 检查权限编码是否已存在
        if (existsByPermissionCode(permission.getPermissionCode())) {
            throw new IllegalArgumentException("权限编码已存在");
        }

        permissionMapper.insert(permission);
        log.info("创建权限成功，permissionId: {}", permission.getId());
        return permission;
    }

    /**
     * 更新权限
     *
     * @param permission 权限信息
     * @return 权限
     */
    @Transactional(rollbackFor = Exception.class)
    public Permission update(Permission permission) {
        log.info("更新权限，permissionId: {}", permission.getId());

        Permission existPermission = permissionMapper.selectById(permission.getId());
        if (existPermission == null) {
            throw new IllegalArgumentException("权限不存在");
        }

        // 检查权限编码是否被其他权限使用
        if (!existPermission.getPermissionCode().equals(permission.getPermissionCode())
                && existsByPermissionCode(permission.getPermissionCode())) {
            throw new IllegalArgumentException("权限编码已存在");
        }

        permissionMapper.updateById(permission);
        log.info("更新权限成功，permissionId: {}", permission.getId());
        return permission;
    }

    /**
     * 根据ID查询权限
     *
     * @param permissionId 权限ID
     * @return 权限信息
     */
    public Permission getById(Long permissionId) {
        Permission permission = permissionMapper.selectById(permissionId);
        if (permission == null) {
            throw new IllegalArgumentException("权限不存在");
        }
        return permission;
    }

    /**
     * 根据权限编码查询权限
     *
     * @param permissionCode 权限编码
     * @return 权限信息
     */
    public Optional<Permission> getByPermissionCode(String permissionCode) {
        return Optional.ofNullable(permissionMapper.selectOne(
                new LambdaQueryWrapper<Permission>().eq(Permission::getPermissionCode, permissionCode)
        ));
    }

    /**
     * 检查权限编码是否存在
     *
     * @param permissionCode 权限编码
     * @return 是否存在
     */
    public boolean existsByPermissionCode(String permissionCode) {
        return permissionMapper.selectCount(
                new LambdaQueryWrapper<Permission>().eq(Permission::getPermissionCode, permissionCode)
        ) > 0;
    }

    /**
     * 根据父权限ID查询权限列表
     *
     * @param parentId 父权限ID
     * @return 权限列表
     */
    public List<Permission> listByParentId(Long parentId) {
        return permissionMapper.selectList(
                new LambdaQueryWrapper<Permission>().eq(Permission::getParentId, parentId)
        );
    }

    /**
     * 根据权限类型查询权限列表
     *
     * @param permissionType 权限类型
     * @return 权限列表
     */
    public List<Permission> listByPermissionType(Integer permissionType) {
        return permissionMapper.selectList(
                new LambdaQueryWrapper<Permission>().eq(Permission::getPermissionType, permissionType)
        );
    }

    /**
     * 分页查询权限
     *
     * @param page 页码
     * @param size 每页大小
     * @return 权限分页数据
     */
    public IPage<Permission> page(int page, int size) {
        return permissionMapper.selectPage(new Page<>(page, size), null);
    }

    /**
     * 查询所有权限
     *
     * @return 权限列表
     */
    public List<Permission> listAll() {
        return permissionMapper.selectList(null);
    }

    /**
     * 删除权限
     *
     * @param permissionId 权限ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long permissionId) {
        log.info("删除权限，permissionId: {}", permissionId);

        if (permissionMapper.selectById(permissionId) == null) {
            throw new IllegalArgumentException("权限不存在");
        }

        // 检查是否有子权限
        List<Permission> children = listByParentId(permissionId);
        if (!children.isEmpty()) {
            throw new IllegalArgumentException("该权限下有子权限，无法删除");
        }

        // 删除角色权限关联
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getPermissionId, permissionId)
        );

        permissionMapper.deleteById(permissionId);
        log.info("删除权限成功，permissionId: {}", permissionId);
    }
}
