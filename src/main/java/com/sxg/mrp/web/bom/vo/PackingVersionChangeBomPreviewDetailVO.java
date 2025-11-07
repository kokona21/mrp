package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 包材版本变更引起BOM更新预览详情VO
 * @author: jisai
 * @date: 2025/11/7 17:06
 */
@Data
@Schema(name = "包材版本变更引起BOM更新预览详情VO", description = "包材版本变更引起BOM更新预览详情VO")
public class PackingVersionChangeBomPreviewDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -4604256370811038982L;

    /**
     * bom主版本号（旧）
     */
    @Schema(description = "bom主版本号（旧）")
    private Integer oldMainVersion;

    /**
     * bom子版本号（旧）
     */
    @Schema(description = "bom子版本号（旧）")
    private Integer oldSubVersion;

    /**
     * bom主版本号（新）
     */
    @Schema(description = "bom主版本号（新）")
    private Integer newMainVersion;

    /**
     * bom子版本号（新）
     */
    @Schema(description = "bom子版本号（新）")
    private Integer newSubVersion;
}
