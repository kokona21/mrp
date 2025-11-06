package com.sxg.mrp.web.material.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/11/4 17:14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "物料分页查询表单")
public class MaterialPageForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = 3498969687074987937L;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料类型ID
     */
    @Schema(description = "物料类型ID")
    private Long materialType;
}
