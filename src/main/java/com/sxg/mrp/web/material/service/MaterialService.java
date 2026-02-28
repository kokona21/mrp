package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.form.MaterialPageForm;
import com.sxg.mrp.web.material.form.ProductKeywordQueryForm;
import com.sxg.mrp.web.material.form.ProductQueryForm;
import com.sxg.mrp.web.material.vo.MaterialProductVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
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

    /**
     * 分页获取产成品信息
     * @param queryForm 产成品查询表单
     * @return 产成品信息分页结果
     */
    PageResult<MaterialProductVO> getMaterialProductPage(@Valid ProductQueryForm queryForm);

    /**
     * 分页获取产成品物料信息
     * @param queryForm 产成品物料查询表单
     * @param baseTypeCode 物料分类编码例如：04的是包材，06的是成品
     * @return 产成品物料信息分页结果
     */
    PageResult<MaterialSimpleVO> getBasicTypeMaterialPage(@Valid ProductKeywordQueryForm queryForm, String baseTypeCode);

    /**
     * 判断物料是否是产成品
     * @param materialId 物料ID
     * @return 是否是产成品
     */
    boolean isProduction(Long materialId);

    /**
     * 判断物料是否全是包材
     * @param materialIds 物料ID列表
     * @return 是否全是包材
     */
    boolean isAllPacking(List<Long> materialIds);

    /**
     * 判断物料是否是包材
     */
    boolean isPacking(Long materialId);
}
