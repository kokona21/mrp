package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/10/21 15:01
 */
@Data
@TableName("warehouse")
@EqualsAndHashCode(callSuper = true)
public class WarehouseEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1533589851962903658L;

    /**
     * 仓库名称
     */
    @TableField("name")
    private String name;

    /**
     * 仓库编码
     */
    @TableField("code")
    private String code;


}
