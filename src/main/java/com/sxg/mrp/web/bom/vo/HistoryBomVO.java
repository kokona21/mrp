package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2025/11/14 9:18
 */
@Data
@Schema(name = "历史BOM视图对象", description = "历史BOM视图对象")
public class HistoryBomVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 7609308154773285276L;

    @Schema(description = "BOM主键id")
    private Long id;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 规格型号
     */
    @Schema(description = "规格型号")
    private String materialSpec;

    /**
     * 主版本号
     */
    @Schema(description = "主版本号")
    private Integer mainVersion;

    /**
     * 子版本号
     */
    @Schema(description = "子版本号")
    private Integer subVersion;

    /**
     * 启用日期
     */
    @Schema(description = "启用日期")
    private LocalDate effectiveDate;
}
