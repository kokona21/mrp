package com.sxg.mrp.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/3/15 16:08
 */
@Data
@ConfigurationProperties(prefix = "minio")
public class MinIoConfigProperties implements Serializable {

    @Serial
    private static final long serialVersionUID = -815723280411760260L;

    /**
     * minio 服务地址
     */
    private String endpoint;

    /**
     * minio access key
     */
    private String accessKey;

    /**
     * minio secret key
     */
    private String secretKey;

    /**
     * minio bucket name
     */
    private String bucketName;

    @PostConstruct
    public void checkProperties() {
        if (StringUtils.isAnyBlank(endpoint, accessKey, secretKey, bucketName)) {
            throw new IllegalArgumentException("minio 配置信息不完整");
        }
    }

}
