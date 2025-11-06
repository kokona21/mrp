package com.sxg.mrp.web.material.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/11/6 16:02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "产成品物料查询表单", description = "产成品物料查询表单")
public class ProductKeywordQueryForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = -7422133875847389573L;

    @Schema(description = "关键字(产品编码、名称、规格型号)")
    private String keyword;
}
