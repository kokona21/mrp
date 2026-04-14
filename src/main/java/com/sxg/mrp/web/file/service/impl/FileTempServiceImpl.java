package com.sxg.mrp.web.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.entity.FileTempEntity;
import com.sxg.mrp.web.file.enums.FileOperateType;
import com.sxg.mrp.web.file.enums.FileSessionStatus;
import com.sxg.mrp.web.file.mapper.FileSessionMapper;
import com.sxg.mrp.web.file.mapper.FileTempMapper;
import com.sxg.mrp.web.file.service.FileTempService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author: jisai
 * @date: 2025/11/11 17:22
 */
@Slf4j
@Service
public class FileTempServiceImpl extends ServiceImpl<FileTempMapper, FileTempEntity> implements FileTempService {

    @Resource
    private FileSessionMapper fileSessionMapper;

    /**
     * 保存临时文件记录
     * @param fileId 文件ID
     * @param sessionId 会话ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void saveTempFileRecord(Long fileId, Long sessionId) {
        FileTempEntity tempEntity = new FileTempEntity();
        tempEntity.setFileId(fileId);
        tempEntity.setSessionId(sessionId);
        tempEntity.setOperateType(FileOperateType.NEW.getType());
        this.save(tempEntity);
    }

    /**
     * 根据会话ID和原始文件ID列表构建原始文件记录
     * @param fileSessionId 会话ID
     * @param originFileIds 原始文件ID列表
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void buildOriginFileRecords(Long fileSessionId, List<Long> originFileIds) {
        List<FileTempEntity> tempEntities = new ArrayList<>(originFileIds.size());
        for (Long originFileId : originFileIds) {
            FileTempEntity tempEntity = new FileTempEntity();
            tempEntity.setFileId(originFileId);
            tempEntity.setSessionId(fileSessionId);
            tempEntity.setOperateType(FileOperateType.ORIGIN.getType());
            tempEntities.add(tempEntity);
        }
        if (!tempEntities.isEmpty()) {
            this.saveBatch(tempEntities);
        }
    }

    /**
     * 删除上传文件
     * @param sessionId 会话ID
     * @param fileId 文件ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void deletedUploadFile(Long sessionId, Long fileId) {
        LambdaQueryWrapper<FileTempEntity> queryWrapper = Wrappers.lambdaQuery(FileTempEntity.class);
        queryWrapper.eq(FileTempEntity::getFileId, fileId);
        queryWrapper.eq(FileTempEntity::getSessionId, sessionId);
        FileTempEntity fileTempEntity = this.getOne(queryWrapper, false);
        if (fileTempEntity == null) {
            return;
        }
        FileTempEntity updateEntity = new FileTempEntity();
        updateEntity.setId(fileTempEntity.getId());
        updateEntity.setVersion(fileTempEntity.getVersion());
        updateEntity.setOperateType(FileOperateType.DELETE.getType());
        this.updateById(updateEntity);
    }

    /**
     * 根据会话ID和操作类型获取文件ID列表
     * @param sessionId 会话ID
     * @param operateType 操作类型
     * @return 文件ID列表
     */
    @Override
    public List<Long> getFileIdBySessionIdAndOperateType(Long sessionId, FileOperateType operateType) {
        int status = this.fileSessionMapper.selectStatusById(sessionId);
        if (!FileSessionStatus.UPLOADING.getStatus().equals(status)) {
            throw new CommonException("文件会话状态异常，请重新上传");
        }
        LambdaQueryWrapper<FileTempEntity> queryWrapper = Wrappers.lambdaQuery(FileTempEntity.class);
        queryWrapper.eq(FileTempEntity::getSessionId, sessionId);
        queryWrapper.eq(FileTempEntity::getOperateType, operateType.getType());
        return this.list(queryWrapper).stream().filter(Objects::nonNull).map(FileTempEntity::getFileId).filter(Objects::nonNull).toList();
    }
}
