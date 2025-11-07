package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.PackingVersionFileEntity;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/7 14:12
 */
public interface PackingVersionFileService extends IService<PackingVersionFileEntity> {

    /**
     * 保存包材版本文件关联关系
     * @param packingVersionId 包材版本id
     * @param fileIds 文件id列表
     */
    void savePackingVersionFiles(Long packingVersionId, List<Long> fileIds);
}
