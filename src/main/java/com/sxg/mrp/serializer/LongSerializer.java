package com.sxg.mrp.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.sxg.mrp.config.JacksonConfig;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @author jisai
 * @date 2023/12/7 23:36
 */
@Component
public class LongSerializer extends JsonSerializer<Long> {

    @Resource
    private JacksonConfig jacksonConfig;

    @Override
    public void serialize(Long value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        if (value > Integer.MAX_VALUE) {
            gen.writeString(value.toString());
        } else {
            gen.writeNumber(value);
        }
    }

    @PostConstruct
    public void afterPropertiesSet() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(Long.class, this);
        jacksonConfig.registerModule(module);
    }
}
