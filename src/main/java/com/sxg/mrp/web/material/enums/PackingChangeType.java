package com.sxg.mrp.web.material.enums;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 包材变更类型枚举
 * @author: jisai
 * @date: 2025/10/31 17:03
 */
@Getter
public enum PackingChangeType {

    /**
     * 套装号变更
     */
    KIT_NUMBER_CHANGE(1, "套装号变更"),

    /**
     * 包材主版本变更
     */
    MAIN_VERSION_CHANGE(2, "包材主版本变更"),

    /**
     * 包材次版本号变更
     */
    SUB_VERSION_CHANGE(3, "包材次版本号变更")
    ;

    private final Integer code;

    private final String name;

    private static final Map<Integer, PackingChangeType> codeMap;

    static {
        codeMap = new HashMap<>();
        for (PackingChangeType changeType : PackingChangeType.values()) {
            codeMap.put(changeType.getCode(), changeType);
        }
    }

    PackingChangeType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 校验code是否合法
     * @param code code
     * @return 是否合法 true 合法 false 不合法
     */
    public static boolean validateCode(Integer code) {
        return codeMap.containsKey(code);
    }

    public static PackingChangeType of(Integer code) {
        return codeMap.get(code);
    }


}
