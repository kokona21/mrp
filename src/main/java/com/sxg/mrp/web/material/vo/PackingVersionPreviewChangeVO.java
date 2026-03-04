package com.sxg.mrp.web.material.vo;

import com.sxg.mrp.web.kit.vo.KitForPackingVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/11 9:45
 */
@Data
@Schema(name = "包材版本预览变更VO", description = "包材版本预览变更VO")
public class PackingVersionPreviewChangeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1302517515275630580L;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private KitForPackingVO kitVO;

    /**
     * 包材主版本号
     */
    @Schema(description = "包材主版本号")
    private Integer mainVersion;

    /**
     * 包材子版本号
     */
    @Schema(description = "包材子版本号")
    private Integer subVersion;
}
