package com.sxg.mrp.web.file.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.entity.FileUploadSessionEntity;
import com.sxg.mrp.web.file.mapper.FileUploadSessionMapper;
import com.sxg.mrp.web.file.service.FileUploadSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author: jisai
 * @date: 2025/11/11 17:21
 */
@Slf4j
@Service
public class FileUploadSessionServiceImpl extends ServiceImpl<FileUploadSessionMapper, FileUploadSessionEntity> implements FileUploadSessionService {

    /**
     * 创建上传会话
     * @return 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public Long createUploadSession() {
        FileUploadSessionEntity entity = new FileUploadSessionEntity();
        entity.setMaxFiles(5);
        entity.setUploadedFiles(0);
        entity.setStatus(0);
        this.save(entity);
        return entity.getId();
    }
}
