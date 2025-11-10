package com.sxg.mrp.web.material.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.web.material.form.MaterialPageForm;
import com.sxg.mrp.web.material.form.MaterialTypeQueryForm;
import com.sxg.mrp.web.material.form.ProductKeywordQueryForm;
import com.sxg.mrp.web.material.form.ProductQueryForm;
import com.sxg.mrp.web.material.service.*;
import com.sxg.mrp.web.material.vo.*;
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

    @PostMapping("/hello")
    public void hello() {
        warehouseService.syncFromGS();
        materialTypeService.syncFromGS();
        materialService.syncFromGS();
        storageOrgService.syncFromGS();
        materialStorageService.syncFromWms();
    }

    @OperateLock(dataId = "#id", businessName = "HELLO_LOCK", stepName = "开始")
    @GetMapping("/helloForLock/{id}")
    public void helloForLock(@PathVariable("id") Long id) {
        log.info("helloForLock start id: {}", id);
    }

    @OperateLock(dataId = "#id", businessName = "HELLO_LOCK", stepName = "中间")
    @GetMapping("/helloForLockStep/{id}")
    public void helloForLockStep(@PathVariable("id") Long id) {
        log.info("helloForLockStep start id: {}", id);
    }

    @OperateLock(dataId = "#id", businessName = "HELLO_LOCK", finalStep = true, stepName = "结束")
    @GetMapping("/helloForLockEnd/{id}")
    public void helloForLockEnd(@PathVariable("id") Long id) {
        log.info("helloForLockEnd end id: {}", id);
    }

    @GetMapping("/checkInvolveBomAndProduct/{packingMaterialId}")
    @Operation(summary = "检查包材版本变更所涉及的BOM和产品", description = "检查包材版本变更所涉及的BOM和产品列表")
    public List<InvolveBomAndProductVO> checkInvolveBomAndProduct(@PathVariable("packingMaterialId") @Schema(description = "包材版本id") Long packingMaterialId) {
        log.info("checkInvolveBomAndProduct packingMaterialId: {}", packingMaterialId);
        return null;
    }

    @GetMapping("/getMaterialBasicInfoPage")
    @Operation(summary = "获取物料基础信息分页列表", description = "获取物料基础信息分页列表（物料基础档案页面）")
    public PageResult<MaterialVO> getMaterialBasicInfoPage(@ParameterObject @Valid MaterialPageForm materialPageForm) {
        return materialService.getMaterialBasicInfoPage(materialPageForm);
    }

    @GetMapping("/getMaterialType")
    @Operation(summary = "获取物料类别列表", description = "获取物料类别（物料基础档案页面）")
    public List<MaterialTypeVO> getMaterialType(@ParameterObject @Valid MaterialTypeQueryForm materialTypeQueryForm) {
        return materialTypeService.getMaterialType(materialTypeQueryForm, null);
    }

    @GetMapping("/getProductType")
    @Operation(summary = "获取产成品类别列表", description = "获取产成品类别（产成品基础档案表页面）")
    public List<MaterialTypeVO> getProductType(@ParameterObject @Valid MaterialTypeQueryForm materialTypeQueryForm) {
        return materialTypeService.getMaterialType(materialTypeQueryForm, "06");
    }

    @GetMapping("/getMaterialProductPage")
    @Operation(summary = "获取产成品分页列表", description = "获取产成品分页列表（产成品基础档案页面）")
    public PageResult<MaterialProductVO> getMaterialProductPage(@ParameterObject @Valid ProductQueryForm queryForm) {
        return materialService.getMaterialProductPage(queryForm);
    }

    @GetMapping("/getProductMaterialPage")
    @Operation(summary = "分页搜索产成品", description = "分页搜索产成品（包材版本管理页面）")
    public PageResult<MaterialSimpleVO> getProductMaterialPage(@ParameterObject @Valid ProductKeywordQueryForm queryForm) {
        return materialService.getBasicTypeMaterialPage(queryForm, "06");
    }

    @GetMapping("/getPackingMaterialPage")
    @Operation(summary = "分页搜索包材", description = "分页搜索包材（新增包材版本弹窗）")
    public PageResult<MaterialSimpleVO> getPackingMaterialPage(@ParameterObject @Valid ProductKeywordQueryForm queryForm) {
        return materialService.getBasicTypeMaterialPage(queryForm, "04");
    }




}
