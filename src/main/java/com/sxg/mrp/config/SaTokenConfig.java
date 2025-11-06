package com.sxg.mrp.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author: jisai
 * @date: 2025/5/20 14:45
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    private static final String[] urls = new String[]{
            "/doc.html", "/webjars/**", "**/*.css", "**/*.js", "/v3/api-docs/**",
            "/user/login", "/material/hello", "/user/addUser"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //自定义鉴权
        registry.addInterceptor(new SaInterceptor(handler -> StpUtil.checkLogin()))
                .addPathPatterns("/**")
                .excludePathPatterns(urls);
        //注解鉴权
        registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**");
    }
}
