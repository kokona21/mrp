package com.sxg.mrp.enums;

import lombok.Getter;

import java.time.LocalDate;

/**
 * 启用状态：待启用，已启用，已停用
 * （1）待启用：启用时间为空 OR 启用时间 > 当前时间
 * （2）已启用：启用时间 ≤ 当前时间 AND（停用时间为空 OR 停用时间 > 当前时间）
 * （3）已停用：停用时间 ≤ 当前时间（不论启用时间是否为空）
 * @author: jisai
 * @date: 2026/3/3 16:52
 */
@Getter
public enum EnableStaus {

    /**
     * 待启用
     */
    WAIT_ENABLE(0, "待启用"),

    /**
     * 已启用
     */
    ENABLE(1, "已启用"),

    /**
     * 已停用
     */
    DISABLE(2, "已停用")
    ;

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 描述
     */
    private final String desc;

    EnableStaus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据启用时间和服务时间计算状态
     * @param enableDate 启用时间
     * @param disableDate 停用时间
     * @return 状态
     */
    public static EnableStaus calculateStatus(LocalDate enableDate, LocalDate disableDate) {
        LocalDate now = LocalDate.now();
        // 先判断停用状态：停用时间 ≤ 当前时间（不论启用时间是否为空）
        if (disableDate != null && !disableDate.isAfter(now)) {
            return DISABLE;
        }
        // 再判断待启用状态：启用时间为空 OR 启用时间 > 当前时间
        if (enableDate == null || enableDate.isAfter(now)) {
            return WAIT_ENABLE;
        }
        // 剩下的就是已启用状态
        return ENABLE;
    }
}
