package com.sxg.mrp.web.material.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.form.MaterialPageForm;
import com.sxg.mrp.web.material.form.PackingMaterialForm;
import com.sxg.mrp.web.material.service.*;
import com.sxg.mrp.web.material.vo.InvolveBomAndProductVO;
import com.sxg.mrp.web.material.vo.MaterialVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/21 16:05
 */
@Slf4j
@RestController
@RequestMapping("/material")
@Tag(name = "物料接口", description = "物料接口，包含包材，产成品，基础物料等相关接口")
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

    @Resource
    private PackingMaterialService packingMaterialService;

    @PostMapping("/hello")
    public void hello() {
        warehouseService.syncFromGS();
        materialTypeService.syncFromGS();
        materialService.syncFromGS();
        storageOrgService.syncFromGS();
        materialStorageService.syncFromWms();
    }

    @Operation(summary = "包材版本变更")
    @PostMapping("/changePackingMaterial")
    public void changePackingMaterial(@Valid @RequestBody PackingMaterialForm packingMaterialForm) {
        packingMaterialService.changePackingMaterialVersion(packingMaterialForm);
    }

    @GetMapping("/checkInvolveBomAndProduct/{packingMaterialId}")
    @Operation(summary = "检查包材版本变更所涉及的BOM和产品", description = "检查包材版本变更所涉及的BOM和产品列表")
    public List<InvolveBomAndProductVO> checkInvolveBomAndProduct(@PathVariable("packingMaterialId") @Schema(description = "包材版本id") Long packingMaterialId) {
        log.info("checkInvolveBomAndProduct packingMaterialId: {}", packingMaterialId);
        return null;
    }

    @GetMapping("/getMaterialBasicInfoPage")
    @Operation(summary = "获取物料基础信息分页列表", description = "获取物料基础信息分页列表")
    public PageResult<MaterialVO> getMaterialBasicInfoPage(@ParameterObject @Valid MaterialPageForm materialPageForm) {
        return materialService.getMaterialBasicInfoPage(materialPageForm);
    }




}
