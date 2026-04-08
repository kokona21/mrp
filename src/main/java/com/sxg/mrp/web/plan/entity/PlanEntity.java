package com.sxg.mrp.web.plan.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mrp.web.plan.enums.PlanType;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDate;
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
     * 详见: {@link PlanType}
     */
    @TableField("plan_type")
    private Integer planType;

    /**
     * 开始日期
     */
    @TableField("start_date")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @TableField("end_date")
    private LocalDate endDate;

    /**
     * completion_rate 每天定时任务计算
     */
    @TableField("completion_rate")
    private BigDecimal completionRate;

    /**
     * 审批id
     */
    @TableField("approval_id")
    private Long approvalId;

    /**
     * 审批状态
     */
    @TableField("approval_status")
    private Integer approvalStatus;

    /**
     * 最新审批时间
     */
    @TableField("latest_approval_time")
    private LocalDateTime latestApprovalTime;
}
