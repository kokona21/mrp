package com.sxg.mrp.web.bom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/12 15:02
 */
@Data
@Schema(name = "新增bom第一步结果值对象", description = "新增bom第一步结果值对象")
public class BomAddFirstStepResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 7941934211323689184L;

    @Schema(description = "主版本号")
    private Integer mainVersion;

    @Schema(description = "子版本号")
    private Integer subVersion;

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
     * 当前bom详情列表
     */
    @Schema(description = "当前bom详情列表")
    private List<BomAddFirstStepDetailResultVO> details;


}
