package com.sxg.mrp.web.bom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.strategy.approval.ApprovalStrategy;
import com.sxg.mrp.strategy.operate.OperateLockStrategy;
import com.sxg.mrp.strategy.source.SourceTypeStrategy;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.*;
import com.sxg.mrp.web.bom.vo.*;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/9/19 15:33
 */
public interface BomService extends IService<BomEntity>, OperateLockStrategy, ApprovalStrategy, SourceTypeStrategy {

    /**
     * 分页查询BOM列表
     * @param queryForm 查询表单
     * @return BOM列表分页结果
     */
    PageResult<BomVO> queryBomByPage(@Valid BomQueryForm queryForm);

    /**
     * 获取历史BOM列表
     * @param bomId BOM主键id
     * @return 历史BOM列表
     */
    List<HistoryBomVO> getHistoryBom(Long bomId);

    /**
     * 根据产品id集合获取可用BOM列表
     * @param productIds 产品id集合
     * @return 可用BOM列表
     */
    List<BomEntity> getAllBomByProductIds(Collection<Long> productIds);

    /**
     * 添加BOM
     * @param stepForm 添加BOM表单
     * @return 添加BOM结果
     */
    List<BomCalculateResultVO> addBomFirstStep(BomAddFirstStepForm stepForm);

    /**
     * 添加BOM预检查
     * @param previewForm 添加BOM预检查表单
     */
    void addBomPreviewCheck(@Valid BomAddBomPreviewForm previewForm);

    /**
     * 添加BOM
     * @param addForm 添加BOM表单
     */
    void addBom(@Valid BomAddForm addForm);

    /**
     * 检查BOM升级
     * @param upgradeForm 检查BOM升级表单
     * @return 检查BOM升级结果
     */
    BomForUpgradeVO checkBomUpgrade(@Valid BomUpgradeForm upgradeForm);

    /**
     * 计算BOM升级
     * @param calculateForm 计算BOM升级表单
     * @return 计算BOM升级结果
     */
    List<BomCalculateResultVO> calculateBomForUpgrade(@Valid BomUpgradeCalculateForm calculateForm);

    /**
     * 保存BOM升级
     * @param saveForm 保存BOM升级表单
     */
    void saveBomUpgrade(@Valid BomSaveForm saveForm);

    /**
     * 获取BOM物料
     * @param queryForm 查询表单
     * @return BOM物料列表
     */
    PageResult<MaterialSimpleVO> getBomMaterial(@Valid MaterialUnionQueryForm queryForm);
}
