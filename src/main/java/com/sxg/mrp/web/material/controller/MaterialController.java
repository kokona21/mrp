package com.sxg.mrp.web.material.controller;

import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.service.MaterialTypeService;
import com.sxg.mrp.web.material.service.StorageOrgService;
import com.sxg.mrp.web.material.service.WarehouseService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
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

    @Resource
    private WarehouseService warehouseService;

    @Resource
    private MaterialTypeService materialTypeService;

    @Resource
    private MaterialService materialService;

    @Resource
    private StorageOrgService storageOrgService;

    @PostMapping("/hello")
    public void hello() {
        //warehouseService.syncFromGS();
        //materialTypeService.syncFromGS();
        //materialService.syncFromGS();
        storageOrgService.syncFromGS();
    }
}
