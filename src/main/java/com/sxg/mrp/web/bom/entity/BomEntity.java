package com.sxg.mrp.web.bom.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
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
     * bom 编码
     */
    @TableField("code")
    private String code;

    /**
     * bom 类别
     */
    @TableField("type")
    private Long type;

    /**
     * bom 版本
     */
    @TableField("bom_version")
    private Long bomVersion;

    /**
     * bom 描述
     */
    @TableField("description")
    private String description;


}
