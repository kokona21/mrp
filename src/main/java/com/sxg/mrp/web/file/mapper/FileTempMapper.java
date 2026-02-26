package com.sxg.mrp.web.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sxg.mrp.web.file.entity.FileTempEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @author: jisai
 * @date: 2025/11/11 17:21
 */
public interface FileTempMapper extends BaseMapper<FileTempEntity> {

    /**
     * 根据会话ID查询临时文件记录数并加锁
     * @param sessionId 会话ID
     * @return 临时文件记录数
     */
    int selectCountBySessionIdForUpdate(@Param("sessionId") Long sessionId);
}
