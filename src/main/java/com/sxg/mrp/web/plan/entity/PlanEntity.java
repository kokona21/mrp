package com.sxg.mrp.web.plan.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author: jisai
 * @date: 2025/11/17 16:03
 */
@Data
@TableName("mrp_plan")
@EqualsAndHashCode(callSuper = true)
public class PlanEntity extends BaseEntity {


    @Serial
    private static final long serialVersionUID = -3917789715869066519L;

    @TableField("plan_name")
    private String planName;

    /**
     * 计划类型 1：月度 2：半年度 3：年度
     */
    @TableField("plan_type")
    private Integer planType;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 完成度
     */
    @TableField("completion_rate")
    private BigDecimal completionRate;

    /**
     * 状态
     */
    @TableField("status")
    private Integer status;
}
