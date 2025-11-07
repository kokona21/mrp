package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 04的是包材，06的是成品
 * @author: jisai
 * @date: 2025/10/21 14:42
 */
@Data
@TableName("material_type")
@EqualsAndHashCode(callSuper = true)
public class MaterialTypeEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -3991852895269433391L;

    /**
     * 物料类别名称
     */
    @TableField("name")
    private String name;

    /**
     * 物料类别编码
     */
    @TableField("code")
    private String code;

    /**
     * 级别
     */
    @TableField("level")
    private Integer level;

    /**
     * 末级标识
     */
    @TableField("end_level_flag")
    private Boolean endLevelFlag;

    /**
     * 状态
     */
    @TableField("status")
    private Boolean status;

    /**
     * 父节点id
     */
    @TableField("parent_id")
    private Long parentId;
}
