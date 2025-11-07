package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/7 14:59
 */
@Data
@Schema(name = "包材版本更新表单", description = "包材版本更新表单")
public class PackingVersionUpdateForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -4187370025565873618L;

    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "包材版本名称")
    @Length(max = 30, message = "包材版本名称长度不能超过30个字符")
    private String PackingVersionName;

    @Schema(description = "备注")
    @Length(max = 60, message = "备注长度不能超过60个字符")
    private String remark;


}
