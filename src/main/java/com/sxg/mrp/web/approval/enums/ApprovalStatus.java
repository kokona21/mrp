package com.sxg.mrp.web.approval.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2026/2/26 15:34
 */
@Getter
public enum ApprovalStatus {

    /**
     * 草稿
     */
    DRAFT(0, "草稿"),

    /**
     * 待审批
     */
    PENDING(1, "待审批"),

    /**
     * 审批中
     */
    APPROVING(2, "审批中"),

    /**
     * 审批通过
     */
    APPROVED(3, "审批通过"),

    /**
     * 审批拒绝
     */
    REJECTED(4, "审批拒绝")
    ;

    private final Integer code;

    private final String desc;

    ApprovalStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
