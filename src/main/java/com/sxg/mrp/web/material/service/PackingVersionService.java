package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.strategy.approval.ApprovalStrategy;
import com.sxg.mrp.strategy.operate.OperateLockStrategy;
import com.sxg.mrp.strategy.source.SourceTypeStrategy;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.vo.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Set;

/**
 * @author: jisai
 * @date: 2025/10/28 14:38
 */
public interface PackingVersionService extends IService<PackingVersionEntity>, OperateLockStrategy, ApprovalStrategy, SourceTypeStrategy {

    /**
     * 包材版本变更预览
     * @param packingVersionChangePreviewForm 包材变更表单
     * @return 包材版本预览变更VO
     */
    PackingVersionPreviewChangeVO previewPackingVersionChange(@Valid PackingVersionChangePreviewForm packingVersionChangePreviewForm);

    /**
     * 分页获取包材列表
     * @param queryForm 包材查询表单
     * @return 包材列表
     */
    PageResult<PackingVersionResultVO> getPackingVersionByPage(@Valid PackingVersionQueryForm queryForm);

    /**
     * 新增包材版本
     * @param addForm 包材版本新增表单
     */
    void addPackingVersion(@Valid PackingVersionAddForm addForm);

    /**
     * 更新包材版本
     * @param updateForm 包材版本更新表单
     */
    void updatePackingVersion(@Valid PackingVersionUpdateForm updateForm);

    /**
     * 验证包材版本是否可用
     * @param packingMaterialId 包材物料id
     * @param kitNumber 套装号
     * @param mainVersion 主版本号
     * @param subVersion 子版本号
     */
    void validatePackingVersionAvailable(Long packingMaterialId, Integer kitNumber, Integer mainVersion, Integer subVersion);

    /**
     * 保存包材版本变更
     * @param changeForm 包材版本变更表单
     */
    void savePackingVersionChange(@Valid PackingVersionChangeForm changeForm);

    /**
     * 获取包材版本详情
     * @param packingVersionId 包材版本ID
     * @return 包材版本详情VO
     */
    PackingVersionDetailVO getPackingVersionDetail(Long packingVersionId);

    /**
     * 预览包材版本变更涉及的BOM和产品
     * @param packingVersionChangePreviewForm 包材变更表单
     * @return 涉及的BOM和产品VO
     */
    InvolveVO previewPackingVersionChangeInvolveBomAndProduct(@Valid PackingVersionChangePreviewForm packingVersionChangePreviewForm);

    /**
     * 根据套装id和物料id集合查询可用的包材版本
     * @param kitId 套装id
     * @param materialIdSet 物料id集合
     * @return 可用的包材版本列表
     */
    List<PackingVersionEntity> getAllAvailablePackingVersionByKitAndMaterialIds(Long kitId, Set<Long> materialIdSet);

    /**
     * 分页获取包材物料列表
     * @param queryForm 查询表单
     * @return 包材物料列表
     */
    PageResult<MaterialSimpleVO> getPackingMaterial(@Valid MaterialUnionQueryForm queryForm);

    /**
     * 选择可混用的包材版本号
     * @param kitForm 查询表单
     * @return 包材版本简单对象
     */
    PageResult<PackingVersionSimpleVO> getPackingVersionForKit(@Valid PackingVersionKitForm kitForm);
}
