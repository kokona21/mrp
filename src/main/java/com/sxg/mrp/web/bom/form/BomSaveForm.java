package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/16 17:11
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BomSaveForm extends BomUpgradeCalculateForm {

    @Serial
    private static final long serialVersionUID = 6811475744185702719L;

    @Schema(description = "文件会话id")
    private Long fileSessionId;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "保留情况列表")
    @NotNull(message = "保留情况列表不能为空")
    private List<BomAddRetainForm> retainList;
}
