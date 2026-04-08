package com.sxg.mrp.web.plan.controller;

import com.sxg.common.PageResult;
import com.sxg.mrp.web.plan.form.PlanQueryForm;
import com.sxg.mrp.web.plan.service.PlanService;
import com.sxg.mrp.web.plan.vo.PlanVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: jisai
 * @date: 2026/4/7 15:39
 */
@Validated
@RestController
@RequestMapping("/plan")
public class PlanController {

    @Resource
    private PlanService planService;

    @GetMapping("/getByPage")
    @Operation(summary = "分页获取计划列表")
    public PageResult<PlanVO> getByPage(@ParameterObject @Valid PlanQueryForm queryForm) {
        return planService.getByPage(queryForm);
    }


}
