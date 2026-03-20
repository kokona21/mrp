package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mrp.enums.SourceType;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 包材及包材版本实体类
 * @author: jisai
 * @date: 2025/10/28 10:34
 */
@Data
@TableName("packing_version")
@EqualsAndHashCode(callSuper = true)
public class PackingVersionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 2474109499038249847L;

    /**
     * 物料id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 套装号
     */
    @TableField("kit_number")
    private Integer kitNumber;

    /**
     * 包材主版本号
     */
    @TableField("main_version")
    private Integer mainVersion;

    /**
     * 包材子版本号
     */
    @TableField("sub_version")
    private Integer subVersion;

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
     * 启用状态 推导字段，此处仅供查询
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
     * 变更类型 1:套装号变更 2：包材主版本号变更 3：包材子版本号变更
     */
    @TableField("change_type")
    private Integer changeType;

    /**
     * 变更原因
     */
    @TableField("change_reason")
    private Long changeReason;

    /**
     * 从哪个版本变更而来
     */
    @TableField("from_version_id")
    private Long fromVersionId;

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

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;


}
