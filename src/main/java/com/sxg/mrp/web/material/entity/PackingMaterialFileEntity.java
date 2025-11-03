package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/11/3 14:57
 */
@Data
@TableName("packing_material_file")
@EqualsAndHashCode(callSuper = true)
public class PackingMaterialFileEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1310515468857931931L;

    /**
     * 包材id
     */
    @TableField("packing_material_id")
    private Long packingMaterialId;

    /**
     * 文件名称
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 文件路径
     */
    @TableField("file_path")
    private String filePath;

}
