package com.sxg.mrp.web.material.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 物料分类树形结构 VO
 * @author: jisai
 * @date: 2025/10/22 15:26
 */
@Data
public class MaterialTypeTreeVO<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 7112681518809974953L;

    /**
     * 物料类别编码
     */
    private String code;

    /**
     * 物料类别名称
     */
    private String name;

    /**
     * 物料类别信息
     */
    private T materialType;

    /**
     * 子节点
     */
    private List<MaterialTypeTreeVO<T>> children;
}
