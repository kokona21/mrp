package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.material.entity.PackingVersionFileEntity;
import com.sxg.mrp.web.material.mapper.PackingVersionFileMapper;
import com.sxg.mrp.web.material.service.PackingVersionFileService;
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

    /**
     * 保存包材版本文件关联关系
     * @param packingVersionId 包材版本id
     * @param fileIds 文件id列表
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void savePackingVersionFiles(Long packingVersionId, List<Long> fileIds) {
        List<PackingVersionFileEntity> packingVersionFileEntityList = new ArrayList<>(fileIds.size());
        for (Long fileId : fileIds) {
            PackingVersionFileEntity packingVersionFileEntity = new PackingVersionFileEntity();
            packingVersionFileEntity.setPackingVersionId(packingVersionId);
            packingVersionFileEntity.setFileId(fileId);
            packingVersionFileEntityList.add(packingVersionFileEntity);
        }
        this.saveBatch(packingVersionFileEntityList);
    }
}
