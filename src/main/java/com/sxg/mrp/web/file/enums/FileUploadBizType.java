package com.sxg.mrp.web.file.enums;

import com.sxg.mrp.strategy.file.FileStrategy;
import com.sxg.mrp.web.bom.service.BomFileService;
import com.sxg.mrp.web.kit.service.KitFileService;
import com.sxg.mrp.web.material.service.PackingVersionFileService;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2026/2/25 15:37
 */
@Getter
public enum FileUploadBizType {

    /**
     * 套装号管理
     */
    KIT_MANAGEMENT(1, KitFileService.class, 5, "套装号管理"),

    /**
     * 包材版本管理
     */
    PACKAGING_VERSION_MANAGEMENT(2, PackingVersionFileService.class, 5, "包材版本管理"),

    /**
     * BOM管理
     */
    BOM_MANAGEMENT(3, BomFileService.class, 5, "BOM管理"),
    ;

    /**
     * 类型
     */
    private final Integer type;

    /**
     * 业务服务类
     */
    private final Class<? extends FileStrategy> bizServiceClass;

    /**
     * 最大文件数
     */
    private final Integer maxFiles;

    /**
     * 描述
     */
    private final String desc;

    /**
     * 类型与枚举的映射
     */
    private static final Map<Integer, FileUploadBizType> map = new HashMap<>();

    static {
        for (FileUploadBizType value : values()) {
            map.put(value.type, value);
        }
    }

    FileUploadBizType(Integer type, Class<? extends FileStrategy> bizServiceClass, Integer maxFiles, String desc) {
        this.type = type;
        this.bizServiceClass = bizServiceClass;
        this.maxFiles = maxFiles;
        this.desc = desc;
    }

    /**
     * 根据类型获取枚举
     * @param type 类型
     * @return 枚举
     */
    public static FileUploadBizType of(Integer type) {
        return map.get(type);
    }

}
