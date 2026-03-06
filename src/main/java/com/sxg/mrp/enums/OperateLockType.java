package com.sxg.mrp.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2026/3/6 9:41
 */
@Getter
public enum OperateLockType {

    /**
     * 包材操作锁
     */
    PACKING_OPERATE("packingUpgrade"),

    /**
     * 套装号操作锁
     */
    KIT_OPERATE("kitUpgrade")

    ;
    private final String businessName;

    OperateLockType(String businessName) {
        this.businessName = businessName;
    }
}
