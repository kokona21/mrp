package com.sxg.mrp.web.material.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: jisai
 * @date: 2025/10/21 16:05
 */
@Slf4j
@RestController
@RequestMapping("/material")
public class MaterialController {

    @GetMapping("/hello")
    public void hello() {
        log.info("Hello from MaterialController");
    }
}
