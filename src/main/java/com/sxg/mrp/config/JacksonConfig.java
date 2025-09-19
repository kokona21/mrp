package com.sxg.mrp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;

/**
 * @author jisai
 * @date 2023/12/7 22:45
 */

@Configuration
public class JacksonConfig {

    @Resource
    private ObjectMapper objectMapper;

    public void registerModule(SimpleModule module) {
        objectMapper.registerModule(module);
    }
}
