package com.sxg.mrp.web.kit.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author: jisai
 * @date: 2026/2/5 13:23
 */
@Data
@Schema(name = "套装结果值对象", description = "套装结果值对象")
public class KitResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 7643579782461318187L;

    /**
     * 套装号id
     */
    @Schema(description = "套装号id")
    private Long id;

    @Schema(description = "启用时间 没有默认未启用")
    private LocalDate enableDate;

    @Schema(description = "停用时间 没有默认未停用")
    private LocalDate disableDate;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updated;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime created;

    /**
     * 更新人
     */
    @JsonIgnore
    private Long editor;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    private String editorName;

    /**
     * 创建人
     */
    @JsonIgnore
    private Long creator;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    private String creatorName;

    /**
     * 历史套装号数
     */
    @Schema(description = "历史套装号数")
    private Integer historyKitNumber;

    /**
     * 物料id
     */
    @JsonIgnore
    private Long materialId;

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
     * 来源类型
     */
    @JsonIgnore
    private Integer sourceType;

    /**
     * 来源ID
     */
    @JsonIgnore
    private Long sourceId;

    /**
     * 目标ID
     */
    @JsonIgnore
    private Long sourceDestId;

    /**
     * 来源类型
     */
    @Schema(description = "来源类型")
    private String sourceTypeDesc;

    /**
     * 来源版本
     */
    @Schema(description = "来源版本")
    private String sourceVersion;

    /**
     * 目标版本
     */
    @Schema(description = "目标版本")
    private String destVersion;
}
