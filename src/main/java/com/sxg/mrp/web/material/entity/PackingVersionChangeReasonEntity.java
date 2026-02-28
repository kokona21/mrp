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
     * 对应的变更类型
     * 1:套装号变更 2：包材主版本号变更 3：包材子版本号变更
     */
    @TableField("level")
    private Integer changeType;
}
