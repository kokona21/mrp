package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.PackingMaterialEntity;
import com.sxg.mrp.web.material.form.PackingMaterialForm;
import jakarta.validation.Valid;

/**
 * @author: jisai
 * @date: 2025/10/28 14:38
 */
public interface PackingMaterialService extends IService<PackingMaterialEntity> {

    /**
     * 包材版本变更
     * @param packingMaterialForm 包材变更表单
     */
    void changePackingMaterialVersion(@Valid PackingMaterialForm packingMaterialForm);
}
