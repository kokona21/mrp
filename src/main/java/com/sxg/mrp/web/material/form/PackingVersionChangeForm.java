package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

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
     * 套装id
     */
    @Schema(description = "套装号id")
    @NotNull(message = "套装号id不能为空")
    private Long kitId;

    /**
     * 新版本启用日期
     */
    @Schema(description = "新版本启用日期")
    private LocalDate newEnableDate;

    /**
     * 新版本停用日期
     */
    @Schema(description = "新版本停用日期")
    private LocalDate newDisableDate;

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

    /**
     * BOM表单列表
     */
    @Valid
    @Schema(description = "BOM表单列表")
    @NotBlank(message = "BOM表单列表不能为空")
    @NotNull(message = "BOM表单列表不能为空")
    private List<BomForPackingUpgradeForm> bomFormList;

}
