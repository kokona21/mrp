package com.sxg.mrp.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * wms 库存信息值对象
 * @author: jisai
 * @date: 2025/10/27 16:26
 */
@Data
public class WmsStorageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 5145536813384434265L;


    /**
     * 库存组织编码
     */
    @JsonAlias("orgNo")
    private String storageOrgCode;

    /**
     * 仓库编码
     */
    @JsonAlias("whNo")
    private String warehouseCode;

    /**
     * 物料编号
     */
    @JsonAlias("materNo")
    private String materialCode;

    /**
     * 批号
     */
    @JsonAlias("entryCode")
    private String batchNo;

    /**
     * 库存数量
     */
    @JsonAlias("qty")
    private BigDecimal storageQuantity;

    /**
     * 在途数量
     */
    @JsonAlias("inboundNotifyQty")
    private BigDecimal inboundNotifyQty;

    /**
     * 待质检数量
     */
    @JsonAlias("unQualityQty")
    private BigDecimal unQualityQty;

}
