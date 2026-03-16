package com.sxg.mrp.enums;

import com.sxg.mrp.strategy.operate.OperateLockStrategy;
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
    PACKING_OPERATE("packingUpgrade", "包材版本变更", null),

    /**
     * 套装号操作锁
     */
    KIT_OPERATE("kitUpgrade", "套装号升级", null),

    /**
     * bom新增
     */
    BOM_ADD("bomAdd", "bom新增", null),

    /**
     * bom升级 锁bom对应的产成品，关联 bom,套装号
     */
    BOM_UPGRADE("bomUpgrade", "bom升级", null),

    ;
    private final String businessKey;

    private final String businessName;

    /**
     * 操作锁策略类
     */
    private final Class<? extends OperateLockStrategy> bizServiceClass;

    OperateLockType(String businessKey, String businessName, Class<? extends OperateLockStrategy> bizServiceClass) {
        this.businessKey = businessKey;
        this.businessName = businessName;
        this.bizServiceClass = bizServiceClass;
    }
}
