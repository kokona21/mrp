package com.sxg.mrp.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * @author: jisai
 * @date: 2024/11/9 8:36
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "mrp后台", version = "1.0", description = "mrp后台API文档", contact = @Contact(name = "jisai"))
)
public class Knife4jConfig {
}
