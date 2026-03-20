package com.sxg.mrp.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 来源表单
 * @author: jisai
 * @date: 2026/3/20 16:18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SourceForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -6270257155919774713L;

    /**
     * 来源id
     */
    private Long sourceId;

    /**
     * 目标id
     */
    private Long destId;
}
