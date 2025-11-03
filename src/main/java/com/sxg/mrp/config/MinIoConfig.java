package com.sxg.mrp.config;

import com.sxg.mrp.helper.MinIoHelper;
import io.minio.MinioClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: jisai
 * @date: 2025/3/15 16:09
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(MinIoConfigProperties.class)
public class MinIoConfig {

    @Resource
    private MinIoConfigProperties minIoConfigProperties;

    @Bean
    public MinIoHelper minIoHelper() {
        MinioClient minioClient = MinioClient.builder()
                .endpoint(minIoConfigProperties.getEndpoint())
                .credentials(minIoConfigProperties.getAccessKey(), minIoConfigProperties.getSecretKey())
                .build();
        log.info("minio client init success");
        return new MinIoHelper(minioClient, minIoConfigProperties.getBucketName());
    }
}
