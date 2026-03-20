package com.sxg.mrp.web.material.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2025/11/6 14:27
 */
@Data
@Schema(name = "产成品结果VO", description = "产成品结果VO")
public class PackingVersionResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -1386931707652843481L;

    /**
     * 包材版本id
     */
    @Schema(description = "包材版本id")
    private Long id;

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
     * 包材主版本号
     */
    @Schema(description = "包材主版本号")
    private Integer mainVersion;

    /**
     * 包材子版本号
     */
    @Schema(description = "包材子版本号")
    private Integer subVersion;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;

    /**
     * 启用时间
     */
    @Schema(description = "启用时间")
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    @Schema(description = "停用时间")
    private LocalDate disableDate;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 变更类型 1:套装号变更 2：包材主版本号变更 3：包材子版本号变更
     */
    @Schema(description = "变更类型 1:套装号变更 2：包材主版本号变更 3：包材子版本号变更")
    private Integer changeType;

    /**
     * 变更原因id
     */
    @JsonIgnore
    private Long changeReason;

    /**
     * 变更原因
     */
    @Schema(description = "变更原因")
    private String changeReasonDesc;

    /**
     * 关联产成品个数
     */
    @Schema(description = "关联产成品个数")
    private Long unionProductNumber;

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
