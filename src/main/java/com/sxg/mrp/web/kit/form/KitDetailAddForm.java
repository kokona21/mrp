package com.sxg.mrp.web.kit.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/2/3 14:20
 */
@Data
@Schema(name = "套装号详情值对象", description = "套装号详情值对象")
public class KitDetailAddForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -7775519241658338094L;

    @Schema(description = "包材物料ID")
    @NotNull(message = "包材物料ID不能为空")
    private Long materialId;

    @Schema(description = "包材版本ID")
    @NotNull(message = "包材版本ID不能为空")
    private Long packingVersionId;
}
