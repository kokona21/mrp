package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.MaterialEntity;

/**
 * @author: jisai
 * @date: 2025/9/19 16:26
 */
public interface MaterialService extends IService<MaterialEntity> {

    /**
     * 从GS同步物料数据
     */
    void syncFromGS();
}
