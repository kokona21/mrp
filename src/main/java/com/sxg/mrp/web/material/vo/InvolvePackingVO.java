package com.sxg.mrp.web.material.vo;

import com.sxg.mrp.web.kit.vo.KitForPackingVO;
import com.sxg.mrp.web.kit.vo.KitSimpleVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 关联的包材版本信息
 * @author: jisai
 * @date: 2026/3/2 17:04
 */
@Data
public class InvolvePackingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 5365440068272895179L;

    /**
     * 包材版本id
     */
    @Schema(description = "包材版本id")
    private Long packingId;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private KitSimpleVO kitSimpleVO;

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
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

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
     * 单位
     */
    @Schema(description = "单位")
    private String unitName;

    /**
     * 启用时间
     */
    @Schema(description = "启用时间")
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    @Schema(description = "停用时间")
    private LocalDate disableDate;

    /**
     * 生效状态 0 待启用 1 已启用 2 已停用
     */
    @Schema(description = "生效状态 0 待启用 1 已启用 2 已停用")
    private Integer enableStatus;

    /**
     * 新套装号
     */
    @Schema(description = "新套装号")
    private KitForPackingVO newKit;

    /**
     * 新包材主版本号
     */
    @Schema(description = "新包材主版本号")
    private Integer newMainVersion;

    /**
     * 新包材子版本号
     */
    @Schema(description = "新包材子版本号")
    private Integer newSubVersion;
}
