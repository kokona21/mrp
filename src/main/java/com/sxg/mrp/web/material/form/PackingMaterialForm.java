package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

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
    private Integer changeType;




}
