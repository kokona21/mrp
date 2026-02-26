package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;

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
    @TableField("set_number")
    private Integer setNumber;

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
     * 变更描述
     */
    @TableField("change_description")
    private String changeDescription;

    /**
     * 从哪个版本变更而来
     */
    @TableField("from_version_id")
    private Long fromVersionId;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;


}
