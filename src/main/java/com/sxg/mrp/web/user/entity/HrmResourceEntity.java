package com.sxg.mrp.web.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/7/8 16:39
 */
@Data
@TableName("HrmResource")
public class HrmResourceEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 2493899964909683457L;

    @TableId("id")
    private Long id;

    @TableField("loginid")
    private String loginId;

    @TableField("lastName")
    private String lastName;

    @TableField("password")
    private String password;

    @TableField("workcode")
    private String workCode;

}
