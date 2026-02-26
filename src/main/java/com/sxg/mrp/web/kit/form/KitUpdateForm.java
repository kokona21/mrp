package com.sxg.mrp.web.kit.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/25 13:48
 */
@Data
@Schema(name = "套装号更新表单", description = "套装号更新表单")
public class KitUpdateForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 6340643270409612050L;

    @Schema(description = "套装号ID")
    @NotNull(message = "套装号ID不能为空")
    private Long id;

    @Schema(description = "文件上传会话ID")
    private Long fileSessionId;

    @Schema(description = "启用日期")
    private LocalDate enableDate;

    @Schema(description = "禁用日期")
    private LocalDate disableDate;

    @Schema(description = "描述")
    private String description;

    @Valid
    @Schema(description = "套装号详情")
    private List<KitDetailAddForm> details;

}
