package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Bom 子物料表单
 * @author: jisai
 * @date: 2026/3/12 14:38
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Bom 子物料表单", description = "Bom 子物料表单")
public class BomSubMaterialForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1728786402315191302L;

    @Schema(description = "物料id")
    private Long materialId;

    /**
     * 父件数量
     */
    @Schema(description = "父件数量")
    private BigDecimal parentQuantity;

    /**
     * 子件数量
     */
    @Schema(description = "子件数量")
    private BigDecimal childQuantity;
}
