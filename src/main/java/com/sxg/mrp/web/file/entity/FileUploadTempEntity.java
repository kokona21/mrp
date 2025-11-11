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
@TableName("file_upload_temp")
@EqualsAndHashCode(callSuper = true)
public class FileUploadTempEntity extends BaseEntity {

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
}
