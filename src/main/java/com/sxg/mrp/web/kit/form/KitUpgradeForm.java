package com.sxg.mrp.web.kit.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 套装号升级表单
 * @author: jisai
 * @date: 2026/2/24 16:13
 */
@Data
@Schema(name = "套装号升级表单", description = "套装号升级表单")
public class KitUpgradeForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 5705908357521080765L;

    @Schema(description = "原套装号ID")
    private Long id;


}
