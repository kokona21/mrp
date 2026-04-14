package com.sxg.mrp.web.kit.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.web.kit.form.*;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.vo.KitPackingDetailVO;
import com.sxg.mrp.web.kit.vo.KitResultVO;
import com.sxg.mrp.web.kit.vo.KitUpgradePreviewVO;
import com.sxg.mrp.web.kit.vo.KitVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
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
 * @date: 2026/2/3 13:46
 */
@Slf4j
@RestController
@RequestMapping("/kit")
@Tag(name = "套装号控制器", description = "套装号相关操作")
public class KitController {

    @Resource
    private KitService kitService;

    @Resource
    private KitDetailService kitDetailService;

    @PostMapping("/addKit")
    @Operation(summary = "添加套装号", description = "添加套装号")
    public void addKit(@RequestBody @Valid KitAddForm kitAddForm) {
        kitService.addKit(kitAddForm);
    }

    @GetMapping("/getKitByPage")
    @Operation(summary = "分页查询套装号", description = "分页查询套装号")
    public PageResult<KitResultVO> getKitByPage(@ParameterObject @Valid KitQueryForm queryForm) {
        return kitService.getKitByPage(queryForm);
    }

    @GetMapping("/getPackingDetailByKitId/{kitId}")
    @Operation(summary = "根据套装号id查询套装号可混用的包材版本详情", description = "根据套装号id查询套装号可混用的包材版本详情")
    public List<KitPackingDetailVO> getPackingDetailByKitId(@PathVariable @Schema(description = "套装号id") Long kitId) {
        return kitDetailService.getPackingDetailByKitId(kitId);
    }

    @PostMapping("/updateKitEnableDate")
    @Operation(summary = "更新套装号日期", description = "更新套装号日期")
    public void updateKitEnableDate(@Valid @RequestBody KitStatusForm statusForm) {
        kitService.updateKitDate(statusForm);
    }

    @PostMapping("/previewKitUpgrade/{kitId}")
    @Operation(summary = "套装号升级预览(第一步)", description = "套装号升级预览")
    @OperateLock(dataId = "#kitId", type = OperateLockType.KIT_OPERATE, stepName = "套装号升级预览", startStep = true)
    public KitUpgradePreviewVO previewKitUpgrade(@PathVariable @Schema(description = "套装号id") Long kitId) {
        return kitService.previewKitUpgrade(kitId);
    }

    @PostMapping("/getKitDetailForUpgrade/{kitId}")
    @Operation(summary = "根据套装号id查询套装号详情(第二步：更新用)", description = "根据套装号id查询套装号详情(更新用)")
    @OperateLock(dataId = "#kitId", type = OperateLockType.KIT_OPERATE, stepName = "根据套装号id查询套装号详情")
    public List<KitPackingDetailVO> getKitDetailForUpgrade(@PathVariable @Schema(description = "套装号id") Long kitId) {
        return kitDetailService.getPackingDetailByKitId(kitId);
    }

    @PostMapping("/upgradeKit")
    @Operation(summary = "升级套装号(第三步：保存)", description = "升级套装号(第三步：保存)")
    @OperateLock(dataId = "#upgradeForm.originId", type = OperateLockType.KIT_OPERATE, stepName = "升级套装号", finalStep = true)
    public void upgradeKit(@Valid @RequestBody KitUpgradeForm upgradeForm) {
        kitService.upgradeKit(upgradeForm);
    }

    @PostMapping("/deleteKit/{kitId}")
    @Operation(summary = "删除套装号", description = "删除套装号")
    public void deleteKit(@PathVariable @Schema(description = "套装号id") Long kitId) {
        kitService.deleteKit(kitId);
    }

    @PostMapping("/updateKit")
    @Operation(summary = "更新套装号", description = "更新套装号")
    public void updateKit(@Valid @RequestBody KitUpdateForm updateForm) {
        kitService.updateKit(updateForm);
    }

    @GetMapping("/getKitMaterial")
    @Operation(summary = "分页查询套装号物料", description = "分页查询套装号物料")
    public PageResult<MaterialSimpleVO> getKitMaterial(@Valid @ParameterObject MaterialUnionQueryForm queryForm) {
        return kitService.getKitMaterial(queryForm);
    }

    @GetMapping("/getKitById/{kitId}")
    @Operation(summary = "根据套装号id查询套装号详情", description = "根据套装号id查询套装号详情")
    public KitVO getById(@PathVariable @Schema(description = "套装号id") Long kitId) {
        return kitService.getKitVoByKitId(kitId);
    }
}
