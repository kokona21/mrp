package com.sxg.mrp.web.kit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 套装号简单值对象
 * @author: jisai
 * @date: 2026/3/4 16:41
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "套装号简单值对象", description = "套装号简单值对象")
public class KitSimpleVO {
    /**
     * 套装号ID
     */
    @Schema(description = "套装号ID")
    private Long kitId;

    @Schema(description = "套装号")
    private Integer kitNumber;
}
