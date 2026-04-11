package com.sxg.mrp.web.material.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2026/4/11 9:25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "可混用的包材版本号查询表单", description = "用于查询可混用的包材版本号的表单")
public class PackingVersionKitForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = 70520517528487824L;

    @Schema(description = "物料编号")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "物料规格")
    private String materialSpec;

}
