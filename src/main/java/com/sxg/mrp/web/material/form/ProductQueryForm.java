package com.sxg.mrp.web.material.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/11/6 10:29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "产成品查询表单", description = "产成品查询表单")
public class ProductQueryForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = -5891547769849220960L;

    @Schema(description = "产品编码")
    private String code;

    @Schema(description = "产品名称")
    private String name;

    @Schema(description = "规格型号")
    private String spec;

    @Schema(description = "物料类型")
    private Long materialType;
}
