package com.sxg.mrp.web.bom.vo;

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
    private Long materialId;

    /**
     * 包材版本
     */
    private Long versionId;

    /**
     * 父件数量
     */
    private BigDecimal parentQuantity;

    /**
     * 子件数量
     */
    private BigDecimal childQuantity;


    /**
     * 套装号
     */
    private Integer kitNumber;

    /**
     * 包材主版本号
     */
    private Integer mainVersion;

    /**
     * 包材子版本号
     */
    private Integer subVersion;

    /**
     * 启用时间
     */
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    private LocalDate disableDate;

    /**
     * 乐观锁版本
     */
    private Long version;

    /**
     * 新的套装号
     */
    private Integer newKitNumber;

    /**
     * 新的包材主版本号
     */
    private Integer newMainVersion;

    /**
     * 新的包材子版本号
     */
    private Integer newSubVersion;


}
