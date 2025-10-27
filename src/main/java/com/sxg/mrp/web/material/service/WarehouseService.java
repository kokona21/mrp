package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.WarehouseEntity;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/21 15:13
 */
public interface WarehouseService extends IService<WarehouseEntity> {

    /**
     * 从GS系统同步仓库数据
     */
    void syncFromGS();

    /**
     * 根据仓库编码列表获取仓库列表
     * @param warehouseCodes 仓库编码列表
     * @return 仓库列表
     */
    List<WarehouseEntity> listByWarehouseCodes(Collection<String> warehouseCodes);
}
