package com.sxg.mrp.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 来源值对象
 * @author: jisai
 * @date: 2026/3/20 16:15
 */
@Data
public class SourceVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1598590896507558211L;

    /**
     * 来源ID
     */
    private Long sourceId;

    /**
     * 目标ID
     */
    private Long sourceDestId;

    /**
     * 来源版本
     */
    private String sourceVersion;

    /**
     * 目标版本
     */
    private String destVersion;

}
