package com.sxg.mrp.web.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/6 9:37
 */
@Data
@Schema(name = "用户信息VO", description = "用户信息VO")
public class UserInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -7466988954595751759L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;
}
