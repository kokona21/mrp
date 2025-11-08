package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 包材版本变更原因实体类
 * @author: jisai
 * @date: 2025/11/8 11:04
 */
@Data
@TableName("packing_version_change_reason")
@EqualsAndHashCode(callSuper = true)
public class PackingVersionChangeReasonEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -7944965848992629954L;

    /**
     * 变更原因名称
     */
    @TableField("name")
    private String name;

    /**
     * 变更原因等级 1：一级 2：二级 3：三级
     */
    @TableField("level")
    private Integer level;

    /**
     * 父级id
     */
    @TableField("parent_id")
    private Long parentId;
}
