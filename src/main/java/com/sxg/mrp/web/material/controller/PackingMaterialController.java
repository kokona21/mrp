package com.sxg.mrp.web.material.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.form.PackingMaterialForm;
import com.sxg.mrp.web.material.form.PackingMaterialQueryForm;
import com.sxg.mrp.web.material.service.PackingMaterialService;
import com.sxg.mrp.web.material.vo.PackingMaterialResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

/**
 * @author: jisai
 * @date: 2025/11/6 14:25
 */
@RestController
@RequestMapping("/packingMaterial")
@Tag(name = "包材相关接口", description = "包材相关接口")
public class PackingMaterialController {

    @Resource
    private PackingMaterialService packingMaterialService;

    @Operation(summary = "包材版本变更")
    @PostMapping("/changePackingMaterial")
    public void changePackingMaterial(@Valid @RequestBody PackingMaterialForm packingMaterialForm) {
        packingMaterialService.changePackingMaterialVersion(packingMaterialForm);
    }

    @GetMapping("/getPackingMaterialByPage")
    @Operation(summary = "分页获取包材列表", description = "分页获取包材列表")
    public PageResult<PackingMaterialResultVO> getPackingMaterialByPage(@ParameterObject @Valid PackingMaterialQueryForm queryForm) {
        return packingMaterialService.getPackingMaterialByPage(queryForm);
    }


}
