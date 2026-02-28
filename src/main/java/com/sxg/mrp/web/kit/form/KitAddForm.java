package com.sxg.mrp.web.kit.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/3 14:07
 */
@Data
@Schema(description = "套装号添加值对象")
public class KitAddForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -5311509061865485828L;

    @Schema(description = "物料ID")
    @NotNull(message = "物料ID不能为空")
    private Long materialId;

    @Schema(description = "套装号")
    @NotNull(message = "套装号不能为空")
    @Min(value = 5, message = "套装号版本不能小于5")
    private Integer kitNumber;

    @Schema(description = "启用时间")
    private LocalDate enableDate;

    @Schema(description = "停用时间")
    private LocalDate disableDate;

    @Schema(description = "文件上传会话id")
    private Long fileSessionId;

    @Schema(description = "描述")
    private String description;

    @Valid
    @Schema(description = "套装号明细集合")
    private List<KitDetailAddForm> details;

}
