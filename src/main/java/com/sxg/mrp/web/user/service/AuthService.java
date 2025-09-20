package com.sxg.mrp.web.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.user.entity.AuthEntity;

/**
 * @author: jisai
 * @date: 2025/9/20 10:51
 */
public interface AuthService extends IService<AuthEntity> {

    /**
     * 认证授权访问 sa-token 专用
     * @param handler sa-token 处理器
     */
    void authenticate(Object handler);

    /**
     * 认证授权访问
     * @param userId 用户ID
     */
    void authenticate(Long userId);

    /**
     * 认证授权访问
     * @param userName 用户名
     */
    void  authenticate(String userName);
}
