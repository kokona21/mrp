package com.sxg.mrp.web.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.user.vo.UserInfoVO;
import com.sxg.mrp.web.user.entity.UserEntity;
import com.sxg.mrp.web.user.mapper.UserMapper;
import com.sxg.mrp.web.user.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/11/6 9:06
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserEntity> implements UserService {

    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 登录
     * @param username 用户名
     * @param password 密码
     */
    @Override
    public UserInfoVO login(String username, String password) {
        UserEntity userEntity = this.lambdaQuery().eq(UserEntity::getUsername, username).last("limit 1").one();
        if (userEntity == null) {
            throw new CommonException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(password, userEntity.getPassword())) {
            throw new CommonException("用户名或密码错误");
        }
        StpUtil.login(userEntity.getId());
        log.info("用户登录，用户名: {}", username);
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(userEntity.getId());
        userInfoVO.setUsername(userEntity.getUsername());
        StpUtil.getSession().set("userInfo", userInfoVO);
        return userInfoVO;
    }

    /**
     * 添加用户
     * @param username 用户名
     * @param password 密码
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void addUser(String username, String password) {
        boolean exists = this.lambdaQuery().eq(UserEntity::getUsername, username).last("limit 1").exists();
        if (exists) {
            throw new CommonException("用户名已存在");
        }
        UserEntity userEntity = new UserEntity();
        userEntity.setUsername(username);
        if (StringUtils.isNotBlank(password)) {
            userEntity.setPassword(passwordEncoder.encode(password));
        } else {
            userEntity.setPassword(passwordEncoder.encode("123456"));
        }
        this.save(userEntity);
    }

    /**
     * 根据用户ids获取用户id和用户名的map
     * @param userIds 用户ids
     * @return 用户id和用户名的map
     */
    @Override
    public Map<Long, String> getUserIdNameMapByIds(Collection<Long> userIds) {
        LambdaQueryWrapper<UserEntity> queryWrapper = Wrappers.lambdaQuery(UserEntity.class);
        queryWrapper.select(UserEntity::getId, UserEntity::getUsername);
        queryWrapper.in(UserEntity::getId, userIds);
        List<UserEntity> userList = this.list(queryWrapper);
        return userList.stream().filter(e -> e != null && e.getId() != null && e.getUsername() != null).collect(Collectors.toMap(UserEntity::getId, UserEntity::getUsername, (v1, v2) -> v2));
    }
}
