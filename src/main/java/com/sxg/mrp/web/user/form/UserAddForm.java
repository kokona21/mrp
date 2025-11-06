package com.sxg.mrp.web.user.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/6 9:14
 */
@Data
@Schema(name = "用户添加表单", description = "用户添加表单")
public class UserAddForm implements Serializable {

    @Serial
    private static final long serialVersionUID = -2543559013553687264L;

    @Schema(description = "用户名")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码")
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "确认密码")
    @NotBlank(message = "确认密码不能为空")
    private String rePassword;
}
