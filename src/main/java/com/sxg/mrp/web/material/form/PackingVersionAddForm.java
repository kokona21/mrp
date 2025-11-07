package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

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

    @Schema(description = "包材版本名称")
    @NotNull(message = "包材版本名称不能为空")
    @Length(max = 30, message = "包材版本名称长度不能超过30个字符")
    private String PackingVersionName;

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
    @Min(value = 1, message = "套装号不能小于1")
    @Max(value = 65535, message = "套装号不能超过65535")
    private Integer setNumber;

    @Schema(description = "包材前缀版本号 批号")
    @NotBlank(message = "包材前缀版本号不能为空")
    private String prefixVersion;

    @Schema(description = "备注")
    @Length(max = 60, message = "备注长度不能超过60个字符")
    private String remark;

    @Schema(description = "文件id列表")
    private List<Long> fileIds;

}

