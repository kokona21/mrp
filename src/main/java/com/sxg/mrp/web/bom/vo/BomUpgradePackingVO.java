package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * bom升级包材值对象
 * @author: jisai
 * @date: 2026/3/14 14:29
 */
@Data
@Schema(name = "bom升级包材值对象", description = "bom升级包材值对象")
public class BomUpgradePackingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1619102564688404483L;

    @Schema(description = "包材物料id")
    private Long materialId;

    @Schema(description = "版本id")
    private Long versionId;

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
}
