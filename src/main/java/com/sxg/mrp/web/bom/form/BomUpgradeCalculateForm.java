package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/14 16:47
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "bom升级计算表单", description = "bom升级计算表单")
public class BomUpgradeCalculateForm extends BomUpgradeForm {

    @Serial
    private static final long serialVersionUID = -1382248494064296972L;

    @Schema(description = "包材物料主键id")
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

    @Schema(description = "包材版本主键id列表")
    private List<Long> versionIds;

}
