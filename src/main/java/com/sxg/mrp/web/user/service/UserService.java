package com.sxg.mrp.web.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.user.vo.UserInfoVO;
import com.sxg.mrp.web.user.entity.UserEntity;
import jakarta.validation.constraints.NotBlank;

import java.util.Collection;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/11/6 9:06
 */
public interface UserService extends IService<UserEntity> {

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

    /**
     * 根据用户ids获取用户名称
     * @param userIds 用户ids
     * @return 用户名称
     */
    Map<Long, String> getUserIdNameMapByIds(Collection<Long> userIds);
}
