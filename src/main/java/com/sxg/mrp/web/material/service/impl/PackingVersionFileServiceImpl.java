package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.enums.FileOperateType;
import com.sxg.mrp.web.file.service.FileSessionService;
import com.sxg.mrp.web.file.service.FileTempService;
import com.sxg.mrp.web.material.entity.PackingVersionFileEntity;
import com.sxg.mrp.web.material.mapper.PackingVersionFileMapper;
import com.sxg.mrp.web.material.service.PackingVersionFileService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/7 14:12
 */
@Slf4j
@Service
public class PackingVersionFileServiceImpl extends ServiceImpl<PackingVersionFileMapper, PackingVersionFileEntity> implements PackingVersionFileService {

    @Resource
    private FileTempService fileTempService;

    @Resource
    private FileSessionService fileSessionService;

    /**
     * 保存包材版本文件关联信息
     * @param packingVersionId 包材版本id
     * @param fileSessionId 文件上传会话id
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void savePackingVersionFile(Long packingVersionId, Long fileSessionId) {
        List<Long> fileIds = fileTempService.getFileIdBySessionIdAndOperateType(fileSessionId, FileOperateType.NEW);
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }
        List<PackingVersionFileEntity> packingVersionFileEntityList = new ArrayList<>(fileIds.size());
        for (Long fileId : fileIds) {
            PackingVersionFileEntity packingVersionFileEntity = new PackingVersionFileEntity();
            packingVersionFileEntity.setPackingVersionId(packingVersionId);
            packingVersionFileEntity.setFileId(fileId);
            packingVersionFileEntityList.add(packingVersionFileEntity);
        }
        this.saveBatch(packingVersionFileEntityList);
        fileSessionService.completeFileSession(fileSessionId);
    }

    @Override
    public List<Long> getFileIdsByPackingVersionId(Long packingVersionId) {
        LambdaQueryWrapper<PackingVersionFileEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionFileEntity.class);
        queryWrapper.select(PackingVersionFileEntity::getFileId);
        queryWrapper.eq(PackingVersionFileEntity::getPackingVersionId, packingVersionId);
        List<PackingVersionFileEntity> packingVersionFileEntities = this.list(queryWrapper);
        return packingVersionFileEntities.stream().map(PackingVersionFileEntity::getFileId).toList();
    }

    /**
     * 删除包材版本文件关联关系
     * @param packingVersionId 包材版本id
     * @param fileId 文件id
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void deletePackingVersionFile(Long packingVersionId, Long fileId) {
        LambdaQueryWrapper<PackingVersionFileEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionFileEntity.class);
        queryWrapper.eq(PackingVersionFileEntity::getPackingVersionId, packingVersionId);
        queryWrapper.eq(PackingVersionFileEntity::getFileId, fileId);
        this.remove(queryWrapper);
    }
}
