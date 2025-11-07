package com.sxg.mrp.web.material.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.form.PackingMaterialForm;
import com.sxg.mrp.web.material.form.PackingVersionAddForm;
import com.sxg.mrp.web.material.form.PackingVersionQueryForm;
import com.sxg.mrp.web.material.form.PackingVersionUpdateForm;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.material.vo.PackingVersionResultVO;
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
@RequestMapping("/packingVersion")
@Tag(name = "包材版本相关接口", description = "包材版本相关接口")
public class PackingVersionController {

    @Resource
    private PackingVersionService packingVersionService;

    @Operation(summary = "包材版本变更")
    @PostMapping("/changePackingMaterial")
    public void changePackingMaterial(@Valid @RequestBody PackingMaterialForm packingMaterialForm) {
        packingVersionService.changePackingMaterialVersion(packingMaterialForm);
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


}
