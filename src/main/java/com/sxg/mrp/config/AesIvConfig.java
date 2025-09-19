package com.sxg.mrp.config;

import com.sxg.mrp.helper.AesIvHelper;
import jakarta.annotation.Resource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: jisai
 * @date: 2025/5/20 9:06
 */
@Configuration
@EnableConfigurationProperties(AesIvConfigProperties.class)
public class AesIvConfig {

    @Resource
    private AesIvConfigProperties aesIvConfigProperties;

    @Bean
    public AesIvHelper aesIvHelper() {
        return new AesIvHelper(aesIvConfigProperties.getPwd(), aesIvConfigProperties.getIv());
    }
}
