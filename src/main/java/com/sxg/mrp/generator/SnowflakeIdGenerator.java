package com.sxg.mrp.generator;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.sxg.leaf.snowflake.SnowflakeService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author: jisai
 * @date: 2025/3/6 11:19
 */
@Slf4j
@Component
public class SnowflakeIdGenerator implements IdentifierGenerator {

    @Resource
    private SnowflakeService snowflakeService;

    @Override
    public Number nextId(Object entity) {
        return snowflakeService.getId();
    }

    @PostConstruct
    public void init() {
        log.info("snowflakeIdGenerator init success");
    }
}
