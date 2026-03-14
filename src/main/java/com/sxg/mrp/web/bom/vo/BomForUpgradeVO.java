package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * bom升级值对象
 * @author: jisai
 * @date: 2026/3/14 10:30
 */
@Data
@Schema(name = "bom升级值对象", description = "bom升级值对象")
public class BomForUpgradeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -7180625761096334935L;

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
     * 物料规格
     */
    @Schema(description = "物料规格")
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
     * 套装id
     */
    @Schema(description = "套装id")
    private Long kitId;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;
}
