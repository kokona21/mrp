package com.sxg.mrp.web.kit.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.web.kit.form.KitQueryForm;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.vo.KitAddVO;
import com.sxg.mrp.web.kit.vo.KitDetailVO;
import com.sxg.mrp.web.kit.vo.KitResultVO;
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
    public void addKit(@RequestBody @Valid KitAddVO kitAddVO) {
        kitService.addKit(kitAddVO);
    }

    @GetMapping("/getKitByPage")
    @Operation(summary = "分页查询套装号", description = "分页查询套装号")
    public PageResult<KitResultVO> getKitByPage(@ParameterObject @Valid KitQueryForm queryForm) {
        return kitService.getKitByPage(queryForm);
    }

    @GetMapping("/getDetailByKitId/{kitId}")
    @Operation(summary = "根据套装号id查询套装号详情", description = "根据套装号id查询套装号详情")
    public List<KitDetailVO> getDetailByKitId(@PathVariable @Schema(description = "套装号id") Long kitId) {
        return kitDetailService.getDetailByKitId(kitId);
    }

    @PostMapping("/disableKit/{kitId}")
    @Operation(summary = "根据套装号id禁用套装号", description = "根据套装号id禁用套装号")
    public void disableKit(@PathVariable @Schema(description = "套装号id") Long kitId) {
        kitService.changeEnabledStatus(kitId, false);
    }

    @PostMapping("/enableKit/{kitId}")
    @Operation(summary = "根据套装号id启用套装号", description = "根据套装号id启用套装号")
    public void enableKit(@PathVariable @Schema(description = "套装号id") Long kitId) {
        kitService.changeEnabledStatus(kitId, true);
    }

}
