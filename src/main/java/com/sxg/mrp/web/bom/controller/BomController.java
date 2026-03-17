package com.sxg.mrp.web.bom.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.web.bom.form.*;
import com.sxg.mrp.web.bom.service.BomDetailService;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.*;
import com.sxg.mrp.web.material.form.KeywordQueryForm;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/7 8:58
 */
@RestController
@RequestMapping("/bom")
@Tag(name = "BOM相关接口", description = "BOM相关接口")
public class BomController {

    @Resource
    private BomService bomService;

    @Resource
    private BomDetailService bomDetailService;

    @GetMapping("/getBomDetail/{bomId}")
    @Operation(summary = "获取bom详情", description = "获取bom详情")
    public List<BomDetailVO> getBomDetail(@PathVariable @Schema(description = "bom主键id") Long bomId) {
        return bomDetailService.getBomDetail(bomId);
    }

    @GetMapping("/queryBomByPage")
    @Operation(summary = "分页查询BOM列表", description = "分页查询BOM列表")
    public PageResult<BomVO> queryBomByPage(@Valid @ParameterObject BomQueryForm queryForm) {
        return bomService.queryBomByPage(queryForm);
    }

    @GetMapping("/getHistoryBom/{bomId}")
    @Operation(summary = "获取历史版本BOM", description = "获取历史版本BOM")
    public List<HistoryBomVO> getHistoryBom(@PathVariable @Schema(description = "bomId") Long bomId) {
        return bomService.getHistoryBom(bomId);
    }

    @PostMapping("/addBomPreviewCheck")
    @Operation(summary = "添加BOM预检查", description = "添加BOM预检查")
    @OperateLock(dataId = "#previewForm.materialId", type = OperateLockType.BOM_ADD, stepName = "添加BOM预检查", startStep = true)
    public void addBomPreviewCheck(@Valid @RequestBody BomAddBomPreviewForm previewForm) {
        bomService.addBomPreviewCheck(previewForm);
    }

    @PostMapping("/addBomFirstStep")
    @Operation(summary = "添加BOM第一步", description = "添加BOM第一步")
    @OperateLock(dataId = "#stepForm.materialId", type = OperateLockType.BOM_ADD, stepName = "添加BOM第一步")
    public List<BomCalculateResultVO> addBomFirstStep(@Valid @RequestBody BomAddFirstStepForm stepForm) {
        return bomService.addBomFirstStep(stepForm);
    }

    @PostMapping("/addBom")
    @Operation(summary = "添加BOM", description = "添加BOM")
    @OperateLock(dataId = "#addForm.materialId", type = OperateLockType.BOM_ADD, stepName = "添加BOM", finalStep = true)
    public void addBom(@Valid @RequestBody BomAddForm addForm) {
        bomService.addBom(addForm);
    }

    @PostMapping("/checkBomUpgrade")
    @Operation(summary = "检查BOM升级(第一步)", description = "检查BOM升级 第一步")
    @OperateLock(dataId = "#upgradeForm.bomId", type = OperateLockType.BOM_UPGRADE, stepName = "检查BOM升级")
    public BomForUpgradeVO checkBomUpgrade(@Valid @RequestBody BomUpgradeForm upgradeForm) {
        return bomService.checkBomUpgrade(upgradeForm);
    }

    @PostMapping("/checkBomDetailForUpgrade")
    @Operation(summary = "获取BOM详情升级(第二步)", description = "获取BOM详情升级(第二步)")
    @OperateLock(dataId = "#upgradeForm.bomId", type = OperateLockType.BOM_UPGRADE, stepName = "获取BOM详情升级")
    public List<BomDetailForUpgradeVO> checkBomDetailForUpgrade(@Valid @RequestBody BomUpgradeForm upgradeForm) {
        return bomDetailService.checkBomDetailForUpgrade(upgradeForm);
    }

    @PostMapping("/calculateBomForUpgrade")
    @Operation(summary = "计算BOM升级组合(第三步)", description = "计算BOM升级组合(第三步)")
    @OperateLock(dataId = "#calculateForm.bomId", type = OperateLockType.BOM_UPGRADE, stepName = "计算BOM升级组合")
    public List<BomCalculateResultVO> calculateBomForUpgrade(@Valid @RequestBody BomUpgradeCalculateForm calculateForm) {
        return bomService.calculateBomForUpgrade(calculateForm);
    }

    @PostMapping("/saveBomUpgrade")
    @Operation(summary = "保存BOM升级", description = "保存BOM升级")
    @OperateLock(dataId = "#saveForm.bomId", type = OperateLockType.BOM_UPGRADE, stepName = "保存BOM升级", finalStep = true)
    public void saveBomUpgrade(@Valid @RequestBody BomSaveForm saveForm) {
        bomService.saveBomUpgrade(saveForm);
    }

    @GetMapping("/getBomMaterial")
    @Operation(summary = "获取BOM物料", description = "获取BOM物料")
    public PageResult<MaterialSimpleVO> getBomMaterial(@Valid @ParameterObject KeywordQueryForm queryForm) {
        return bomService.getBomMaterial(queryForm);
    }
}
