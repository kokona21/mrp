package com.sxg.mrp.web.bom.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author: jisai
 * @date: 2025/11/12 14:47
 */
@Data
@Schema(name = "BOM视图对象", description = "BOM视图对象")
public class BomVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 679865714941299507L;

    @Schema(description = "BOM主键id")
    private Long id;

    @Schema(description = "产成品物料id")
    private Long materialId;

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
     * 历史产成品数
     */
    @Schema(description = "历史产成品数")
    private Integer historicalProductCount;

    @Schema(description = "创建时间")
    private LocalDateTime created;

    @Schema(description = "更新时间")
    private LocalDateTime updated;

    @JsonIgnore
    private Long creator;

    @JsonIgnore
    private Long editor;

    @Schema(description = "创建人名称")
    private String creatorName;

    @Schema(description = "修改人名称")
    private String editorName;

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
