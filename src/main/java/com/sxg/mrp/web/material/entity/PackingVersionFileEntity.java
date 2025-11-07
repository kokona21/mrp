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
@TableName("packing_version_file")
@EqualsAndHashCode(callSuper = true)
public class PackingVersionFileEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1310515468857931931L;

    /**
     * 包材版本id
     */
    @TableField("packing_version_id")
    private Long packingVersionId;

    /**
     * 文件id
     */
    @TableField("file_id")
    private Long fileId;

}
