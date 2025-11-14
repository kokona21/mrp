package com.sxg.mrp.web.material.controller;

import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.service.PackingVersionChangeReasonService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.material.vo.PackingVersionChangeReasonVO;
import com.sxg.mrp.web.material.vo.PackingVersionDetailVO;
import com.sxg.mrp.web.material.vo.PackingVersionPreviewChangeVO;
import com.sxg.mrp.web.material.vo.PackingVersionResultVO;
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
 * @date: 2025/11/6 14:25
 */
@RestController
@RequestMapping("/packingVersion")
@Tag(name = "包材版本相关接口", description = "包材版本相关接口")
public class PackingVersionController {

    @Resource
    private PackingVersionService packingVersionService;

    @Resource
    private PackingVersionChangeReasonService packingVersionChangeReasonService;

    @Operation(summary = "预览包材版本变更")
    @GetMapping("/previewPackingVersionChange")
    @OperateLock(dataId = "#packingVersionChangePreviewForm.packingVersionId", businessName = "packingVersionAndBomChange", stepName = "预览包材版本变更", startStep = true)
    public PackingVersionPreviewChangeVO previewPackingVersionChange(@Valid @ParameterObject PackingVersionChangePreviewForm packingVersionChangePreviewForm) {
        return packingVersionService.previewPackingVersionChange(packingVersionChangePreviewForm);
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

    @GetMapping("/getLevelOneChangeReason")
    @Operation(summary = "获取一级变更原因列表", description = "获取一级变更原因列表")
    public List<PackingVersionChangeReasonVO> getLevelOneChangeReason() {
        return packingVersionChangeReasonService.getLevelOneChangeReason();
    }

    @GetMapping("/getChangeReasonByParentId")
    @Operation(summary = "根据父级ID获取变更原因列表", description = "根据父级ID获取变更原因列表")
    public List<PackingVersionChangeReasonVO> getChangeReasonByParentId(@RequestParam("parentId") @Schema(description = "父级id") Long parentId) {
        return packingVersionChangeReasonService.getByParentId(parentId);
    }

    @GetMapping("/validatePackingVersionAvailable/{packingMaterialId}")
    @Operation(summary = "验证包材版本是否可用", description = "验证包材版本是否可用")
    public void validatePackingVersionAvailable(@PathVariable("packingMaterialId") @Schema(description = "包材物料id") Long packingMaterialId, @RequestParam("setNumber") @Schema(description = "套装号") Integer setNumber, @RequestParam("mainVersion") @Schema(description = "主版本号") Integer mainVersion, @RequestParam("subVersion") @Schema(description = "子版本号") Integer subVersion) {
        if (packingMaterialId == null || setNumber == null || mainVersion == null || subVersion == null) {
            throw new CommonException("参数不能为空");
        }
        packingVersionService.validatePackingVersionAvailable(packingMaterialId, setNumber, mainVersion, subVersion);
    }

    @PostMapping("/savePackingVersionChange")
    @Operation(summary = "保存包材版本变更", description = "保存包材版本变更")
    @OperateLock(dataId = "#changeForm.packingVersionId", businessName = "packingVersionAndBomChange", stepName = "保存包材版本变更", finalStep = true)
    public void savePackingVersionChange(@Valid @RequestBody PackingVersionChangeForm changeForm) {
        packingVersionService.savePackingVersionChange(changeForm);
    }

    @GetMapping("/getPackingVersionDetail/{packingVersionId}")
    @Operation(summary = "获取包材版本详情", description = "获取包材版本详情")
    public PackingVersionDetailVO getPackingVersionDetail(@PathVariable("packingVersionId") @Schema(description = "包材版本ID") Long packingVersionId) {
        return packingVersionService.getPackingVersionDetail(packingVersionId);
    }

    @PostMapping("/deletePackingVersionFile/{packingVersionId}/{fileId}")
    @Operation(summary = "删除包材版本文件", description = "删除包材版本文件")
    public void deletePackingVersionFile(@PathVariable("packingVersionId") @Schema(description = "包材版本id") Long packingVersionId, @PathVariable("fileId") @Schema(description = "文件id") Long fileId) {
        if (packingVersionId == null || fileId == null) {
            throw new CommonException("参数不能为空");
        }
        packingVersionService.deletePackingVersionFile(packingVersionId, fileId);
    }


}
