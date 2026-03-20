package com.sxg.mrp.web.bom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.BomQueryForm;
import com.sxg.mrp.web.bom.vo.BomSimpleVO;
import com.sxg.mrp.web.bom.vo.BomVO;
import com.sxg.mrp.web.bom.vo.HistoryBomVO;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewDetailVO;
import com.sxg.mrp.web.material.vo.InvolveBomVO;
import com.sxg.mrp.web.material.vo.MaterialBomIdVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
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

    /**
     * 根据包材版本id查询产成品id和bomid
     * @param packingVersionId 包材版本id
     * @return 物料 bom Id 值对象集合
     */
    List<MaterialBomIdVO> selectMaterialBomByPackingVersionId(@Param("packingVersionId") Long packingVersionId);

    /**
     * 根据产成品id集合查询BOM信息
      * @param materialIds 产成品id集合
     * @return BOM信息列表
     */
    List<InvolveBomVO> selectBomByMaterialIds(@Param("materialIds") Collection<Long> materialIds);

    /**
     * 根据包材版本id查询产成品id集合
     * @param packingVersionId 包材版本id
     * @return 产成品id集合
     */
    List<Long> selectMaterialByPackingVersionId(@Param("packingVersionId") Long packingVersionId);

    /**
     * 根据包材版本id查询BOM简单信息
     * @param packingVersionId 包材版本id
     * @return BOM简单信息列表
     */
    List<BomSimpleVO> selectBomSimpleByPackingVersionId(@Param("packingVersionId") Long packingVersionId);

    /**
     * 根据关键字查询物料列表
     * @param page 分页参数
     * @param queryForm 查询表单
     * @return 物料列表
     */
    List<MaterialSimpleVO> selectMaterialForBom(Page<MaterialSimpleVO> page, @Param("queryForm") MaterialUnionQueryForm queryForm);
}
