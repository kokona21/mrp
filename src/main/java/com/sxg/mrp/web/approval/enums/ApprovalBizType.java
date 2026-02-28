package com.sxg.mrp.web.approval.enums;

import com.sxg.mrp.strategy.approval.ApprovalStrategy;
import com.sxg.mrp.web.kit.service.KitService;
import lombok.Getter;

/**
 * @author: jisai
 * @date: 2026/2/27 15:07
 */
@Getter
public enum ApprovalBizType {

    /**
     * 套装号管理
     */
    KIT_MANAGEMENT(1, KitService.class, "套装号管理"),

    /**
     * 包材版本管理
     */
    PACKING_VERSION_MANAGEMENT(2, KitService.class, "包材版本管理"),

    ;

    /**
     * 类型
     */
    private final Integer type;

    /**
     * 业务服务类
     */
    private final Class<? extends ApprovalStrategy> bizServiceClass;

    /**
     * 描述
     */
    private final String description;

    ApprovalBizType(Integer type, Class<? extends ApprovalStrategy> bizServiceClass, String description) {
        this.type = type;
        this.bizServiceClass = bizServiceClass;
        this.description = description;
    }
}
