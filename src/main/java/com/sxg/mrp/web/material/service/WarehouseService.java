package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.WarehouseEntity;

/**
 * @author: jisai
 * @date: 2025/10/21 15:13
 */
public interface WarehouseService extends IService<WarehouseEntity> {

    /**
     * 从GS系统同步仓库数据
     */
    void syncFromGS();
}
