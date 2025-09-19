package com.sxg.mrp.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author: jisai
 * @date: 2025/5/21 14:15
 */
@Data
@ConfigurationProperties(prefix = "gateway.auth")
public class GatewayProperties {

    /**
     * 网关用户名
     */
    private String name;

    /**
     * 网关密钥
     */
    private String secret;

    /**
     * 网关apiKey
     */
    private String apiKey;

    /**
     * 网关地址 协议 + 端口
     * 如：http://1.1.1.1:8080
     * 注意：协议和端口不能省略
     */
    private String address;

    @PostConstruct
    public void checkProperties() {
        if (StringUtils.isAnyBlank(name, secret, apiKey, address)) {
            throw new IllegalArgumentException("网关用户名、网关密钥和网关apiKey不能为空");
        }
    }
}
