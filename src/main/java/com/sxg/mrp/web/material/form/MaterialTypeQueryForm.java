package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/5 10:13
 */
@Data
@Schema(description = "物料类别查询表单")
public class MaterialTypeQueryForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -6326994585142159344L;

    /**
     * 物料类别ID
     */
    @Schema(description = "物料类别ID(查询当前类别下的子类别)")
    private Long id;

    /**
     * 物料类别名称
     */
    @Schema(description = "物料类别名称(模糊查询)")
    private String name;
}
