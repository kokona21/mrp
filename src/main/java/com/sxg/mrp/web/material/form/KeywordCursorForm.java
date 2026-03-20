package com.sxg.mrp.web.material.form;

import com.sxg.common.CursorRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2026/3/20 13:38
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "关键字cursor表单", description = "关键字cursor表单")
public class KeywordCursorForm extends CursorRequest {

    @Serial
    private static final long serialVersionUID = -2607534161737816044L;

    @Schema(description = "关键字")
    private String keyword;


}
