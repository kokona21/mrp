package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/12 16:09
 */
@Data
@Schema(name = "包材版本详情VO", description = "包材版本详情VO")
public class PackingVersionDetailVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1538161243123064548L;

    @Schema(description = "包材版本ID")
    private Long id;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 规格型号
     */
    @Schema(description = "规格型号")
    private String materialSpec;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;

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
     * 变更描述
     */
    @Schema(description = "变更描述")
    private String changeDescription;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "文件ID列表")
    private List<Long> fileIds;


}
