package com.sxg.mrp.web.bom.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 包材版本变更引起BOM更新预览详情VO
 * @author: jisai
 * @date: 2025/11/7 17:06
 */
@Data
@Schema(name = "包材版本变更引起BOM更新预览详情VO", description = "包材版本变更引起BOM更新预览详情VO")
public class PackingVersionChangeBomPreviewDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -4604256370811038982L;

    /**
     * bom主键ID
     */
    @JsonIgnore
    private Long id;

    /**
     * bom 库存组织id
     */
    @Schema(description = "库存组织id")
    private Long storageOrgId;

    /**
     * 产成品id
     */
    @Schema(description = "产成品id")
    private Long materialId;

    /**
     * bom状态
     */
    @JsonIgnore
    private Integer status;

    /**
     * 主版本号
     */
    @JsonIgnore
    private Integer mainVersion;

    /**
     * 子版本号
     */
    @JsonIgnore
    private Integer subVersion;

    /**
     * 生效日期(当天的00:00:00生效)
     */
    @JsonIgnore
    private LocalDate effectiveDate;

    /**
     * 库存组织名称
     */
    @Schema(description = "库存组织名称")
    private String storageOrgName;

    /**
     * 库存组织编码
     */
    @Schema(description = "库存组织编码")
    private String storageOrgCode;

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
     * 当前库存
     */
    @Schema(description = "当前库存")
    private BigDecimal currentStock;

    /**
     * 变更的BOM列表
     */
    @Schema(description = "变更的BOM列表")
    private List<PackingVersionChangeBomChangeVO> changeBomList;
}
