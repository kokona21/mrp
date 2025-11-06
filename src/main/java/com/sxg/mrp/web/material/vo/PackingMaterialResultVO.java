package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/6 14:27
 */
@Data
@Schema(name = "产成品结果VO", description = "产成品结果VO")
public class PackingMaterialResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -1386931707652843481L;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 规格型号
     */
    @Schema(description = "规格型号")
    private String materialSpec;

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

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer setNumber;

    /**
     * 包材前缀版本号 批号，不管从哪里来，没有新增，一个物料对应多个。发生变更时，此批号不变
     */
    @Schema(description = "包材前缀版本号")
    private String prefixVersion;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

}
