package com.sxg.mrp.web.kit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 套装号详情
 * @author: jisai
 * @date: 2026/2/3 13:22
 */
@Data
@TableName("kit_detail")
@EqualsAndHashCode(callSuper = true)
public class KitDetailEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 5836788898359177989L;

    /**
     * 套装号ID
     */
    @TableField("kit_id")
    private Long kitId;

    /**
     * 材料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 包材版本id
     */
    @TableField("packing_version_id")
    private Long packingVersionId;

}
