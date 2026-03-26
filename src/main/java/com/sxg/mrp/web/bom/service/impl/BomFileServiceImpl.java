package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.bom.entity.BomFileEntity;
import com.sxg.mrp.web.bom.mapper.BomFileMapper;
import com.sxg.mrp.web.bom.service.BomFileService;
import com.sxg.mrp.web.file.enums.FileOperateType;
import com.sxg.mrp.web.file.service.FileSessionService;
import com.sxg.mrp.web.file.service.FileTempService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/13 16:36
 */
@Slf4j
@Service
public class BomFileServiceImpl extends ServiceImpl<BomFileMapper, BomFileEntity> implements BomFileService {

    @Resource
    private FileTempService fileTempService;

    @Resource
    private FileSessionService fileSessionService;

    /**
     * 保存 Bom 文件
     * 将该文件会话id的所有文件统一保存到所有BomId集合中
     * @param bomIds Bom ID 列表
     * @param fileSessionId 文件会话 ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void saveBomFile(List<Long> bomIds, Long fileSessionId) {
        List<Long> fileIds = fileTempService.getFileIdBySessionIdAndOperateType(fileSessionId, FileOperateType.NEW);
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }
        List<BomFileEntity> bomFileEntityList = new ArrayList<>(fileIds.size() * bomIds.size());
        for (Long bomId : bomIds) {
            for (Long fileId : fileIds) {
                BomFileEntity bomFileEntity = new BomFileEntity();
                bomFileEntity.setBomId(bomId);
                bomFileEntity.setFileId(fileId);
                bomFileEntityList.add(bomFileEntity);
            }
        }
        this.saveBatch(bomFileEntityList);
        fileSessionService.completeFileSession(fileSessionId);
    }

    /**
     * 根据业务ID获取文件ID列表
     * @param bizId 业务ID
     * @return 文件ID列表
     */
    @Override
    public List<Long> getFileIdByBizId(Long bizId) {
        LambdaQueryWrapper<BomFileEntity> queryWrapper = Wrappers.lambdaQuery(BomFileEntity.class);
        queryWrapper.select(BomFileEntity::getFileId).eq(BomFileEntity::getBomId, bizId);
        queryWrapper.eq(BomFileEntity::getBomId, bizId);
        return this.list(queryWrapper).stream().map(BomFileEntity::getFileId).toList();
    }
}
