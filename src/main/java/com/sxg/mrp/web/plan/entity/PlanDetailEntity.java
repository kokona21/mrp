package com.sxg.mrp.web.plan.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * @author: jisai
 * @date: 2026/4/7 16:03
 */
@Data
@TableName("plan_detail")
@EqualsAndHashCode(callSuper = true)
public class PlanDetailEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 460600911782602551L;

    @TableField("plan_id")
    private Long planId;

    /**
     * 产成品物料id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * BOM id
     */
    @TableField("bom_id")
    private Long bomId;

    /**
     * 计划生产量
     */
    @TableField("quantity")
    private BigDecimal quantity;

}
