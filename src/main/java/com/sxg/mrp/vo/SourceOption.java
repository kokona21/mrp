package com.sxg.mrp.vo;

import lombok.Data;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/20 16:41
 */
@Data
public class SourceOption {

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

    /**
     * 来源列表
     */
    private List<SourceVO> sourceList;
}
