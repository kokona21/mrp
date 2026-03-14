package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/3/13 14:53
 */
@Data
@Schema(name = "添加BOM预览表单", description = "添加BOM预览表单")
public class BomAddBomPreviewForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -3583113643739420643L;

    @Schema(description = "物料id(在这里指产成品id)")
    @NotNull(message = "物料id不能为空")
    private Long materialId;

    @Schema(description = "主版本号")
    @NotNull(message = "主版本号不能为空")
    private Integer mainVersion;

}
