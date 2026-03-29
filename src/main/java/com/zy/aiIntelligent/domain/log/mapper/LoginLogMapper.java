package com.zy.aiIntelligent.domain.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.log.entities.LoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志Mapper
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
}
