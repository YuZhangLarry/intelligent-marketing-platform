package com.zy.aiIntelligent.domain.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.domain.asset.entities.Asset;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI资产Mapper
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Mapper
public interface AssetMapper extends BaseMapper<Asset> {

    /**
     * 根据任务ID查询
     *
     * @param taskId 任务ID
     * @return 资产
     */
    Asset selectByTaskId(@Param("taskId") String taskId);

    /**
     * 更新资产状态
     *
     * @param id          资产ID
     * @param status      状态
     * @param url         资产URL
     * @param thumbnailUrl 缩略图URL
     * @param errorMessage 错误信息
     * @param updatedAt   更新时间
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("url") String url,
                     @Param("thumbnailUrl") String thumbnailUrl,
                     @Param("errorMessage") String errorMessage,
                     @Param("updatedAt") LocalDateTime updatedAt);

    /**
     * 批量删除用户资产
     *
     * @param userId    用户ID
     * @param assetIds 资产ID列表
     * @param deletedAt 删除时间
     * @return 影响行数
     */
    int batchDeleteByIds(@Param("userId") Long userId,
                         @Param("assetIds") List<Long> assetIds,
                         @Param("deletedAt") LocalDateTime deletedAt);
}
