package com.zy.aiIntelligent.domain.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.log.entities.Log;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统日志Mapper
 */
@Mapper
public interface LogMapper extends BaseMapper<Log> {
}
