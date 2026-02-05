package com.sxg.mrp.web.kit.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2026/2/5 14:08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "套装号查询表单", description = "套装号查询表单")
public class KitQueryForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = -9053629407877138399L;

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
     * 规格型号
     */
    @Schema(description = "规格型号")
    private String materialSpec;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;
}
