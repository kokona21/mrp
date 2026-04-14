package com.sxg.mrp.web.kit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.form.KitQueryForm;
import com.sxg.mrp.web.kit.vo.KitResultVO;
import com.sxg.mrp.web.kit.vo.KitSimpleVO;
import com.sxg.mrp.web.kit.vo.KitVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/3 13:43
 */
public interface KitMapper extends BaseMapper<KitEntity> {

    /**
     * 分页查询套装号
     * @param page 分页参数
     * @param queryForm 查询条件
     * @return 套装号列表
     */
    List<KitResultVO> selectKitByPage(Page<?> page, @Param("queryForm") KitQueryForm queryForm);

    /**
     * 查询未应用的套装号
     * @return 未应用的套装号列表
     */
    List<KitSimpleVO> selectUnApplyKitIdAndNumber();

    /**
     * 分页查询产成品物料
     * 被引用过的产成品
      * @param page 分页参数
     * @param queryForm 查询条件
     * @return 产成品物料列表
     */
    List<MaterialSimpleVO> selectMaterialForKitByQueryForm(Page<MaterialSimpleVO> page, @Param("queryForm") MaterialUnionQueryForm queryForm);

    /**
     * 根据套装号ID获取套装号VO
      * @param kitId 套装号ID
     * @return 套装号VO
     */
    KitVO selectKitVoByKitId(Long kitId);
}
