package com.sxg.mrp.web.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.user.entity.HrmResourceEntity;
import com.sxg.mrp.web.user.mapper.HrmResourceMapper;
import com.sxg.mrp.web.user.service.HrmResourceService;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/7/8 17:00
 */
@Service
public class HrmResourceServiceImpl extends ServiceImpl<HrmResourceMapper, HrmResourceEntity> implements HrmResourceService {

    @Override
    public void login(String userName, String password) {
        LambdaQueryWrapper<HrmResourceEntity> queryWrapper = Wrappers.lambdaQuery(HrmResourceEntity.class);
        queryWrapper.eq(HrmResourceEntity::getLoginId, userName);
        HrmResourceEntity hrmResourceEntity = this.getOne(queryWrapper, false);
        if (hrmResourceEntity == null) {
            throw new CommonException("用户名或密码错误");
        }
        String md5Hex = DigestUtils.md5Hex(password);
        if (!StringUtils.equals(hrmResourceEntity.getPassword(), password) && !StringUtils.equalsIgnoreCase(hrmResourceEntity.getPassword(), md5Hex)) {
            throw new CommonException("用户名或密码错误");
        }
        StpUtil.login(hrmResourceEntity.getId());
    }

    /**
     * 根据用户id集合获取用户id name映射
     * @param userIds 用户ID集合
     * @return 用户ID到名称的映射
     */
    @Override
    public Map<Long, String> getUserNameMapByIds(Collection<Long> userIds) {
        LambdaQueryWrapper<HrmResourceEntity> queryWrapper = Wrappers.lambdaQuery(HrmResourceEntity.class);
        queryWrapper.select(HrmResourceEntity::getId, HrmResourceEntity::getLastName);
        queryWrapper.in(HrmResourceEntity::getId, userIds);
        List<HrmResourceEntity> hrmResourceEntityList = this.list(queryWrapper);
        return hrmResourceEntityList.stream().collect(Collectors.toMap(HrmResourceEntity::getId, HrmResourceEntity::getLastName, (v1, v2) -> v1));
    }
}
