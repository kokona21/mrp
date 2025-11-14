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
     * @param fileSessionId 文件上传会话id
     */
    void savePackingVersionFile(Long packingVersionId, Long fileSessionId);

    /**
     * 根据包材版本ID获取文件ID列表
     * @param packingVersionId 包材版本ID
     * @return 文件ID列表
     */
    List<Long> getFileIdsByPackingVersionId(Long packingVersionId);

    /**
     * 删除包材版本文件关联关系
     * @param packingVersionId 包材版本id
     * @param fileId 文件id
     */
    void deletePackingVersionFile(Long packingVersionId, Long fileId);
}
