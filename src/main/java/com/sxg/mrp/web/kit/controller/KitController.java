package com.sxg.mrp.web.kit.controller;

import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.vo.KitAddVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: jisai
 * @date: 2026/2/3 13:46
 */
@Slf4j
@RestController
@RequestMapping("/kit")
@Tag(name = "套装号控制器", description = "套装号相关操作")
public class KitController {

    @Resource
    private KitService kitService;

    @PostMapping("/addKit")
    @Operation(summary = "添加套装号", description = "添加套装号")
    public void addKit(@RequestBody @Valid KitAddVO kitAddVO) {
        kitService.addKit(kitAddVO);
    }

}
