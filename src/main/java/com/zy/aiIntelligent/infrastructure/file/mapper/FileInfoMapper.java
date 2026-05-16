package com.zy.aiIntelligent.infrastructure.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zy.aiIntelligent.infrastructure.file.entities.FileInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 文件信息Mapper
 *
 * @author AI Assistant
 * @since 2026-03-20
 */
@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfo> {

    /**
     * 根据MD5和分类查询文件
     *
     * @param fileMd5     文件MD5
     * @param fileCategory 文件分类
     * @return 文件信息
     */
    default FileInfo findByMd5AndCategory(String fileMd5, String fileCategory) {
        return selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getFileMd5, fileMd5)
                .eq(FileInfo::getFileCategory, fileCategory)
                .eq(FileInfo::getStatus, 1));
    }

    /**
     * 增加引用计数
     *
     * @param id 文件ID
     * @return 影响行数
     */
    default int incrementReferenceCount(Long id) {
        return update(null, com.baomidou.mybatisplus.core.toolkit.Wrappers.lambdaUpdate(FileInfo.class)
                .eq(FileInfo::getId, id)
                .setSql("reference_count = reference_count + 1"));
    }
}
