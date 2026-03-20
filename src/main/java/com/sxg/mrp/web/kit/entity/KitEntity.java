package com.sxg.mrp.web.kit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mrp.enums.EnableStaus;
import com.sxg.mrp.enums.SourceType;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 套装号实体类
 * 启用状态：
 * 1.待启用：启用时间为空 OR 启用时间 > 当前时间
 * 2.已启用：启用时间 ≤ 当前时间 AND（停用时间为空 OR 停用时间 > 当前时间）
 * 3.已停用：停用时间 ≤ 当前时间（不论启用时间是否为空）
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
     * 启用状态 <br />
     * 此字段为冗余字段，用于快速查询,实际在升级或者引用时，均会重新计算 <br />
     * 1.待启用 2.已启用 3.已停用 <br />
     * 详见：{@link EnableStaus}
     */
    @TableField("enable_status")
    private Integer enableStatus;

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
     * 来源类型
     * 详见：{@link SourceType}
     */
    @TableField("source_type")
    private Integer sourceType;

    /**
     * 来源id
     */
    @TableField("source_id")
    private Long sourceId;

    /**
     * 来源目标id(从来源id升级到目标id)
     */
    @TableField("source_dest_id")
    private Long sourceDestId;

    /**
     * 描述
     */
    @TableField("description")
    private String description;


}
