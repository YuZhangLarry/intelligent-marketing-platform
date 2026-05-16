package com.zy.aiIntelligent.domain.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.user.entities.ApiKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * API密钥Mapper
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Mapper
public interface ApiKeyMapper extends BaseMapper<ApiKey> {

    /**
     * 查询用户的所有API密钥
     *
     * @param userId 用户ID
     * @return API密钥列表
     */
    List<ApiKey> selectByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的有效API密钥
     *
     * @param userId 用户ID
     * @return API密钥列表
     */
    List<ApiKey> selectActiveByUserId(@Param("userId") Long userId);

    /**
     * 根据accessKey查询API密钥
     *
     * @param accessKey 访问密钥
     * @return API密钥
     */
    ApiKey selectByAccessKey(@Param("accessKey") String accessKey);

    /**
     * 更新最后使用时间
     *
     * @param id        密钥ID
     * @param lastUsedAt 最后使用时间
     * @return 影响行数
     */
    int updateLastUsedAt(@Param("id") Long id, @Param("lastUsedAt") LocalDateTime lastUsedAt);
}
