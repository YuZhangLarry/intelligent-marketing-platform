package com.zy.aiIntelligent.domain.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.user.entities.RolePermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限关联Mapper
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {
}
