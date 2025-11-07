package com.sxg.mrp.web.material.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/11/6 15:00
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "包材版本查询表单", description = "包材版本查询表单")
public class PackingVersionQueryForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = -2277395606216989411L;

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
     * 产成品id
     */
    @Schema(description = "产成品id")
    private Long productId;


}
