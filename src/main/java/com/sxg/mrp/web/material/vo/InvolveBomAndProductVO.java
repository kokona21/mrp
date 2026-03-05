package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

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
     * 产品id
     */
    @Schema(description = "产品id")
    private Long productId;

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
     * bom信息
     */
    @Schema(description = "bom信息")
    private List<InvolveBomVO> bomList;

}
