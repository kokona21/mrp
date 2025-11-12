package com.sxg.mrp.web.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.entity.FileTempEntity;
import com.sxg.mrp.web.file.mapper.FileTempMapper;
import com.sxg.mrp.web.file.service.FileTempService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/11 17:22
 */
@Slf4j
@Service
public class FileTempServiceImpl extends ServiceImpl<FileTempMapper, FileTempEntity> implements FileTempService {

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
        this.save(tempEntity);
    }

    /**
     * 根据会话ID获取文件ID列表
     * @param fileSessionId 会话ID
     * @return 文件ID列表
     */
    @Override
    public List<Long> listFileIdsBySessionId(Long fileSessionId) {
        LambdaQueryWrapper<FileTempEntity> queryWrapper = Wrappers.lambdaQuery(FileTempEntity.class);
        queryWrapper.select(FileTempEntity::getFileId);
        queryWrapper.eq(FileTempEntity::getSessionId, fileSessionId);
        List<FileTempEntity> tempEntities = this.list(queryWrapper);
        if (tempEntities != null && !tempEntities.isEmpty()) {
            return tempEntities.stream().map(FileTempEntity::getFileId).toList();
        }
        return List.of();
    }
}
