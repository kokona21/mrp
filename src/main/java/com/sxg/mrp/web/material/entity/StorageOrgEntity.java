package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 库存组织表
 * @author: jisai
 * @date: 2025/10/25 16:23
 */
@Data
@TableName("storage_org")
@EqualsAndHashCode(callSuper = true)
public class StorageOrgEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -1562940277027756016L;

    /**
     * 库存组织编码
     */
    @TableField("code")
    private String code;

    /**
     * 库存组织名称
     */
    @TableField("name")
    private String name;

}
