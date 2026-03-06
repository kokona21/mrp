package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * bom升级表单
 * @author: jisai
 * @date: 2026/3/5 17:09
 */
@Data
@Schema(name = "bom升级表单", description = "bom升级表单")
public class BomForPackingUpgradeForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -7662053434430213549L;

    /**
     * bom Id
     */
    @Schema(description = "bom id")
    @NotNull(message = "bom id不能为空")
    private Long bomId;

    /**
     * 失效日期
     */
    @Schema(description = "旧版本失效日期")
    private LocalDate disableDate;

    /**
     * 新版本是否保留
     */
    @NotNull(message = "新版本是否保留不能为空")
    @Schema(description = "新版本是否保留")
    private Boolean newVersionRetained;

    /**
     * 新版本启用日期
     */
    @Schema(description = "新版本启用日期")
    private LocalDate newEnableDate;

    /**
     * 新版本失效日期
     */
    @Schema(description = "新版本停用日期")
    private LocalDate newDisableDate;

    /**
     * 包材列表
     */
    @Valid
    @Schema(description = "包材列表")
    private List<PackingForPackingUpgradeForm> packingList;
}
