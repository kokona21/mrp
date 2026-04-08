package com.sxg.mrp.context;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 用户上下文
 * @author: jisai
 * @date: 2025/11/12 9:51
 */
public class UserContext {

    /**
     * 获取当前用户id
     * @return 用户id
     */
    public static Long getUserId() {
        try {
            return StpUtil.getLoginId(-1L);
        } catch (Exception e) {
            return -1L;
        }
    }
}
