package com.sxg.mrp.web.bom.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;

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
     * 库存组织id
     */
    @TableField("storage_org_id")
    private Long storageOrgId;

    /**
     * 状态 0:待启用 1：启用 2：停用
     */
    @TableField("status")
    private Integer status;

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
     * bom 描述
     */
    @TableField("description")
    private String description;

    /**
     * 生效日期(当天的00:00:00生效)
     */
    @TableField("effective_date")
    private LocalDate effectiveDate;

    /**
     * 失效日期(当天的23:59:59失效)
     */
    @TableField("expiry_date")
    private LocalDate expiryDate;


}
