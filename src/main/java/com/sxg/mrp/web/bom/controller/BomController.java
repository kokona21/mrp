package com.sxg.mrp.web.bom.controller;

import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.aop.annotation.OperateLock;
import com.sxg.mrp.web.bom.form.BomQueryForm;
import com.sxg.mrp.web.bom.service.BomDetailService;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.BomDetailVO;
import com.sxg.mrp.web.bom.vo.BomVO;
import com.sxg.mrp.web.bom.vo.HistoryBomVO;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewVO;
import com.sxg.mrp.web.material.enums.PackingChangeType;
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

    @GetMapping("/previewChange")
    @Operation(summary = "预览包材版本变更引起BOM更新", description = "预览包材版本变更引起BOM更新")
    @OperateLock(dataId = "#packingVersionId", businessName = "packingVersionAndBomChange", stepName = "预览包材版本变更引起BOM更新")
    public PackingVersionChangeBomPreviewVO previewChange(@RequestParam("packingVersionId") @Schema(description = "包材版本id") Long packingVersionId, @RequestParam("changeType") @Schema(description = "变更类型") Integer changeType) {
        if (packingVersionId == null || changeType == null) {
            throw new CommonException("参数不能为空");
        }
        if (!PackingChangeType.validateCode(changeType)) {
            throw new CommonException("包材变更类型不合法");
        }
        return bomService.previewChange(packingVersionId, changeType);
    }

    @GetMapping("/getBomDetail/{bomId}")
    @Operation(summary = "获取bom详情", description = "获取bom详情")
    public List<BomDetailVO> getBomDetail(@PathVariable("bomId") @Schema(description = "bom主键id") Long bomId) {
        return bomDetailService.getBomDetail(bomId);
    }

    @GetMapping("/queryBomByPage")
    @Operation(summary = "分页查询BOM列表", description = "分页查询BOM列表")
    public PageResult<BomVO> queryBomByPage(@Valid @ParameterObject BomQueryForm queryForm) {
        return bomService.queryBomByPage(queryForm);
    }

    @GetMapping("/getHistoryBom/{bomId}")
    @Operation(summary = "获取历史版本BOM", description = "获取历史版本BOM")
    public List<HistoryBomVO> getHistoryBom(@PathVariable("bomId") @Schema(description = "bomId") Long bomId) {
        return bomService.getHistoryBom(bomId);
    }

}
