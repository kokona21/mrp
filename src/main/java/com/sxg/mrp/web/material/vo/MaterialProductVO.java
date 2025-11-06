package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author: jisai
 * @date: 2025/11/6 10:41
 */
@Data
@Schema(name = "产成品VO", description = "产成品VO")
public class MaterialProductVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -2533900080128166822L;

    @Schema(description = "产品名称")
    private String materialName;

    @Schema(description = "产品编码")
    private String materialCode;

    @Schema(description = "规格型号")
    private String materialSpec;

    @Schema(description = "零售价")
    private BigDecimal retailPrice;

    @Schema(description = "防窜标识")
    private Boolean channelingFlag;
}
