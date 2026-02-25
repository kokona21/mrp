package com.sxg.mrp.web.kit.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/2/25 13:48
 */
@Data
@Schema(name = "套装号更新表单", description = "套装号更新表单")
public class KitUpdateForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 6340643270409612050L;

}
