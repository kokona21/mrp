package com.sxg.mrp.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author: jisai
 * @date: 2025/10/25 9:42
 */
@Data
public class GsMaterialVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 9109672305530533169L;


    /**
     * 物料名称
     */
    @JsonAlias("MaterialName")
    private String materialName;

    /**
     * 物料编码
     */
    @JsonAlias("MaterialCode")
    private String materialCode;

    /**
     * 物料分类编码
     */
    @JsonAlias("MaterialSortCode")
    private String materialTypeCode;

    /**
     * 物料规格
     */
    @JsonAlias("Specs")
    private String materialSpec;

    /**
     * 助记码
     */
    @JsonAlias("KeyWord")
    private String mnemonicCode;

    /**
     * 状态
     */
    @JsonAlias("StopFlag")
    private String status;

    /**
     * 单位名称
     */
    @JsonAlias("UnitName")
    private String unitName;

    /**
     * 单位重量
     */
    @JsonAlias("EachWeight")
    private BigDecimal unitWeight;

    /**
     * 防窜标识
     */
    @JsonAlias("IFFCSP")
    private String channelingFlag;

    /**
     * 溢量百分比
     */
    @JsonAlias("ExPercentage")
    private BigDecimal overflowPercentage;

    /**
     * 发货溢量百分比
     */
    @JsonAlias("ExPercentFH")
    private BigDecimal deliveryOverflowPercentage;

    /**
     * 零售价
     */
    @JsonAlias("RetailPrice")
    private BigDecimal retailPrice;

    /**
     * 产地
     */
    @JsonAlias("Producer")
    private String originPlace;


}
