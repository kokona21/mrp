package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/13 15:07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "保存bom表单", description = "保存bom表单")
public class BomAddForm extends BomAddFirstStepForm {

    @Serial
    private static final long serialVersionUID = -4142073607887827743L;

    @Schema(description = "保留情况列表")
    @NotNull(message = "保留情况列表不能为空")
    private List<BomAddRetainForm> retainList;

    @Schema(description = "文件会话id")
    private Long fileSessionId;

}
