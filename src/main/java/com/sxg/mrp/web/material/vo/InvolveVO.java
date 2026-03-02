package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 关联的bom和产成品信息
 * @author: jisai
 * @date: 2026/3/2 17:20
 */
@Data
@Schema(description = "关联的bom和产成品信息")
public class InvolveVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 4042879887969636316L;

    /**
     * 产品数量
     */
    @Schema(description = "产品数量")
    private Integer productCount;

    /**
     * bom数量
     */
    @Schema(description = "bom数量")
    private Integer bomCount;

    /**
     * 关联的bom和产成品信息
     */
    @Schema(description = "关联的bom和产成品信息")
    private List<InvolveBomAndProductVO> involveList;
}
