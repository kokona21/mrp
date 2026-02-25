package com.sxg.mrp.web.file.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2026/2/25 16:05
 */
@Getter
public enum FileSessionType {

    /**
     * 新增
     */
    ADD(1, "新增"),

    /**
     * 修改
     */
    EDIT(2, "编辑")

    ;
    private final Integer type;

    private final String desc;

    FileSessionType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }
}
