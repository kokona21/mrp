package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/11 16:53
 */
@Data
@Schema(description = "包材版本变更表单")
public class PackingVersionChangeForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 7457725589373338541L;

    /**
     * 包材版本id
     */
    @Schema(description = "包材版本id")
    @NotNull(message = "包材版本id不能为空")
    private Long packingVersionId;

    /**
     * 变更类型 1：套装号变更 2：包材主版本变更 3：包材次版本号变更
     */
    @NotNull(message = "变更类型不能为空")
    @Schema(description = "变更类型 1：套装号变更 2：包材主版本变更 3：包材次版本号变更")
    @Min(value = 1, message = "变更类型不合法")
    @Max(value = 3, message = "变更类型不合法")
    private Integer changeType;

    /**
     * 变更原因id
     */
    @Schema(description = "变更原因id")
    @NotNull(message = "变更原因id不能为空")
    private Long changeReasonId;

    /**
     * 变更描述
     */
    @Schema(description = "变更描述")
    private String changeDescription;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 文件上传会话id
     */
    @Schema(description = "文件上传会话id")
    private Long fileSessionId;

}
