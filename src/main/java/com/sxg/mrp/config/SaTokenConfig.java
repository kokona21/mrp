package com.sxg.mrp.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import com.sxg.mrp.web.user.service.AuthService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author: jisai
 * @date: 2025/5/20 14:45
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Resource
    private AuthService authService;

    private static final String[] urls = new String[]{
            "/doc.html", "/webjars/**", "**/*.css", "**/*.js", "/v3/api-docs/**",
            "/user/login", "/material/hello"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //自定义鉴权
        registry.addInterceptor(new SaInterceptor(handler -> authService.authenticate(handler))).addPathPatterns("/**").excludePathPatterns(urls);
        //注解鉴权
        registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**");
    }
}
