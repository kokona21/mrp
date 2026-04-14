package com.sxg.mrp.web.material.controller;

import com.sxg.common.CursorResult;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.service.*;
import com.sxg.mrp.web.material.vo.*;
import io.swagger.v3.oas.annotations.Operation;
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
    public PageResult<MaterialSimpleVO> getProductMaterialPage(@ParameterObject @Valid KeywordQueryForm queryForm) {
        return materialService.getBasicTypeMaterialPage(queryForm, "06");
    }

    @GetMapping("/getPackingMaterialPage")
    @Operation(summary = "分页搜索包材", description = "分页搜索包材（新增包材版本弹窗）")
    public PageResult<MaterialSimpleVO> getPackingMaterialPage(@ParameterObject @Valid KeywordQueryForm queryForm) {
        return materialService.getBasicTypeMaterialPage(queryForm, "04");
    }

    @GetMapping("/getMaterialByCode")
    @Operation(summary = "通过编码查询物料", description = "通过编码查询物料")
    public CursorResult<MaterialSimpleVO> getMaterialByCode(@Valid @ParameterObject KeywordCursorForm cursorForm) {
        // todo 游标分页
        return materialService.getMaterialByCode(cursorForm);
    }

    @GetMapping("/getMaterialByName")
    @Operation(summary = "通过名称查询物料", description = "通过名称查询物料")
    public CursorResult<MaterialSimpleVO> getMaterialByName(@Valid @ParameterObject KeywordCursorForm cursorForm) {
        return materialService.getMaterialByName(cursorForm);
    }

    @GetMapping("/getMaterialBySpec")
    @Operation(summary = "通过规格查询物料", description = "通过规格查询物料")
    public CursorResult<MaterialSimpleVO> getMaterialBySpec(@Valid @ParameterObject KeywordCursorForm cursorForm) {
        return materialService.getMaterialBySpec(cursorForm);
    }

    @GetMapping("/getProductionByCode")
    @Operation(summary = "通过编码查询产成品", description = "通过编码查询产成品")
    public CursorResult<MaterialSimpleVO> getProductionByCode(@Valid @ParameterObject KeywordCursorForm cursorForm) {
        return materialService.getProductionByCode(cursorForm);
    }

    @GetMapping("/getProductionByName")
    @Operation(summary = "通过名称查询产成品", description = "通过名称查询产成品")
    public CursorResult<MaterialSimpleVO> getProductionByName(@Valid @ParameterObject KeywordCursorForm cursorForm) {
        return materialService.getProductionByName(cursorForm);
    }

    @GetMapping("/getProductionBySpec")
    @Operation(summary = "通过规格查询产成品", description = "通过规格查询产成品")
    public CursorResult<MaterialSimpleVO> getProductionBySpec(@Valid @ParameterObject KeywordCursorForm cursorForm) {
        return materialService.getProductionBySpec(cursorForm);
    }




}
