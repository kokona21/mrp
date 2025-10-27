package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.MaterialStorageEntity;

/**
 * @author: jisai
 * @date: 2025/10/25 15:48
 */
public interface MaterialStorageService extends IService<MaterialStorageEntity> {

    /**
     * 从WMS同步物料库存数据
     */
    void syncFromWms();
}
