package com.sxg.mrp.web.material.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 关联的bom和产成品信息：BOM信息
 * @author: jisai
 * @date: 2026/3/2 13:57
 */
@Data
@Schema(name = "关联的bom和产成品信息:BOM信息", description = "关联的bom和产成品信息：BOM信息")
public class InvolveBomVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -2741260838052936921L;

    @Schema(description = "bom id")
    private Long bomId;

    /**
     * 主版本号
     */
    @Schema(description = "主版本号")
    private Integer mainVersion;

    /**
     * 子版本号
     */
    @Schema(description = "子版本号")
    private Integer subVersion;

    /**
     * 生效日期(当天的00:00:00生效)
     */
    @TableField("effective_date")
    private LocalDate effectiveDate;

    /**
     * 失效日期(当天的23:59:59失效)
     */
    @TableField("expiry_date")
    private LocalDate expiryDate;

    /**
     * 新主版本号
     */
    @Schema(description = "新主版本号")
    private Integer newMainVersion;

    /**
     * 新子版本号
     */
    @Schema(description = "新子版本号")
    private Integer newSubVersion;

    /**
     * 新生效日期 默认当天
     */
    @Schema(description = "新生效日期")
    private LocalDate newEffectiveDate;

    /**
     * 新失效日期(三年后的今天)
     */
    @Schema(description = "新失效日期")
    private LocalDate newExpiryDate;

    /**
     * 包材信息
     */
    @Schema(description = "包材信息")
    private List<InvolvePackingVO> packingList;
}
