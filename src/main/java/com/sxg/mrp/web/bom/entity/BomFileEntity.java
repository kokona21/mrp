package com.sxg.mrp.web.bom.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2026/3/13 16:31
 */
@Data
@TableName("bom_file")
@EqualsAndHashCode(callSuper = true)
public class BomFileEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 278654053174020768L;

    /**
     * BOM ID
     */
    @TableField("bom_id")
    private Long bomId;

    /**
     * 文件 ID
     */
    @TableField("file_id")
    private Long fileId;
}
