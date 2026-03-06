package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 包材升级表单
 * 用于包材版本升级关联的包材
 * @author: jisai
 * @date: 2026/3/6 10:21
 */
@Data
@Schema(name = "包材升级表单", description = "包材升级表单")
public class PackingForPackingUpgradeForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -6352832444727052725L;

    /**
     * 包材Id
     */
    @Schema(description = "包材id")
    @NotNull(message = "包材id不能为空")
    private Long packingId;

    /**
     * 停用时间
     */
    @Schema(description = "原包材停用时间")
    private LocalDate disableDate;

    /**
     * 套装Id
     */
    @Schema(description = "套装id")
    @NotNull(message = "套装id不能为空")
    private Long kitId;

    /**
     * 新版本启用日期
     */
    @Schema(description = "新版本启用日期")
    private LocalDate newEnableDate;

    /**
     * 新版本停用日期
     */
    @Schema(description = "新版本停用日期")
    private LocalDate newDisableDate;
}
