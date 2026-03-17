package com.sxg.mrp.enums;

import com.sxg.mrp.strategy.operate.OperateLockStrategy;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2026/3/6 9:41
 */
@Getter
public enum OperateLockType {

    /**
     * 包材操作锁
     */
    PACKING_OPERATE(1, "packing:upgrade", "包材版本变更", PackingVersionService.class),

    /**
     * 套装号操作锁
     */
    KIT_OPERATE(2, "kit:upgrade", "套装号升级", KitService.class),

    /**
     * bom新增
     */
    BOM_ADD(3, "bom:add", "bom新增", BomService.class),

    /**
     * bom升级 锁bom对应的产成品，关联 bom,套装号
     */
    BOM_UPGRADE(4, "bom:upgrade", "bom升级", BomService.class),

    ;
    private final Integer code;

    private final String businessKey;

    private final String businessName;

    /**
     * 操作锁策略类
     */
    private final Class<? extends OperateLockStrategy> bizServiceClass;

    private static final Map<Integer, OperateLockType> codeMap = new HashMap<>(values().length);

    static {
        for (OperateLockType type : values()) {
            codeMap.put(type.code, type);
        }
    }

    OperateLockType(Integer code, String businessKey, String businessName, Class<? extends OperateLockStrategy> bizServiceClass) {
        this.code = code;
        this.businessKey = businessKey;
        this.businessName = businessName;
        this.bizServiceClass = bizServiceClass;
    }

    public static OperateLockType of(Integer code) {
        return codeMap.get(code);
    }
}
