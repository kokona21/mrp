package com.sxg.mrp.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;

/**
 * @author: jisai
 * @date: 2025/3/11 9:06
 */
@Configuration
public class MybatisPlusInterceptorConfig {

    @Resource
    private MybatisPlusInterceptor mybatisPlusInterceptor;

    @PostConstruct
    public void mybatisPlusPagination() {
        mybatisPlusInterceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
    }
}
