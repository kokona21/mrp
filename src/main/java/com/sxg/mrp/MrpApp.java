package com.sxg.mrp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author: jisai
 * @date: 2025/9/17 16:49
 */
@SpringBootApplication
@MapperScan("com.sxg.mrp.**.mapper")
public class MrpApp {
    public static void main(String[] args) {
        SpringApplication.run(MrpApp.class, args);
    }
}
