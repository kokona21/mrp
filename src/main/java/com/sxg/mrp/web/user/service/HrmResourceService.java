package com.sxg.mrp.web.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.user.entity.HrmResourceEntity;

import java.util.Collection;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/7/8 16:59
 */
public interface HrmResourceService extends IService<HrmResourceEntity> {

    /**
     * 登录
     * @param userName 用户名
     * @param password 密码
     */
    void login(String userName, String password);

    /**
     * 获取用户名称映射
     * @param userIds 用户ID集合
     * @return 用户ID到名称的映射
     */
    Map<Long, String> getUserNameMapByIds(Collection<Long> userIds);
}
