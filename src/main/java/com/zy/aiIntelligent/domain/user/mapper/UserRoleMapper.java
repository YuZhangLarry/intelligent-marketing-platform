package com.zy.aiIntelligent.domain.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.user.entities.UserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联Mapper
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
}
