package com.sxg.mrp.web.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.sxg.common.exception.ForbiddenException;
import com.sxg.mrp.web.user.entity.AuthEntity;
import com.sxg.mrp.web.user.mapper.AuthMapper;
import com.sxg.mrp.web.user.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;

/**
 * @author: jisai
 * @date: 2025/9/20 10:52
 */
@Slf4j
@Service
public class AuthServiceImpl extends ServiceImpl<AuthMapper, AuthEntity> implements AuthService {

    private static final Cache<@NonNull Long, Boolean> userIdCache = Caffeine.newBuilder().expireAfterWrite(12, TimeUnit.HOURS).build();

    private static final Cache<@NonNull String, Boolean> userNameCache = Caffeine.newBuilder().expireAfterWrite(12, TimeUnit.HOURS).build();

    @EventListener(ApplicationReadyEvent.class)
    public void initCache() {
        List<AuthEntity> all = this.list();
        all.forEach(auth -> {
            userIdCache.put(auth.getUserId(), Boolean.TRUE);
            userNameCache.put(auth.getUserName(), Boolean.TRUE);
        });
    }

    @Override
    public void authenticate(Object handler) {
        StpUtil.checkLogin();
        Long userId = StpUtil.getLoginIdAsLong();
        this.authenticate(userId);
    }

    @Override
    public void authenticate(Long userId) {
        ConcurrentMap<Long, @NonNull Boolean> userIdCacheMap = userIdCache.asMap();
        if (!userIdCacheMap.containsKey(userId) || userIdCacheMap.get(userId) == null) {
            throw new ForbiddenException("用户未授权,不能访问该系统");
        }
    }

    @Override
    public void authenticate(String userName) {
        ConcurrentMap<String, @NonNull Boolean> userNameCacheMap = userNameCache.asMap();
        if (!userNameCacheMap.containsKey(userName) || userNameCacheMap.get(userName) == null) {
            throw new ForbiddenException("用户未授权,不能访问该系统");
        }
    }
}
