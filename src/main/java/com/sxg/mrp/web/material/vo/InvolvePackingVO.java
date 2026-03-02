package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 关联的包材版本信息
 * @author: jisai
 * @date: 2026/3/2 17:04
 */
@Data
public class InvolvePackingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 5365440068272895179L;

    /**
     * 包材版本id
     */
    @Schema(description = "包材版本id")
    private Long packingId;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer setNumber;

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
     * 单位
     */
    @Schema(description = "单位")
    private String unitName;

    /**
     * 新套装号
     */
    @Schema(description = "新套装号")
    private Integer newSetNumber;

    /**
     * 新包材主版本号
     */
    @Schema(description = "新包材主版本号")
    private Integer newMainVersion;

    /**
     * 新包材子版本号
     */
    @Schema(description = "新包材子版本号")
    private Integer newSubVersion;
}
