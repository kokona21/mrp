package com.sxg.mrp.web.bom.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 新增bom，第一步表单
 * @author: jisai
 * @date: 2026/3/12 13:31
 */
@Data
@Schema(name = "新增bom，第一步表单", description = "新增bom，第一步表单")
public class BomAddFirstStepForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -713590932887204152L;

    @Schema(description = "物料id(在这里指产成品id)")
    @NotNull(message = "物料id不能为空")
    private Long materialId;

    @Schema(description = "套装号id")
    @NotNull(message = "套装号id不能为空")
    private Long kitId;

    @Schema(description = "主版本号")
    @NotNull(message = "主版本号不能为空")
    private Integer mainVersion;

    /**
     * 启用日期
     */
    @Schema(description = "启用日期")
    private LocalDate enableDate;

    /**
     * 停用日期
     */
    @Schema(description = "停用日期")
    private LocalDate disableDate;

    /**
     * bom 描述
     */
    @Schema(description = "bom 描述")
    private String description;

    /**
     * 子物料列表
     */
    @Schema(description = "子物料列表")
    private List<BomSubMaterialForm> subList;


}
