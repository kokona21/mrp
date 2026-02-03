package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.MaterialTypeEntity;
import com.sxg.mrp.web.material.form.MaterialTypeQueryForm;
import com.sxg.mrp.web.material.vo.MaterialTypeVO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/10/21 14:54
 */
public interface MaterialTypeService extends IService<MaterialTypeEntity> {

    /**
     * 从GS同步物料类别数据
     */
    void syncFromGS();

    /**
     * 根据ids获取物料id - 物料类别名称Map
     * @param ids 物料类别ids
     * @return 物料id-物料类别名称Map
     */
    Map<Long, String> getMaterialTypeNameMapByIds(Collection<Long> ids);

    /**
     * 获取物料类别
     * @param materialTypeQueryForm 物料类别查询表单
     * @param basicTypeCode 基础类别编码，查询以此编码开头的物料类别
     * @return 物料类别视图对象列表
     */
    List<MaterialTypeVO> getMaterialType(@Valid MaterialTypeQueryForm materialTypeQueryForm, String basicTypeCode);

    /**
     * 根据id获取物料类别编码
     * @param id 物料类别id
     * @return 物料类别编码
     */
    String getMaterialTypeCodeById(Long id);

    /**
     * 根据ids获取物料类别编码
     * @param ids 物料类别ids
     * @return 物料类别编码
     */
    List<String> getMaterialTypeCodeByIds(List<Long> ids);
}
