package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author: jisai
 * @date: 2025/11/4 16:35
 */
@Data
@Schema(description = "物料VO")
public class MaterialVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -8462087482309976551L;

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
     * 物料类别
     */
    @Schema(description = "物料类别")
    private String materialType;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialSpec;

    /**
     * 助记码
     */
    @Schema(description = "助记码")
    private String mnemonicCode;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Boolean status;

    /**
     * 体积 无对应字段
     */
    @Schema(description = "体积")
    private BigDecimal volume;

    /**
     * 单重
     */
    @Schema(description = "单重")
    private BigDecimal unitWeight;

    /**
     * 防窜标识
     */
    @Schema(description = "防窜标识")
    private Boolean channelingFlag;

    /**
     * 溢量百分比
     */
    @Schema(description = "溢量百分比")
    private BigDecimal overflowPercentage;

    /**
     * 发货溢量百分比
     */
    @Schema(description = "发货溢量百分比")
    private BigDecimal deliveryOverflowPercentage;

    /**
     * 零售价
     */
    @Schema(description = "零售价")
    private BigDecimal retailPrice;

    /**
     * 初验标识 无对应字段
     */
    @Schema(description = "初验标识")
    private Boolean initCheckFlag;

    /**
     * 检验标识 无对应字段
     */
    @Schema(description = "检验标识")
    private Boolean checkFlag;

    /**
     * 抽检比例 无对应字段
     */
    @Schema(description = "抽检比例")
    private BigDecimal checkRatio;

    /**
     * 产地
     */
    @Schema(description = "产地")
    private String originPlace;
}
