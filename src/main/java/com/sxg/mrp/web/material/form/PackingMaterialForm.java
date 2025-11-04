package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/3 15:15
 */
@Data
@Schema(description = "包材变更表单")
public class PackingMaterialForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 6431006165456619923L;

    /**
     * 包材版本id
     */
    @Schema(description = "包材版本id")
    @NotNull(message = "包材版本id不能为空")
    private Long packingMaterialId;

    /**
     * 变更类型 1：套装号变更 2：包材主版本变更 3：包材次版本号变更
     */
    @NotNull(message = "变更类型不能为空")
    @Schema(description = "变更类型 1：套装号变更 2：包材主版本变更 3：包材次版本号变更")
    @Min(value = 1, message = "变更类型不合法")
    @Max(value = 3, message = "变更类型不合法")
    private Integer changeType;

    /**
     * 变更后版本号 包材主版本号
     */
    @Schema(description = "变更后版本号 包材主版本号")
    private Integer newMainVersion;

    /**
     * 变更后版本号 包材次版本号
     */
    @Schema(description = "变更后版本号 包材次版本号")
    private Integer newSubVersion;

    /**
     * 变更后套装号
     */
    @Schema(description = "变更后套装号")
    private String newSetNumber;

    /**
     * 变更原因（变更内容里的变更类型）
     */
    @NotNull(message = "变更原因不能为空")
    @Schema(description = "变更原因")
    private Integer changeReason;

    /**
     * 变更描述
     */
    @Schema(description = "变更描述")
    private String changeDesc;

    /**
     * 相关文件id列表
     */
    @Schema(description = "相关文件id列表")
    private List<Long> fileIds;




}
