package com.sxg.mrp.web.plan.form;

import com.sxg.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2026/4/7 17:08
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(name = "计划查询表单", description = "用于计划查询的表单")
public class PlanQueryForm extends PageRequest {

    @Serial
    private static final long serialVersionUID = -1074450465648615419L;

    @Schema(description = "计划名称")
    private String planName;

    @Min(value = 1, message = "计划类型有误")
    @Max(value = 3, message = "计划类型有误")
    @Schema(description = "计划类型 1 月度 2 半年度 3 年度", allowableValues = {"1", "2", "3"})
    private Integer planType;

    @Schema(description = "开始日期(大于等于该值)")
    private LocalDate startDate;

    @Schema(description = "结束日期(小于等于该值)")
    private LocalDate endDate;

}
