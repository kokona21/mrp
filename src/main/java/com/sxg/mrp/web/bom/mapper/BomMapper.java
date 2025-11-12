package com.sxg.mrp.web.bom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.BomQueryForm;
import com.sxg.mrp.web.bom.vo.BomVO;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewDetailVO;
import org.apache.ibatis.annotations.Param;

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
}
