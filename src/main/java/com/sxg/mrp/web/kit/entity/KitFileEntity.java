package com.sxg.mrp.web.kit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 套装号-文件关联实体类
 * @author: jisai
 * @date: 2026/2/3 13:23
 */
@Data
@TableName("kit_file")
@EqualsAndHashCode(callSuper = true)
public class KitFileEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 7631315151437696108L;

    @TableField("kit_id")
    private Long kitId;

    @TableField("file_id")
    private Long fileId;
}
