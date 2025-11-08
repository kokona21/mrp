package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 包材版本变更引起BOM更新预览VO
 * @author: jisai
 * @date: 2025/11/7 17:15
 */
@Data
@Schema(name = "包材版本变更引起BOM更新预览VO", description = "包材版本变更引起BOM更新预览VO")
public class PackingVersionChangeBomPreviewVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -4604256370811038982L;

    /**
     * 产成品个数
     */
    @Schema(description = "产成品个数")
    private Integer productNumber = 0;

    /**
     * BOM个数
     */
    @Schema(description = "BOM个数")
    private Integer bomNumber = 0;

    /**
     * 详情列表
     */
    @Schema(description = "详情列表")
    private List<PackingVersionChangeBomPreviewDetailVO> detailList;
}
