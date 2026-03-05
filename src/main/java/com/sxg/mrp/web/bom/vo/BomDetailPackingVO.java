package com.sxg.mrp.web.bom.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * bom详情以及与其对应的包材版本信息值对象
 * 用于包材版本升级过程中的信息传递
 * @author: jisai
 * @date: 2026/3/5 9:31
 */
@Data
public class BomDetailPackingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -7032519653286609079L;

    /**
     * bom id
     */
    private Long bomId;

    /**
     * 物料（包材）id
     * material_id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 包材版本
     */
    @TableField("version_id")
    private Long versionId;

    /**
     * 父件数量
     */
    @TableField("parent_quantity")
    private BigDecimal parentQuantity;

    /**
     * 子件数量
     */
    @TableField("child_quantity")
    private BigDecimal childQuantity;

    /**
     * 套装id
     */
    @TableField("kit_id")
    private Long kitId;

    /**
     * 包材主版本号
     */
    @TableField("main_version")
    private Integer mainVersion;

    /**
     * 包材子版本号
     */
    @TableField("sub_version")
    private Integer subVersion;

    /**
     * 启用时间
     */
    @TableField("enable_date")
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    @TableField("disable_date")
    private LocalDate disableDate;


}
