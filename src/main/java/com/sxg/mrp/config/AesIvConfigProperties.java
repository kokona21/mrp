package com.sxg.mrp.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author: jisai
 * @date: 2025/5/20 9:07
 */
@Data
@ConfigurationProperties(prefix = "aes")
public class AesIvConfigProperties {

    private String pwd;

    private String iv;

    @PostConstruct
    public void checkProperties() {
        if (StringUtils.isAnyBlank(pwd, iv)) {
            throw new IllegalArgumentException("aes 密码和初始向量不能为空");
        }
    }
}
