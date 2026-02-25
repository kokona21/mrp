package com.sxg.mrp.web.file.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 文件上传临时表实体类
 * @author: jisai
 * @date: 2025/11/11 17:13
 */
@Data
@TableName("file_temp")
@EqualsAndHashCode(callSuper = true)
public class FileTempEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 6072149415895354684L;

    /**
     * 上传会话id
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 文件id
     */
    @TableField("file_id")
    private Long fileId;

    /**
     * 操作类型 0：原有文件 1：新增 2：删除
     * 主要用于编辑时文件上传/删除
     * 删除主要用于解绑原有文件
     */
    @TableField("operate_type")
    private Integer operateType;
}
