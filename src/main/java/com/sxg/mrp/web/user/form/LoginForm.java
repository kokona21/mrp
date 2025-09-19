package com.sxg.mrp.web.user.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/5/20 9:38
 */
@Data
@Schema(name = "登录表单", description = "登录表单")
public class LoginForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 231328200454717826L;

    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码")
    private String password;
}
