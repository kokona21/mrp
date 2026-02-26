package com.sxg.mrp.web.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.file.entity.FileSessionEntity;
import com.sxg.mrp.web.file.enums.FileUploadBizType;
import com.sxg.mrp.web.file.form.EditUploadSessionForm;
import jakarta.validation.Valid;

/**
 * @author: jisai
 * @date: 2025/11/11 17:21
 */
public interface FileSessionService extends IService<FileSessionEntity> {

    /**
     * 创建上传会话
     * @return 会话ID
     */
    Long createUploadSession(FileUploadBizType uploadBizType);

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

    /**
     * 创建编辑上传会话
     * @param sessionForm 会话表单
     * @return 会话ID
     */
    Long createEditUploadSession(@Valid EditUploadSessionForm sessionForm);

    /**
     * 取消上传会话
     * @param sessionId 会话ID
     */
    void cancelUploadSession(Long sessionId);

    /**
     * 减少已上传文件数量
     * @param fileSessionId 会话ID
     */
    void subFileCount(Long fileSessionId);

    /**
     * 结束文件上传会话
     * @param fileSessionId 会话ID
     */
    void finishFileSession(Long fileSessionId);
}
