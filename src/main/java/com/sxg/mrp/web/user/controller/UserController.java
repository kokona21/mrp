package com.sxg.mrp.web.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.user.vo.UserInfoVO;
import com.sxg.mrp.web.user.form.LoginForm;
import com.sxg.mrp.web.user.form.UserAddForm;
import com.sxg.mrp.web.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: jisai
 * @date: 2025/7/8 17:16
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Tag(name = "用户接口", description = "用户相关操作接口")
public class UserController {

    //@Resource
    //private HrmResourceService hrmResourceService;
    //
    //@Resource
    //private AesIvHelper aesIvHelper;
    //
    //@PostMapping("/login")
    //@Operation(summary = "oa用户登录", description = "oa用户登录")
    //public void login(@Valid @RequestBody LoginForm loginForm) {
    //    String username = loginForm.getUsername();
    //    String decodeUserName = aesIvHelper.decode(username);
    //    String password = aesIvHelper.decode(loginForm.getPassword());
    //    this.hrmResourceService.login(decodeUserName, password);
    //    log.info("用户登录，用户名: {}", decodeUserName);
    //}

    @Resource
    private UserService userService;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录")
    public UserInfoVO login(@Valid @RequestBody LoginForm loginForm) {
        return userService.login(loginForm.getUsername(), loginForm.getPassword());
    }

    @PostMapping("/addUser")
    @Operation(summary = "添加用户", description = "添加用户")
    public void addUser(@Valid @RequestBody UserAddForm userAddForm) {
        String password = userAddForm.getPassword();
        String rePassword = userAddForm.getRePassword();
        if (!StringUtils.equals(password, rePassword)) {
            throw new CommonException("两次输入的密码不一致");
        }
        userService.addUser(userAddForm.getUsername(), password);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出")
    public void logout() {
        StpUtil.logout();
    }


}
