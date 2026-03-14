package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2026/3/13 15:16
 */
@Data
@Schema(name = "bom保留表单", description = "bom保留表单")
public class BomAddRetainForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 7426154651574369888L;

    @Schema(description = "子版本号")
    @NotNull(message = "子版本号不能为空")
    private Integer subVersion;

    @Schema(description = "是否保留")
    @NotNull(message = "是否保留不能为空")
    private Boolean retain;

    /**
     * 启用日期
     */
    @Schema(description = "启用日期")
    private LocalDate enableDate;

    /**
     * 停用日期
     */
    @Schema(description = "停用日期")
    private LocalDate disableDate;



}
