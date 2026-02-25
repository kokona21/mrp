package com.sxg.mrp.web.file.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 上传会话实体类
 * @author: jisai
 * @date: 2025/11/11 17:16
 */
@Data
@TableName("file_session")
@EqualsAndHashCode(callSuper = true)
public class FileSessionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1963638211299447612L;

    /**
     * 业务类型
     */
    @TableField("biz_type")
    private Integer bizType;

    /**
     * 业务ID
     */
    @TableField("biz_id")
    private Long bizId;

    /**
     * 会话类型 1:新增 2:编辑
     */
    @TableField("session_type")
    private Integer sessionType;

    /**
     * 最大文件数
     */
    @TableField("max_files")
    private Integer maxFiles;

    /**
     * 已上传文件数
     */
    @TableField("uploaded_count")
    private Integer uploadedCount;

    /**
     * 状态 0:进行中 1:完成 2:已使用（标记该session已废弃,不能继续上传文件）
     */
    @TableField("status")
    private Integer status;
}
