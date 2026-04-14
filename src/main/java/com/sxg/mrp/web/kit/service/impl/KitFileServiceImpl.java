package com.sxg.mrp.web.kit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.FileVO;
import com.sxg.mrp.web.file.enums.FileOperateType;
import com.sxg.mrp.web.file.service.FileSessionService;
import com.sxg.mrp.web.file.service.FileTempService;
import com.sxg.mrp.web.kit.entity.KitFileEntity;
import com.sxg.mrp.web.kit.mapper.KitFileMapper;
import com.sxg.mrp.web.kit.service.KitFileService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author: jisai
 * @date: 2026/2/3 13:44
 */
@Slf4j
@Service
public class KitFileServiceImpl extends ServiceImpl<KitFileMapper, KitFileEntity> implements KitFileService {

    @Resource
    private FileTempService fileTempService;

    @Resource
    private FileSessionService fileSessionService;

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void saveKitFile(Long kitId, Long fileSessionId) {
        List<Long> fileIds = fileTempService.getFileIdBySessionIdAndOperateType(fileSessionId, FileOperateType.NEW);
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }
        List<KitFileEntity> kitFileEntityList = new ArrayList<>(fileIds.size());
        for (Long fileId : fileIds) {
            KitFileEntity kitFileEntity = new KitFileEntity();
            kitFileEntity.setKitId(kitId);
            kitFileEntity.setFileId(fileId);
            kitFileEntityList.add(kitFileEntity);
        }
        this.saveBatch(kitFileEntityList);
        fileSessionService.completeFileSession(fileSessionId);
    }

    @Override
    public List<Long> getFileIdByBizId(Long bizId) {
        LambdaQueryWrapper<KitFileEntity> queryWrapper = Wrappers.lambdaQuery(KitFileEntity.class);
        queryWrapper.select(KitFileEntity::getFileId);
        queryWrapper.eq(KitFileEntity::getKitId, bizId);
        return this.list(queryWrapper).stream().filter(Objects::nonNull).map(KitFileEntity::getFileId).filter(Objects::nonNull).toList();
    }

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void saveKitFileForUpdate(Long kitId, Long fileSessionId) {
        List<Long> addFilesIds = fileTempService.getFileIdBySessionIdAndOperateType(fileSessionId, FileOperateType.NEW);
        List<Long> deleteFilesIds = fileTempService.getFileIdBySessionIdAndOperateType(fileSessionId, FileOperateType.DELETE);
        if (deleteFilesIds != null && !deleteFilesIds.isEmpty()) {
            LambdaQueryWrapper<KitFileEntity> queryWrapper = Wrappers.lambdaQuery(KitFileEntity.class);
            queryWrapper.eq(KitFileEntity::getKitId, kitId);
            queryWrapper.in(KitFileEntity::getFileId, deleteFilesIds);
            this.remove(queryWrapper);
        }
        if (addFilesIds != null && !addFilesIds.isEmpty()) {
            List<KitFileEntity> kitFileEntityList = new ArrayList<>(addFilesIds.size());
            for (Long fileId : addFilesIds) {
                KitFileEntity kitFileEntity = new KitFileEntity();
                kitFileEntity.setKitId(kitId);
                kitFileEntity.setFileId(fileId);
                kitFileEntityList.add(kitFileEntity);
            }
            this.saveBatch(kitFileEntityList);
        }
        fileSessionService.completeFileSession(fileSessionId);
    }

    /**
     * 根据套装号ID获取文件列表
     * @param kitId 套装号ID
     * @return 文件列表
     */
    @Override
    public List<FileVO> getKitFileByKitId(Long kitId) {
        if (kitId == null) {
            return List.of();
        }
        return this.baseMapper.selectKitFileByKitId(kitId);
    }
}
