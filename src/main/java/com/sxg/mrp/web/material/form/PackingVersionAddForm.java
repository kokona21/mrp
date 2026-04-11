package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2025/11/7 11:04
 */
@Data
@Schema(name = "包材版本新增表单", description = "包材版本新增表单")
public class PackingVersionAddForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 3162415388727025994L;

    @Schema(description = "包材物料id")
    @NotNull(message = "包材物料id不能为空")
    private Long materialId;

    /**
     * 启用时间
     */
    @Schema(description = "启用时间")
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    @Schema(description = "停用时间")
    private LocalDate disableDate;

    @Schema(description = "包材主版本号")
    @NotNull(message = "包材主版本号不能为空")
    @Max(value = 65535, message = "包材主版本号不能超过65535")
    @Min(value = 1, message = "包材主版本号不能小于1")
    private Integer mainVersion;

    @Schema(description = "包材子版本号")
    @NotNull(message = "包材子版本号不能为空")
    @Max(value = 65535, message = "包材子版本号不能超过65535")
    @Min(value = 1, message = "包材子版本号不能小于1")
    private Integer subVersion;

    @Schema(description = "套装号")
    @NotNull(message = "套装号不能为空")
    @Min(value = 5, message = "套装号不能小于5")
    @Max(value = 65535, message = "套装号不能超过65535")
    private Integer kitNumber;

    @Schema(description = "备注")
    @Length(max = 200, message = "备注长度不能超过200个字符")
    private String remark;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @Length(max = 500, message = "描述长度不能超过500个字符")
    private String description;

    @Schema(description = "文件上传会话id")
    private Long fileSessionId;

}

