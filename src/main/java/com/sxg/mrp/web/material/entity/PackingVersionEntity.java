package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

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
     * 包材版本名称
     */
    @TableField("packing_version_name")
    private String PackingVersionName;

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
     * 套装号
     */
    @TableField("set_number")
    private Integer setNumber;

    /**
     * 包材前缀版本号 批号，不管从哪里来，没有新增，一个物料对应多个。发生变更时，此批号不变
     */
    @TableField("prefix_version")
    private String prefixVersion;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;


}
