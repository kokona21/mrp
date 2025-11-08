package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.MaterialStorageEntity;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/25 15:48
 */
public interface MaterialStorageService extends IService<MaterialStorageEntity> {

    /**
     * 从WMS同步物料库存数据
     */
    void syncFromWms();

    /**
     * 根据物质id和组织id 批量获取物料库存信息
     * @param orgIds 组织id集合
     * @param materialIds 物料id集合
     * @return 物料库存信息列表
     */
    List<MaterialStorageEntity> getBatchStorageByOrgAndMaterialId(Collection<Long> orgIds, Collection<Long> materialIds);
}
