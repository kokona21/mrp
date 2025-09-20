package com.sxg.mrp.web.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 授权实体类
 * 只有在该表中存在的用户才能登录和操作系统
 * @author: jisai
 * @date: 2025/9/20 10:33
 */
@Data
@TableName("auth")
@EqualsAndHashCode(callSuper = true)
public class AuthEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 2247657226808155477L;

    @TableField("user_id")
    private Long userId;

    @TableField("user_name")
    private String userName;

    @TableField("work_code")
    private String workCode;

    /**
     * 用户标识
     * 超级用户 0 - 管理员 1 - 普通用户 2
     * 超级用户可以管理所有
     * 管理员可以维护自己和普通用户并增加普通用户
     * 普通用户只能操作业务数据
     */
    @TableField("user_flag")
    private Integer userFlag;
}
