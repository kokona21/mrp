package com.sxg.mrp.web.plan.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2026/4/7 16:31
 */
@Getter
public enum PlanType {

    /**
     * 月度
     */
    MONTHLY(1, "月度"),

    /**
     * 半年度
     */
    HALF_YEARLY(2, "半年度"),

    /**
     * 年度
     */
    YEARLY(3, "年度")

    ;

    private static final Map<Integer, PlanType> TYPE_MAP = new HashMap<>(PlanType.values().length);

    static {
        for (PlanType planType : PlanType.values()) {
            TYPE_MAP.put(planType.type, planType);
        }
    }

    private final Integer type;

    private final String desc;

    PlanType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static PlanType of(Integer type) {
        return TYPE_MAP.get(type);
    }
}
