package com.sxg.mrp.web.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.file.entity.FileTempEntity;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/11 17:22
 */
public interface FileTempService extends IService<FileTempEntity> {

    /**
     * 保存临时文件记录
     * @param fileId 文件ID
     * @param sessionId 会话ID
     */
    void saveTempFileRecord(Long fileId, Long sessionId);

    /**
     * 根据会话ID获取文件ID列表
     * @param fileSessionId 会话ID
     * @return 文件ID列表
     */
    List<Long> listFileIdsBySessionId(Long fileSessionId);

    /**
     * 构建原始文件记录 用于编辑业务
     * @param fileSessionId 会话ID
     * @param originFileIds 原始文件ID列表
     */
    void buildOriginFileRecords(Long fileSessionId, List<Long> originFileIds);

    /**
     * 删除上传文件
     * @param sessionId 会话ID
     * @param fileId 文件ID
     */
    void deletedUploadFile(Long sessionId, Long fileId);
}
