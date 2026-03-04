package com.sxg.mrp.web.bom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.BomQueryForm;
import com.sxg.mrp.web.bom.vo.BomVO;
import com.sxg.mrp.web.bom.vo.HistoryBomVO;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewVO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/9/19 15:33
 */
public interface BomService extends IService<BomEntity> {

    /**
     * 预览包材版本变更引起BOM更新
     * @param packingVersionId 包材版本id
     * @param changeType 变更类型
     * @return 包材版本变更引起BOM更新预览VO
     */
    PackingVersionChangeBomPreviewVO previewChange(Long packingVersionId, Integer changeType);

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
    List<BomEntity> getAvailBomByProductIds(Collection<Long> productIds);
}
