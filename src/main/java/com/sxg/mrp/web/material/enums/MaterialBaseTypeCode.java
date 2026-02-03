package com.sxg.mrp.web.material.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2026/2/3 14:41
 */
@Getter
public enum MaterialBaseTypeCode {

    /**
     * 产成品
     */
    PRODUCTION("06", "产成品"),

    /**
     * 包材
     */
    PACKAGING("04", "包材")
    ;
    private final String code;

    private final String desc;

    MaterialBaseTypeCode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
