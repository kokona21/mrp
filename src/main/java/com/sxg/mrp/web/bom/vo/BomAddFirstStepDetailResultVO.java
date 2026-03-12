package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 新增bom第一步结果详情值对象
 * @author: jisai
 * @date: 2026/3/12 15:08
 */
@Data
@Schema(name = "新增bom第一步结果详情值对象", description = "新增bom第一步结果详情值对象")
public class BomAddFirstStepDetailResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 2166063218357696851L;

    @Schema(description = "包材物料id")
    private Long materialId;

    @Schema(description = "版本id")
    private Long versionId;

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
     * 启用时间
     */
    @Schema(description = "启用时间")
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    @Schema(description = "停用时间")
    private LocalDate disableDate;

    /**
     * 启用状态
     */
    private Integer enableStatus;
}
