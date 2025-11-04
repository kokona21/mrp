package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.MaterialTypeEntity;

import java.util.Collection;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/10/21 14:54
 */
public interface MaterialTypeService extends IService<MaterialTypeEntity> {

    /**
     * 从GS同步物料类别数据
     */
    void syncFromGS();

    /**
     * 根据ids获取物料id - 物料类别名称Map
     * @param ids 物料类别ids
     * @return 物料id-物料类别名称Map
     */
    Map<Long, String> getMaterialTypeNameMapByIds(Collection<Long> ids);
}
