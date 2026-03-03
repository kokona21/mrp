package com.sxg.mrp.web.material.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 物料 BOM Id 值对象
 * @author: jisai
 * @date: 2026/3/3 10:07
 */
@Data
public class MaterialBomIdVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 5826035373589428702L;

    /**
     * 物料Id
     */
    private Long materialId;

    /**
     * BOM Id
     */
    private Long bomId;
}
