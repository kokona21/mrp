package com.sxg.mrp.web.kit.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2026/2/24 9:56
 */
@Data
@Schema(name = "套装号状态表单", description = "套装号状态表单")
public class KitStatusForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -8476600022212599780L;

    @Schema(description = "套装号id")
    @NotNull(message = "套装号id不能为空")
    private Long id;

    @Schema(description = "启用日期")
    private LocalDate enableDate;

    @Schema(description = "禁用日期")
    private LocalDate disableDate;
}
