package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * bom升级表单
 * @author: jisai
 * @date: 2026/3/14 10:58
 */
@Data
@Schema(name = "bom升级表单", description = "bom升级表单")
public class BomUpgradeForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 3455854139940467814L;

    @Schema(description = "bom主键id")
    @NotNull(message = "bom主键id不能为空")
    private Long bomId;

    @Schema(description = "重大变更标识 true表示重大变更， false表示微小版本变更")
    @NotNull(message = "重大变更标识不能为空")
    private Boolean majorChange;
}
