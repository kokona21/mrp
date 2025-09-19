package com.sxg.mrp.config;

import com.sxg.mrp.helper.GatewayHelper;
import jakarta.annotation.Resource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: jisai
 * @date: 2025/5/21 14:14
 */
@Configuration
@EnableConfigurationProperties(GatewayProperties.class)
public class GatewayConfig {

    @Resource
    private GatewayProperties gatewayProperties;

    @Bean
    public GatewayHelper gatewayAuthHelper() {
        return new GatewayHelper(gatewayProperties.getName(), gatewayProperties.getSecret(), gatewayProperties.getApiKey(), gatewayProperties.getAddress());
    }
}
