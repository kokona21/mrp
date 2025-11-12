package com.sxg.mrp.web.file.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.entity.FileSessionEntity;
import com.sxg.mrp.web.file.enums.FileSessionStatus;
import com.sxg.mrp.web.file.mapper.FileSessionMapper;
import com.sxg.mrp.web.file.service.FileSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author: jisai
 * @date: 2025/11/11 17:21
 */
@Slf4j
@Service
public class FileSessionServiceImpl extends ServiceImpl<FileSessionMapper, FileSessionEntity> implements FileSessionService {

    /**
     * 创建上传会话
     * @return 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public Long createUploadSession() {
        FileSessionEntity entity = new FileSessionEntity();
        entity.setMaxFiles(5);
        entity.setUploadedCount(0);
        entity.setStatus(FileSessionStatus.UPLOADING.getStatus());
        this.save(entity);
        return entity.getId();
    }

    /**
     * 更新已上传文件数量
     * @param sessionId 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void updateUploadedFileCount(Long sessionId) {
        FileSessionEntity session = this.getById(sessionId);
        if (session == null) {
            throw new CommonException("上传会话不存在");
        }
        FileSessionEntity updateEntity = new FileSessionEntity();
        updateEntity.setId(sessionId);
        updateEntity.setVersion(updateEntity.getVersion());
        updateEntity.setUploadedCount(session.getUploadedCount() + 1);
        this.updateById(updateEntity);
    }

    /**
     * 完成文件上传会话
     * @param fileSessionId 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void completeFileSession(Long fileSessionId) {
        FileSessionEntity session = this.getById(fileSessionId);
        if (session == null) {
            return;
        }
        FileSessionEntity updateEntity = new FileSessionEntity();
        updateEntity.setId(fileSessionId);
        updateEntity.setVersion(session.getVersion());
        updateEntity.setStatus(FileSessionStatus.USED.getStatus());
        this.updateById(updateEntity);
    }
}
