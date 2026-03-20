package com.sxg.mrp.enums;

import com.sxg.mrp.strategy.source.SourceTypeStrategy;
import com.sxg.mrp.web.material.service.PackingVersionService;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 来源类型枚举
 * @author: jisai
 * @date: 2026/3/20 15:35
 */
@Getter
public enum SourceType {

    /**
     * 包材版本升级
     */
    PACKING_VERSION_UPGRADE(1, "包材版本升级", PackingVersionService.class),

    ;
    private final Integer type;

    private final String desc;

    private final Class<? extends SourceTypeStrategy> bizServiceClass;

    SourceType(Integer type, String desc, Class<? extends SourceTypeStrategy> bizServiceClass) {
        this.type = type;
        this.desc = desc;
        this.bizServiceClass = bizServiceClass;
    }

    private static final Map<Integer, SourceType> TYPE_MAP = new HashMap<>(values().length);

    static {
        for (SourceType sourceType : values()) {
            TYPE_MAP.put(sourceType.type, sourceType);
        }
    }

    public static SourceType of(Integer type) {
        return TYPE_MAP.get(type);
    }
}
