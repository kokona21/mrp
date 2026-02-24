package com.sxg.mrp.web.kit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/2/24 16:21
 */
@Data
@Schema(name = "套装号升级预览值对象", description = "套装号升级预览值对象")
public class KitUpgradePreviewVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -5682553214939882607L;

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
     * 新套装号
     */
    @Schema(description = "新套装号")
    private Integer newKitNumber;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;
}
