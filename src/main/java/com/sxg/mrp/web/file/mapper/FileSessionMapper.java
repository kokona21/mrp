package com.sxg.mrp.web.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sxg.mrp.web.file.entity.FileSessionEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @author: jisai
 * @date: 2025/11/11 17:20
 */
public interface FileSessionMapper extends BaseMapper<FileSessionEntity> {

    /**
     * 根据ID获取会话信息并加锁
     * 数据库行锁
     * @param sessionId 会话ID
     * @return 会话信息
     */
    FileSessionEntity selectByIdForUpdate(@Param("id") Long sessionId);

    /**
     * 根据ID获取会话状态
     * @param sessionId 会话ID
     * @return 会话状态
     */
    int selectStatusById(@Param("id") Long sessionId);
}
