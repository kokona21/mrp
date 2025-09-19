package com.sxg.mrp.web.bom.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * bom 材料实体类
 * 组成bom的所有材料
 * 确认：
 * 1.bom的材料是否也是一个其他bom
 * @author: jisai
 * @date: 2025/9/19 15:42
 */
@Data
@TableName("bom_material")
@EqualsAndHashCode(callSuper = true)
public class BomMaterialEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -7045389118107719421L;

    /**
     * bom id
     */
    @TableField("bom_id")
    private Long bomId;

    /**
     * material id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * quantity
     */
    @TableField("quantity")
    private BigDecimal quantity;



}
