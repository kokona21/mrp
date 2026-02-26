package com.sxg.mrp.web.file.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2025/11/12 9:20
 */
@Getter
public enum FileSessionStatus {

    /**
     * 上传中
     * 标记该上传会话对应的文件正在上传中
     */
    UPLOADING(0, "上传中"),

    /**
     * 上传完成
     * 标记该上传会话对应的文件上传完成
     */
    UPLOADED(1, "上传完成"),

    /**
     * 已使用
     * 标记该上传会话对应的文件已被使用，防止重复使用
     */
    USED(2, "已使用"),

    /**
     * 已取消（已废弃）
     */
    CANCELLED(-1, "已取消"),
    ;

    private final Integer status;

    private final String desc;

    FileSessionStatus(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }
}
