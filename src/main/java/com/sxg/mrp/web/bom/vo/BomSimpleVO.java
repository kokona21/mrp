package com.sxg.mrp.web.bom.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * bom 简单值对象
 * @author: jisai
 * @date: 2026/3/4 17:02
 */
@Data
public class BomSimpleVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -5204107970114882255L;

    /**
     * id
     */
    private Long id;

    /**
     * 产成品id
     */
    private Long materialId;

    /**
     * 主版本号
     */
    private Integer mainVersion;

    /**
     * 子版本号
     */
    private Integer subVersion;


    /**
     * 生效日期
     */
    private LocalDate enableDate;

    /**
     * 失效日期
     */
    private LocalDate disableDate;
}
