package com.sxg.mrp.web.kit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 套装号值对象-用于包材版本升级
 * @author: jisai
 * @date: 2026/3/4 16:40
 */
@Data
@Schema(name = "套装号值对象-用于包材版本升级", description = "套装号值对象-用于包材版本升级")
public class KitForPackingVO implements Serializable {


    @Serial
    private static final long serialVersionUID = 3188034155120089921L;

    @Schema(description = "最新套装号")
    private KitSimpleVO latestKit;

    @Schema(description = "可用的套装号列表")
    private List<KitSimpleVO> availableList;
}
