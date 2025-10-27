package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.MaterialEntity;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/9/19 16:26
 */
public interface MaterialService extends IService<MaterialEntity> {

    /**
     * 从GS同步物料数据
     */
    void syncFromGS();

    /**
     * 根据物料编码列表获取物料列表
     * @param materialCodes 物料编码列表
     * @return 物料列表
     */
    List<MaterialEntity> listByMaterialCodes(Collection<String> materialCodes);
}
