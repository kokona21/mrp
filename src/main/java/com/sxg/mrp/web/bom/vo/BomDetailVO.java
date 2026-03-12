package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2025/11/11 11:07
 */
@Data
@Schema(name = "包材变更BOM详情预览VO", description = "包材变更BOM详情预览VO")
public class BomDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 8143447734891264980L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料规格")
    private String materialSpec;

    @Schema(description = "父件数量")
    private BigDecimal parentQuantity;

    @Schema(description = "子件数量")
    private BigDecimal childQuantity;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;

    /**
     * 包材主版本号
     */
    @Schema(description = "包材主版本号")
    private Integer mainVersion;

    /**
     * 包材子版本号
     */
    @Schema(description = "包材子版本号")
    private Integer subVersion;

    /**
     * 生效日期(当天的00:00:00生效)
     */
    @Schema(description = "生效日期")
    private LocalDate effectiveDate;
}
