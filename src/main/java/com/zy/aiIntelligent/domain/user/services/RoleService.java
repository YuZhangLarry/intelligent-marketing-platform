package com.zy.aiIntelligent.domain.user.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.user.entities.Role;
import com.zy.aiIntelligent.domain.user.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 角色服务
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleMapper roleMapper;

    /**
     * 创建角色
     *
     * @param role 角色信息
     * @return 角色
     */
    @Transactional(rollbackFor = Exception.class)
    public Role create(Role role) {
        log.info("创建角色，roleCode: {}", role.getRoleCode());

        // 检查角色编码是否已存在
        if (existsByRoleCode(role.getRoleCode())) {
            throw new IllegalArgumentException("角色编码已存在");
        }

        roleMapper.insert(role);
        log.info("创建角色成功，roleId: {}", role.getId());
        return role;
    }

    /**
     * 更新角色
     *
     * @param role 角色信息
     * @return 角色
     */
    @Transactional(rollbackFor = Exception.class)
    public Role update(Role role) {
        log.info("更新角色，roleId: {}", role.getId());

        Role existRole = roleMapper.selectById(role.getId());
        if (existRole == null) {
            throw new IllegalArgumentException("角色不存在");
        }

        // 检查角色编码是否被其他角色使用
        if (!existRole.getRoleCode().equals(role.getRoleCode())
                && existsByRoleCode(role.getRoleCode())) {
            throw new IllegalArgumentException("角色编码已存在");
        }

        roleMapper.updateById(role);
        log.info("更新角色成功，roleId: {}", role.getId());
        return role;
    }

    /**
     * 根据ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    public Role getById(Long roleId) {
        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new IllegalArgumentException("角色不存在");
        }
        return role;
    }

    /**
     * 根据角色编码查询角色
     *
     * @param roleCode 角色编码
     * @return 角色信息
     */
    public Optional<Role> getByRoleCode(String roleCode) {
        return Optional.ofNullable(roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, roleCode)
        ));
    }

    /**
     * 检查角色编码是否存在
     *
     * @param roleCode 角色编码
     * @return 是否存在
     */
    public boolean existsByRoleCode(String roleCode) {
        return roleMapper.selectCount(
                new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, roleCode)
        ) > 0;
    }

    /**
     * 分页查询角色
     *
     * @param page 页码
     * @param size 每页大小
     * @return 角色分页数据
     */
    public IPage<Role> page(int page, int size) {
        // MyBatis Plus的Page是从第1页开始，前端传入的是从0开始，需要+1
        return roleMapper.selectPage(new Page<>(page + 1, size), null);
    }

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    public List<Role> listAll() {
        return roleMapper.selectList(null);
    }

    /**
     * 删除角色
     *
     * @param roleId 角色ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long roleId) {
        log.info("删除角色，roleId: {}", roleId);

        if (roleMapper.selectById(roleId) == null) {
            throw new IllegalArgumentException("角色不存在");
        }

        roleMapper.deleteById(roleId);
        log.info("删除角色成功，roleId: {}", roleId);
    }
}
