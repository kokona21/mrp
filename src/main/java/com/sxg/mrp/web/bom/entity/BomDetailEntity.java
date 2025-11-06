package com.sxg.mrp.web.bom.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * @author: jisai
 * @date: 2025/10/30 17:05
 */
@Data
@TableName("bom_detail")
@EqualsAndHashCode(callSuper = true)
public class BomDetailEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 5508772315063895153L;

    /**
     * bom id
     */
    @TableField("bom_id")
    private Long bomId;

    /**
     * 包材（原材料）物料id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 包材id（包材版本）
     */
    @TableField("packing_material_id")
    private Long packingMaterialId;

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


}
