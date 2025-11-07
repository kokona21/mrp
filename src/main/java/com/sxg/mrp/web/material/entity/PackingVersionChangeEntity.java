package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 包材版本变更实体类
 * @author: jisai
 * @date: 2025/11/7 10:02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("packing_material_change")
public class PackingVersionChangeEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 6802141573342862510L;

    /**
     * 包材变更前的版本id
     */
    @TableField("before_packing_material_id")
    private Long beforePackingMaterialId;

    /**
     * 包材变更后的版本id
     */
    @TableField("after_packing_material_id")
    private Long afterPackingMaterialId;

    /**
     * 变更类型 1:套装号变更 2：包材主版本号变更 3：包材子版本号变更
     */
    @TableField("change_type")
    private Integer changeType;

    /**
     * 变更原因 1:企业信息变更
     * todo 后续待黄明昆补充
     */
    @TableField("change_reason")
    private Integer changeReason;

    /**
     * 变更描述
     */
    @TableField("change_description")
    private String changeDescription;


}
