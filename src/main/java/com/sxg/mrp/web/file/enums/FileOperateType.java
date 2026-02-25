package com.sxg.mrp.web.file.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2026/2/25 16:57
 */
@Getter
public enum FileOperateType {

    /**
     * 原有文件
     */
    ORIGIN(0, "原有文件"),

    /**
     * 新增文件
     */
    NEW(1, "新增文件"),

    /**
     * 删除文件
     */
    DELETE(2, "删除文件"),
    ;

    private final Integer type;

    private final String desc;

    FileOperateType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }
}
