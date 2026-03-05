package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/6 16:08
 */
@Data
@Schema(name = "物料简要信息VO", description = "物料简要信息VO")
public class MaterialSimpleVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -6799307295155168183L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "规格型号")
    private String materialSpec;

    @Schema(description = "单位")
    private String unitName;
}
