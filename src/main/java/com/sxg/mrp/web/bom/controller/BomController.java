package com.sxg.mrp.web.bom.controller;

import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewVO;
import com.sxg.mrp.web.material.enums.PackingChangeType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/previewChange")
    @Operation(summary = "预览包材版本变更引起BOM更新", description = "预览包材版本变更引起BOM更新")
    public PackingVersionChangeBomPreviewVO previewChange(@RequestParam("packingVersionId") @Schema(description = "包材版本id") Long packingVersionId, @RequestParam("changeType") @Schema(description = "变更类型") Integer changeType) {
        if (packingVersionId == null || changeType == null) {
            throw new CommonException("参数不能为空");
        }
        if (!PackingChangeType.validateCode(changeType)) {
            throw new CommonException("包材变更类型不合法");
        }
        return bomService.previewChange(packingVersionId, changeType);
    }

}
