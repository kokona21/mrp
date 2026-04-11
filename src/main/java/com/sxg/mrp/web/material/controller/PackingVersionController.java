package com.sxg.mrp.web.material.controller;

import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.web.material.enums.PackingChangeType;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.service.PackingVersionChangeReasonService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.material.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/6 14:25
 */
@Slf4j
@RestController
@RequestMapping("/packingVersion")
@Tag(name = "包材版本相关接口", description = "包材版本相关接口")
public class PackingVersionController {

    @Resource
    private PackingVersionService packingVersionService;

    @Resource
    private PackingVersionChangeReasonService packingVersionChangeReasonService;

    @Operation(summary = "预览包材版本变更(包材版本变更第一步)")
    @PostMapping("/previewPackingVersionChange")
    @OperateLock(dataId = "#packingVersionChangePreviewForm.packingVersionId", type = OperateLockType.PACKING_OPERATE, stepName = "预览包材版本变更", startStep = true)
    public PackingVersionPreviewChangeVO previewPackingVersionChange(@Valid @RequestBody PackingVersionChangePreviewForm packingVersionChangePreviewForm) {
        return packingVersionService.previewPackingVersionChange(packingVersionChangePreviewForm);
    }

    @Operation(summary = "预览包材版本变更涉及到的BOM和产品(包材版本变更第二步)")
    @PostMapping("/previewPackingVersionChangeInvolveBomAndProduct")
    @OperateLock(dataId = "#packingVersionChangePreviewForm.packingVersionId", type = OperateLockType.PACKING_OPERATE, stepName = "预览包材版本变更涉及到的BOM和产品")
    public InvolveVO previewPackingVersionChangeInvolveBomAndProduct(@Valid @RequestBody PackingVersionChangePreviewForm packingVersionChangePreviewForm) {
        return packingVersionService.previewPackingVersionChangeInvolveBomAndProduct(packingVersionChangePreviewForm);
    }

    @PostMapping("/savePackingVersionChange")
    @Operation(summary = "保存包材版本变更", description = "保存包材版本变更")
    @OperateLock(dataId = "#changeForm.packingVersionId", type = OperateLockType.PACKING_OPERATE, stepName = "保存包材版本变更", finalStep = true)
    public void savePackingVersionChange(@Valid @RequestBody PackingVersionChangeForm changeForm) {
        packingVersionService.savePackingVersionChange(changeForm);
    }

    @GetMapping("/getPackingVersionByPage")
    @Operation(summary = "分页获取包材版本列表", description = "分页获取包材版本列表")
    public PageResult<PackingVersionResultVO> getPackingVersionByPage(@ParameterObject @Valid PackingVersionQueryForm queryForm) {
        return packingVersionService.getPackingVersionByPage(queryForm);
    }

    @PostMapping("/addPackingVersion")
    @Operation(summary = "新增包材版本号", description = "新增包材版本号")
    public void addPackingVersion(@Valid @RequestBody PackingVersionAddForm addForm) {
        packingVersionService.addPackingVersion(addForm);
    }

    @PostMapping("/updatePackingVersion")
    @Operation(summary = "更新包材版本号", description = "更新包材版本号")
    public void updatePackingVersion(@Valid @RequestBody PackingVersionUpdateForm updateForm) {
        packingVersionService.updatePackingVersion(updateForm);
    }

    @GetMapping("/validatePackingVersionAvailable/{packingMaterialId}")
    @Operation(summary = "验证包材版本是否可用", description = "验证包材版本是否可用")
    public void validatePackingVersionAvailable(@PathVariable @Schema(description = "包材物料id") Long packingMaterialId, @RequestParam("kitNumber") @Schema(description = "套装号") Integer kitNumber, @RequestParam("mainVersion") @Schema(description = "主版本号") Integer mainVersion, @RequestParam("subVersion") @Schema(description = "子版本号") Integer subVersion) {
        if (packingMaterialId == null || kitNumber == null || mainVersion == null || subVersion == null) {
            throw new CommonException("参数不能为空");
        }
        packingVersionService.validatePackingVersionAvailable(packingMaterialId, kitNumber, mainVersion, subVersion);
    }

    @GetMapping("/getPackingVersionDetail/{packingVersionId}")
    @Operation(summary = "获取包材版本详情", description = "获取包材版本详情")
    public PackingVersionDetailVO getPackingVersionDetail(@PathVariable @Schema(description = "包材版本ID") Long packingVersionId) {
        return packingVersionService.getPackingVersionDetail(packingVersionId);
    }

    @GetMapping("/getChangeReasonByChangeType")
    @Operation(summary = "根据变更类型获取包材版本变更原因", description = "根据变更类型获取包材版本变更原因")
    public List<PackingVersionChangeReasonVO> getChangeReasonByChangeType(@Schema(description = "变更类型 1：套装号 2：主版本号 3：子版本号") @NotNull(message = "变更类型不能为空") @Min(value = 1, message = "变更类型不合法")  @Max(value = 3, message = "变更类型不合法") Integer changeType) {
        boolean isValidate = PackingChangeType.validateCode(changeType);
        if (!isValidate) {
            throw new CommonException("变更类型不合法");
        }
        return packingVersionChangeReasonService.getChangeReasonByChangeType(changeType);
    }

    @GetMapping("/getPackingMaterial")
    @Operation(summary = "分页获取包材物料列表", description = "分页获取包材物料列表")
    public PageResult<MaterialSimpleVO> getPackingMaterial(@Valid @ParameterObject MaterialUnionQueryForm queryForm) {
        return packingVersionService.getPackingMaterial(queryForm);
    }

    @GetMapping("/getPackingVersionForKit")
    @Operation(summary = "选择可混用的包材本本号(套装号)", description = "选择可混用的包材本本号(套装号)")
    public PageResult<PackingVersionSimpleVO> getPackingVersionForKit(@Valid @ParameterObject PackingVersionKitForm kitForm) {
        return packingVersionService.getPackingVersionForKit(kitForm);
    }

}
