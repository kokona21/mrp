package com.sxg.mrp.web.material.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 物料库存信息值对象
 * @author: jisai
 * @date: 2025/10/27 16:58
 */
@Data
public class MaterialStorageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -719583620605324249L;

    /**
     * 物料id
     */
    private Long materialId;

    /**
     * 库存组织id
     */
    private Long storageOrgId;

    /**
     * 仓库id
     */
    private Long warehouseId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 库存数量
     */
    private BigDecimal storageQuantity;

    /**
     * 在途数量
     */
    private BigDecimal inboundNotifyQty;

    /**
     * 待质检数量
     */
    private BigDecimal unQualityQty;
}
