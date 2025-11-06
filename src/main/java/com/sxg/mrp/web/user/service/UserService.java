package com.sxg.mrp.web.user.service;

import com.sxg.mrp.web.user.UserInfoVO;
import jakarta.validation.constraints.NotBlank;

/**
 * @author: jisai
 * @date: 2025/11/6 9:06
 */
public interface UserService {

    /**
     * 登录
     * @param username 用户名
     * @param password 密码
     */
    UserInfoVO login(@NotBlank(message = "用户名不能为空") String username, @NotBlank(message = "密码不能为空") String password);

    /**
     * 添加用户
     * @param username 用户名
     * @param password 密码
     */
    void addUser(@NotBlank(message = "用户名不能为空") String username, String password);
}
