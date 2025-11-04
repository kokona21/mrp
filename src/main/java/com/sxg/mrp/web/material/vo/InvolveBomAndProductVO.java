package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 关联的bom和产成品信息
 * @author: jisai
 * @date: 2025/11/4 14:43
 */
@Data
@Schema(description = "关联的bom和产成品信息")
public class InvolveBomAndProductVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -4558109482477977293L;

    /**
     * bom 主版本号
     */
    @Schema(description = "bom 主版本号")
    private Integer bomMainVersion;

    /**
     * bom 子版本号
     */
    @Schema(description = "bom 子版本号")
    private Integer bomSubVersion;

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
     * bom版本生效日期
     */
    @Schema(description = "bom版本生效日期")
    private LocalDate bomEffectiveDate;

    /**
     * bom 新主版本号
     */
    @Schema(description = "bom新主版本号")
    private Integer newBomMainVersion;

    /**
     * bom 新子版本号
     */
    @Schema(description = "bom新子版本号")
    private Integer newBomSubVersion;


}
