package com.sxg.mrp.web.bom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.BomQueryForm;
import com.sxg.mrp.web.bom.vo.BomVO;
import com.sxg.mrp.web.bom.vo.HistoryBomVO;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewDetailVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/9/19 15:31
 */
public interface BomMapper extends BaseMapper<BomEntity> {

    /**
     * 查询包材版本变更引起BOM更新预览详情列表
     * @param packingVersionId 包材版本id
     * @return 包材版本变更引起BOM更新预览详情列表
     */
    List<PackingVersionChangeBomPreviewDetailVO> selectPackingVersionChangeBomPreviewDetails(@Param("packingVersionId") Long packingVersionId);

    List<BomVO> selectBomByPage(Page<BomVO> page, @Param("queryForm") BomQueryForm queryForm);

    /**
     * 根据物料id和创建时间查询历史BOM
     * @param materialId 物料id（产成品）
     * @param created 创建时间
     * @return 历史BOM列表
     */
    List<HistoryBomVO> selectHistoryBomByMaterialAndCreated(@Param("materialId") Long materialId, @Param("created") LocalDateTime created);
}
