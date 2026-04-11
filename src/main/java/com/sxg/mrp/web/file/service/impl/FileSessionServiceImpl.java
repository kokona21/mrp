package com.sxg.mrp.web.file.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.strategy.file.FileStrategy;
import com.sxg.mrp.web.file.entity.FileSessionEntity;
import com.sxg.mrp.web.file.enums.FileSessionStatus;
import com.sxg.mrp.web.file.enums.FileSessionType;
import com.sxg.mrp.web.file.enums.FileUploadBizType;
import com.sxg.mrp.web.file.form.EditUploadSessionForm;
import com.sxg.mrp.web.file.mapper.FileSessionMapper;
import com.sxg.mrp.web.file.service.FileSessionService;
import com.sxg.mrp.web.file.service.FileTempService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/11/11 17:21
 */
@Slf4j
@Service
public class FileSessionServiceImpl extends ServiceImpl<FileSessionMapper, FileSessionEntity> implements FileSessionService {

    @Resource
    private ApplicationContext applicationContext;

    private final Map<FileUploadBizType, FileStrategy> fileStrategyMap = new HashMap<>(FileUploadBizType.values().length);

    @Resource
    private FileTempService fileTempService;

    /**
     * 在应用启动完成后，初始化文件上传策略映射
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initFileStrategyMap() {
        for (FileUploadBizType uploadBizType : FileUploadBizType.values()) {
            Class<? extends FileStrategy> bizServiceClass = uploadBizType.getBizServiceClass();
            if (bizServiceClass != null) {
                fileStrategyMap.put(uploadBizType, applicationContext.getBean(bizServiceClass));
            }
        }
    }


    /**
     * 创建上传会话
     * @return 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public Long createUploadSession(FileUploadBizType uploadBizType) {
        FileSessionEntity entity = new FileSessionEntity();
        entity.setBizType(uploadBizType.getType());
        entity.setMaxFiles(uploadBizType.getMaxFiles());
        entity.setUploadedCount(0);
        entity.setStatus(FileSessionStatus.UPLOADING.getStatus());
        entity.setSessionType(FileSessionType.ADD.getType());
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
            return;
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

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public Long createEditUploadSession(EditUploadSessionForm sessionForm) {
        Integer bizType = sessionForm.getBizType();
        Long bizId = sessionForm.getBizId();
        FileUploadBizType uploadBizType = FileUploadBizType.of(bizType);
        if (uploadBizType == null) {
            throw new CommonException("无效的业务类型");
        }
        FileStrategy fileStrategy = fileStrategyMap.get(uploadBizType);
        if (fileStrategy == null) {
            throw new CommonException("无效的业务类型");
        }
        List<Long> originFileIds = fileStrategy.getFileIdByBizId(bizId);
        //构建上传会话
        FileSessionEntity sessionEntity = new FileSessionEntity();
        sessionEntity.setBizId(bizId);
        sessionEntity.setBizType(bizType);
        sessionEntity.setSessionType(FileSessionType.EDIT.getType());
        sessionEntity.setMaxFiles(uploadBizType.getMaxFiles());
        sessionEntity.setUploadedCount(originFileIds.size());
        sessionEntity.setStatus(FileSessionStatus.UPLOADING.getStatus());
        this.save(sessionEntity);
        Long fileSessionId = sessionEntity.getId();
        //构建原有临时文件
        fileTempService.buildOriginFileRecords(fileSessionId, originFileIds);
        return fileSessionId;
    }

    /**
     * 取消文件上传会话
     * @param sessionId 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void cancelUploadSession(Long sessionId) {
        FileSessionEntity session = this.getById(sessionId);
        if (session == null) {
            return;
        }
        FileSessionEntity updateEntity = new FileSessionEntity();
        updateEntity.setId(sessionId);
        updateEntity.setVersion(session.getVersion());
        updateEntity.setStatus(FileSessionStatus.CANCELLED.getStatus());
        this.updateById(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void subFileCount(Long fileSessionId) {
        FileSessionEntity session = this.getById(fileSessionId);
        if (session == null) {
            return;
        }
        FileSessionEntity updateEntity = new FileSessionEntity();
        updateEntity.setId(fileSessionId);
        updateEntity.setVersion(session.getVersion());
        updateEntity.setUploadedCount(session.getUploadedCount() - 1);
        this.updateById(updateEntity);
    }

    /**
     * 完成文件上传会话
     * @param fileSessionId 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void finishFileSession(Long fileSessionId) {
        FileSessionEntity session = this.getById(fileSessionId);
        if (session == null) {
            return;
        }
        FileSessionEntity updateEntity = new FileSessionEntity();
        updateEntity.setId(fileSessionId);
        updateEntity.setVersion(session.getVersion());
        updateEntity.setStatus(FileSessionStatus.UPLOADED.getStatus());
        this.updateById(updateEntity);
    }
}
