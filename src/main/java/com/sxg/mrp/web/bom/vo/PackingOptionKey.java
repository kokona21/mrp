package com.sxg.mrp.web.bom.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 包材版本key
 * @author: jisai
 * @date: 2026/3/13 13:43
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PackingOptionKey {

    /**
     * 材料ID
     */
    private Long materialId;

    /**
     * 套装号
     */
    private Integer kitNumber;

    /**
     * 主版本号
     */
    private Integer mainVersion;
}
