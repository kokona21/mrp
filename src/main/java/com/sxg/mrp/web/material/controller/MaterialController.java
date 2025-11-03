package com.sxg.mrp.web.material.controller;

import com.sxg.mrp.web.material.service.*;
import io.swagger.v3.oas.annotations.Operation;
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

    @Resource
    private MaterialStorageService materialStorageService;

    @PostMapping("/hello")
    public void hello() {
        //warehouseService.syncFromGS();
        //materialTypeService.syncFromGS();
        //materialService.syncFromGS();
        //storageOrgService.syncFromGS();
        materialStorageService.syncFromWms();
    }

    @Operation(summary = "包材版本变更")
    @PostMapping("/changePackingMaterial")
    public void changePackingMaterial() {

    }


}
