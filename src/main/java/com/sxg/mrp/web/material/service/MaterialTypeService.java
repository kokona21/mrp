package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.MaterialTypeEntity;

/**
 * @author: jisai
 * @date: 2025/10/21 14:54
 */
public interface MaterialTypeService extends IService<MaterialTypeEntity> {

    /**
     * 从GS同步物料类别数据
     */
    void syncFromGS();
}
