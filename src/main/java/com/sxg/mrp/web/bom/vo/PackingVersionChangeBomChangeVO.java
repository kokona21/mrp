package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 包材版本变化引起BOM变更VO
 * @author: jisai
 * @date: 2025/11/10 10:33
 */
@Data
@Schema(name = "包材版本变更引起BOM变更VO", description = "包材版本变更引起BOM变更VO")
public class PackingVersionChangeBomChangeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -2707270780323897673L;

    /**
     * bom主键ID
     */
    @Schema(description = "bom主键ID")
    private Long id;

    /**
     * bom状态
     */
    @Schema(description = "bom状态")
    private Integer status;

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
     * 生效日期(当天的00:00:00生效)
     */
    @Schema(description = "生效日期")
    private LocalDate effectiveDate;

    /**
     * 新的主版本号
     */
    @Schema(description = "新的主版本号")
    private Integer newMainVersion;

    /**
     * 新的子版本号
     */
    @Schema(description = "新的子版本号")
    private Integer newSubVersion;

    /**
     * 新的生效日期(当天的00:00:00生效)
     */
    @Schema(description = "新的生效日期")
    private LocalDate newEffectiveDate;
}
