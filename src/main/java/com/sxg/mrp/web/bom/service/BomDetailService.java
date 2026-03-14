package com.sxg.mrp.web.bom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.bom.entity.BomDetailEntity;
import com.sxg.mrp.web.bom.form.BomUpgradeForm;
import com.sxg.mrp.web.bom.vo.BomDetailForUpgradeVO;
import com.sxg.mrp.web.bom.vo.BomDetailVO;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import jakarta.validation.Valid;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/30 17:08
 */
public interface BomDetailService extends IService<BomDetailEntity> {

    /**
     * 获取BOM明细
     * @param bomId BOM id
     * @return BOM明细列表
     */
    List<BomDetailVO> getBomDetail(Long bomId);

    /**
     * 检查BOM明细升级
     * @param upgradeForm 升级表单
     * @return BOM明细升级列表
     */
    List<BomDetailForUpgradeVO> checkBomDetailForUpgrade(@Valid BomUpgradeForm upgradeForm);

    /**
     * 检查所有不相关的包材版本
     * @param packingVersionEntityList 包材版本列表
     * @return 不相关的包材版本列表
     */
    List<PackingVersionEntity> checkAllUnRelatedPackingVersion(List<PackingVersionEntity> packingVersionEntityList);
}
