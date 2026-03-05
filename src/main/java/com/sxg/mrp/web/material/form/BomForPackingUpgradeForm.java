package com.sxg.mrp.web.material.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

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
     * bomId
     */
    @Schema(description = "bom id")
    private Long bomId;

    /**
     * 失效日期
     */
    @Schema(description = "失效日期")
    private LocalDate disableDate;

    /**
     * 新版本是否保留
     */
    //todo 明天继续
    @Schema(description = "新版本是否保留")
    private Boolean newVersionRetained;
}
