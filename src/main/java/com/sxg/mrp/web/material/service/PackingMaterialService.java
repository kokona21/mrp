package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.entity.PackingMaterialEntity;
import com.sxg.mrp.web.material.form.PackingMaterialForm;
import com.sxg.mrp.web.material.form.PackingMaterialQueryForm;
import com.sxg.mrp.web.material.vo.PackingMaterialResultVO;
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

    /**
     * 分页获取包材列表
     * @param queryForm 包材查询表单
     * @return 包材列表
     */
    PageResult<PackingMaterialResultVO> getPackingMaterialByPage(@Valid PackingMaterialQueryForm queryForm);
}
