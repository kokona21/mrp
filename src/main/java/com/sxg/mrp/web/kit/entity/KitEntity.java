package com.sxg.mrp.web.kit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 套装号实体类
 * @author: jisai
 * @date: 2026/2/3 9:25
 */
@Data
@TableName("kit")
@EqualsAndHashCode(callSuper = true)
public class KitEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1309411131944668643L;

    /**
     * 产成品id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 套装号
     */
    @TableField("kit_number")
    private Integer kitNumber;

    /**
     * 启用时间
     */
    @TableField("enable_date")
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    @TableField("disable_date")
    private LocalDate disableDate;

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

    /**
     * 来源id
     */
    @TableField("from_id")
    private Long fromId;

    /**
     * 描述
     */
    @TableField("description")
    private String description;


}
