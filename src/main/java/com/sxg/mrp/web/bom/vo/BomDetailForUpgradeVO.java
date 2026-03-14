package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * bom详情升级值对象
 * @author: jisai
 * @date: 2026/3/14 14:02
 */
@Data
@Schema(name = "bom详情升级值对象", description = "bom详情升级值对象")
public class BomDetailForUpgradeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 8677437753213075802L;

    @Schema(description = "包材物料id")
    private Long materialId;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料规格")
    private String materialSpec;

    @Schema(description = "单位名称")
    private String unitName;

    @Schema(description = "父件数量")
    private BigDecimal parentQuantity;

    @Schema(description = "子件数量")
    private BigDecimal childQuantity;

    @Schema(description = "相关未被Bom引用包材")
    private List<BomUpgradePackingVO> unRelatedBomPackings;

}
