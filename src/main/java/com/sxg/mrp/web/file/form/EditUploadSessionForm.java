package com.sxg.mrp.web.file.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/2/25 16:15
 */
@Data
@Schema(name = "编辑上传会话表单", description = "编辑上传会话表单")
public class EditUploadSessionForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -11087985930427652L;

    @Schema(description = "业务ID")
    @NotNull(message = "业务ID不能为空")
    private Long bizId;

    @Schema(description = "业务类型 1：套装号管理 2：包材版本管理")
    @NotNull(message = "业务类型不能为空")
    @Min(value = 1, message = "业务类型不正确")
    @Max(value = 2, message = "业务类型不正确")
    private Integer bizType;
}
