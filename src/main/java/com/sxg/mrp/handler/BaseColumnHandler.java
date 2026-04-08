package com.sxg.mrp.handler;

import com.sxg.mrp.context.UserContext;
import com.sxg.mybatisplus.handler.BaseColumnMetaObjectHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * @author: jisai
 * @date: 2025/3/6 11:21
 */
@Component
public class BaseColumnHandler extends BaseColumnMetaObjectHandler {

    @Override
    public Long getCurrentUser() {
        return UserContext.getUserId();
    }

    @Override
    public LocalDateTime getCurrentTime() {
        return LocalDateTime.now(ZoneId.of("+8"));
    }
}
