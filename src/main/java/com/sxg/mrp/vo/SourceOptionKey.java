package com.sxg.mrp.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: jisai
 * @date: 2026/3/20 16:39
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SourceOptionKey {

    /**
     * 来源类型
     */
    private Integer sourceType;

    /**
     * 来源ID
     */
    private Long sourceId;

    /**
     * 目标ID
     */
    private Long sourceDestId;
}
