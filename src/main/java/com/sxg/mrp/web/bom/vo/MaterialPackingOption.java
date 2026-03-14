package com.sxg.mrp.web.bom.vo;

import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import lombok.Data;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/13 13:38
 */
@Data
public class MaterialPackingOption {

    /**
     * 材料ID
     */
    private Long materialId;

    /**
     * 套装号
     */
    private Integer kitNumber;

    /**
     * 主版本号
     */
    private Integer mainVersion;

    /**
     * 版本列表
     */
    private List<PackingVersionEntity> versionList;
}
