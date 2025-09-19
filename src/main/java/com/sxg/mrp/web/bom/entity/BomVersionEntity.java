package com.sxg.mrp.web.bom.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/9/19 15:35
 */
@Data
@TableName("bom_version")
@EqualsAndHashCode(callSuper = true)
public class BomVersionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 4331707137524530389L;

    /**
     * bom id
     */
    @TableField("bom_id")
    private Long bomId;

    /**
     * version
     */
    @TableField("bom_version")
    private String bomVersion;

    /**
     * description
     */
    @TableField("description")
    private String description;


}
