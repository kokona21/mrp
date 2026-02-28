package com.sxg.mrp.web.approval.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2026/2/27 15:30
 */
@Getter
public enum ApprovalOperateType {

    /**
     * 新增
     */
    ADD(1, "新增"),

    /**
     * 编辑
     */
    EDIT(2, "编辑"),

    /**
     * 升级
     */
    UPGRADE(3, "升级")

    ;
    private final Integer code;

    private final String desc;

    ApprovalOperateType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
