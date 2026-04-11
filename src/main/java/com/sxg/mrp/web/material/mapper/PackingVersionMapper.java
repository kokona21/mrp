package com.sxg.mrp.web.material.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.form.PackingVersionKitForm;
import com.sxg.mrp.web.material.vo.IdCountVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import com.sxg.mrp.web.material.vo.PackingVersionResultVO;
import com.sxg.mrp.web.material.vo.PackingVersionSimpleVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/28 14:38
 */
public interface PackingVersionMapper extends BaseMapper<PackingVersionEntity> {

    /**
     * 根据物料编码、物料名称、产成品id分页查询包材列表
     * @param page 分页参数
     * @param materialCode 物料编码
     * @param materialName 物料名称
     * @param productId 产成品id
     * @return 包材结果列表
     */
    List<PackingVersionResultVO> selectPackingVersionByPage(Page<PackingVersionResultVO> page, @Param("materialCode") String materialCode, @Param("materialName") String materialName, @Param("productId") Long productId);

    /**
     * 统计包材版本被产成品引用的次数
     * @param packingVersionIds 包材版本id列表
     * @return 包材版本id与引用次数列表
     */
    List<IdCountVO> countProductReferenceTimes(@Param("packingVersionIds") List<Long> packingVersionIds);

    /**
     * 根据查询表单分页查询包材列表
     * @param page 分页参数
     * @param queryForm 查询表单
     * @return 包材列表
     */
    List<MaterialSimpleVO> selectMaterialForPackingByQueryForm(Page<MaterialSimpleVO> page, @Param("queryForm") MaterialUnionQueryForm queryForm);

    /**
     * 根据查询表单分页查询包材简单列表
     * @param page 分页参数
     * @param kitForm 查询表单
     * @return 包材列表
     */
    List<PackingVersionSimpleVO> selectPackingVersionSimpleForKit(Page<PackingVersionSimpleVO> page, @Param("form") PackingVersionKitForm kitForm);
}
