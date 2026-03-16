package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/16 11:27
 */
@Data
@Schema(name = "bom升级详情值对象", description = "bom升级详情值对象")
public class BomUpgradeDetailForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 3663897107684495769L;

    @Schema(description = "包材物料主键id")
    private Long materialId;

    /**
     * 父件数量
     */
    @Schema(description = "父件数量 仅大升级使用")
    private BigDecimal parentQuantity;

    /**
     * 子件数量
     */
    @Schema(description = "子件数量 仅大升级使用")
    private BigDecimal childQuantity;

    /**
     * 包材主键id集合（仅供小升级使用）
     */
    @Schema(description = "包材主键id集合（仅供小升级使用）")
    private List<Long> versionIds;
}
