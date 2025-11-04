package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.form.MaterialPageForm;
import com.sxg.mrp.web.material.vo.MaterialVO;
import jakarta.validation.Valid;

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

    /**
     * 分页获取物料基础信息
     * @param materialPageForm 物料分页查询表单
     * @return 物料基础信息分页结果
     */
    PageResult<MaterialVO> getMaterialBasicInfoPage(@Valid MaterialPageForm materialPageForm);
}
