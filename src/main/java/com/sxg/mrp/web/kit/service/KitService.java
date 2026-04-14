package com.sxg.mrp.web.kit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.strategy.approval.ApprovalStrategy;
import com.sxg.mrp.strategy.operate.OperateLockStrategy;
import com.sxg.mrp.strategy.source.SourceTypeStrategy;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.form.*;
import com.sxg.mrp.web.kit.vo.KitResultVO;
import com.sxg.mrp.web.kit.vo.KitUpgradePreviewVO;
import com.sxg.mrp.web.kit.vo.KitVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import jakarta.validation.Valid;

/**
 * @author: jisai
 * @date: 2026/2/3 13:46
 */
public interface KitService extends IService<KitEntity>, ApprovalStrategy, OperateLockStrategy, SourceTypeStrategy {

    /**
     * 添加套装号
     * @param kitAddForm 套装号信息
     */
    void addKit(@Valid KitAddForm kitAddForm);

    /**
     * 分页查询套装号
     * @param queryForm 查询条件
     * @return 套装号列表
     */
    PageResult<KitResultVO> getKitByPage(@Valid KitQueryForm queryForm);

    /**
     * 更新套装号日期
     * @param statusForm 套装号日期信息
     */
    void updateKitDate(@Valid KitStatusForm statusForm);

    /**
     * 套装号升级预览
     * @param kitId 套装号id
     * @return 套装号升级预览信息
     */
    KitUpgradePreviewVO previewKitUpgrade(Long kitId);

    /**
     * 升级套装号
     * @param upgradeForm 升级套装号信息
     */
    void upgradeKit(@Valid KitUpgradeForm upgradeForm);

    /**
     * 删除套装号
     * @param kitId 套装号id
     */
    void deleteKit(Long kitId);

    /**
     * 更新套装号
     * @param updateForm 套装号信息
     */
    void updateKit(@Valid KitUpdateForm updateForm);

    /**
     * 检查套装号是否存在
     * @param kitId 套装号id
     * @return 套装号id是否存在
     */
    boolean checkKitIdExists(Long kitId);

    /**
     * 分页查询套装号物料
     * @param queryForm 查询条件
     * @return 套装号物料列表
     */
    PageResult<MaterialSimpleVO> getKitMaterial(@Valid MaterialUnionQueryForm queryForm);

    /**
     * 根据套装号id获取套装号信息
     * @param kitId 套装号id
     * @return 套装号信息
     */
    KitVO getKitVoByKitId(Long kitId);
}
