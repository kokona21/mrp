package com.sxg.mrp.web.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/11/6 9:03
 */
@Data
@TableName("sys_user")
@EqualsAndHashCode(callSuper = true)
public class UserEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -4085124992064818363L;

    @TableField("user_name")
    private String username;

    @TableField("password")
    private String password;


}
