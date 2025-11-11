package com.sxg.mrp.web.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.file.entity.FileUploadSessionEntity;

/**
 * @author: jisai
 * @date: 2025/11/11 17:21
 */
public interface FileUploadSessionService extends IService<FileUploadSessionEntity> {

    /**
     * 创建上传会话
     * @return 会话ID
     */
    Long createUploadSession();
}
