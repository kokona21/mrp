package com.sxg.mrp.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 物料联合查询表单
 * 用于各个弹窗的物料查询
 * @author: jisai
 * @date: 2026/3/19 15:47
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaterialUnionQueryForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = -7547241319057671375L;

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

    @Schema(description = "规格型号")
    private String materialSpec;

    @Schema(description = "物料ID 下拉选择指定的物料后再传这个字段")
    private Long materialId;



}
