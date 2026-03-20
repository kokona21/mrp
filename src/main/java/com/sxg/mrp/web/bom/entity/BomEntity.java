package com.sxg.mrp.web.bom.entity;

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
 * bom 只有主版本号，没有小版本号
 * 包材小版本变动，不影响bom版本变动，
 * 在跑mrp计划时，默认取包材所有小版本号的所有库存。
 * 小版本（最小的那个版本）
 * Z+“数字 01 开头”，+“.”+“数字开头”，大变更变化中间的数字，小变更变化后面的数字
 * 例如：Z01.01、Z01.02、Z02.01
 * @author: jisai
 * @date: 2025/9/19 15:12
 */
@Data
@TableName("bom")
@EqualsAndHashCode(callSuper = true)
public class BomEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -2385111359824640058L;

    /**
     * 产成品物料id
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 主版本号
     */
    @TableField("main_version")
    private Integer mainVersion;

    /**
     * 子版本号
     */
    @TableField("sub_version")
    private Integer subVersion;

    /**
     * 套装id
     */
    @TableField("kit_id")
    private Long kitId;

    /**
     * 启用日期
     */
    @TableField("enable_date")
    private LocalDate enableDate;

    /**
     * 停用日期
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
     * 来源id（从哪个bom升级而来）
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
     * bom 描述
     */
    @TableField("description")
    private String description;
}
