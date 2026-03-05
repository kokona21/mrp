package com.sxg.mrp.web.material.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.vo.MaterialProductVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/9/19 16:26
 */
public interface MaterialMapper extends BaseMapper<MaterialEntity> {

    /**
     * 根据名称、编码、规格查询产成品信息
     * @param page 分页参数
     * @param name 名称
     * @param code 编码
     * @param spec 规格
     * @return 产成品信息列表
     */
    List<MaterialProductVO> selectMaterialProduct(Page<MaterialProductVO> page, @Param("name") String name, @Param("code") String code, @Param("spec") String spec, @Param("materialType") Long materialType);

    /**
     * 根据关键字查询产成品物料信息
     * @param page 分页参数
     * @param keyword 关键字
     * @return 产成品物料信息列表
     */
    List<MaterialSimpleVO> selectSimpleMaterialProduct(Page<MaterialSimpleVO> page, @Param("keyword") String keyword, @Param("baseTypeCode") String baseTypeCode);

    /**
     * 根据ID集合查询简单物料信息
      * @param materialIds 物料ID集合
     * @return 简单物料信息列表
     */
    List<MaterialSimpleVO> selectSimpleMaterialByIds(@Param("ids") Collection<Long> materialIds);
}
