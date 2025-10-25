package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.StorageOrgEntity;

/**
 * @author: jisai
 * @date: 2025/10/25 16:25
 */
public interface StorageOrgService extends IService<StorageOrgEntity> {

    /**
     * 从GS同步库存组织数据
     */
    void syncFromGS();
}
