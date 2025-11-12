package com.sxg.mrp.web.bom.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * @author: jisai
 * @date: 2025/11/12 14:59
 */
@Data
@Schema(name = "BOM查询表单", description = "BOM查询表单")
@EqualsAndHashCode(callSuper = true)
public class BomQueryForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = 764849099194276649L;

    @Schema(description = "主版本号")
    private Integer mainVersion;

    @Schema(description = "子版本号")
    private Integer subVersion;

    @Schema(description = "产成品物料id")
    private Long materialId;

    @Schema(description = "更新开始时间")
    private LocalDateTime updateTimeStart;

    @Schema(description = "更新结束时间")
    private LocalDateTime updateTimeEnd;
}
