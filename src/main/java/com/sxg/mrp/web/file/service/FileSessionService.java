package com.sxg.mrp.web.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.file.entity.FileSessionEntity;

/**
 * @author: jisai
 * @date: 2025/11/11 17:21
 */
public interface FileSessionService extends IService<FileSessionEntity> {

    /**
     * 创建上传会话
     * @return 会话ID
     */
    Long createUploadSession();

    /**
     * 更新已上传文件数量
     * @param sessionId 会话ID
     */
    void updateUploadedFileCount(Long sessionId);

    /**
     * 完成文件上传会话
     * @param fileSessionId 会话ID
     */
    void completeFileSession(Long fileSessionId);
}
