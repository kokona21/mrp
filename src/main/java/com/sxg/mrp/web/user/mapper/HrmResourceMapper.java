package com.sxg.mrp.web.user.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sxg.mrp.web.user.entity.HrmResourceEntity;

/**
 * @author: jisai
 * @date: 2025/7/8 16:55
 */
@DS("sqlserver")
public interface HrmResourceMapper extends BaseMapper<HrmResourceEntity> {
}
