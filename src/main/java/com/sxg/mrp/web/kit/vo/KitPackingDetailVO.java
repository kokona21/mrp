package com.sxg.mrp.web.kit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/2/5 15:11
 */
@Data
@Schema(name = "套装号包材版本详情值对象", description = "套装号包材版本详情值对象")
public class KitPackingDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -594943389551544006L;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    private Long materialId;

    /**
     * 包材版本id
     */
    @Schema(description = "包材版本id")
    private Long packingVersionId;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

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
