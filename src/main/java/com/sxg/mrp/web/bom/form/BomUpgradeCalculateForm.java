package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/14 16:47
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "bom升级计算表单", description = "bom升级计算表单")
public class BomUpgradeCalculateForm extends BomUpgradeForm {

    @Serial
    private static final long serialVersionUID = -1382248494064296972L;

    @Schema(description = "套装号主键id")
    @NotNull(message = "套装号主键id不能为空")
    private Long kitId;

    @Schema(description = "包材版本主键id列表")
    private List<BomUpgradeDetailForm> details;

}
