package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 仓库物料库存信息实体
 * @author: jisai
 * @date: 2025/10/25 15:40
 */
@Data
@TableName("material_storage")
@EqualsAndHashCode(callSuper = true)
public class MaterialStorageEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 5809410267422680855L;

    /**
     * 物料id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 库存组织id
     */
    @TableField("storage_org_id")
    private Long storageOrgId;

    /**
     * 仓库id
     */
    @TableField("warehouse_id")
    private Long warehouseId;

    /**
     * 批次号
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 库存数量
     */
    @TableField("storage_quantity")
    private BigDecimal storageQuantity;

    /**
     * 在途数量
     */
    @TableField("inbound_notify_qty")
    private BigDecimal inboundNotifyQty;

    /**
     * 待质检数量
     */
    @TableField("un_quality_qty")
    private BigDecimal unQualityQty;

}
