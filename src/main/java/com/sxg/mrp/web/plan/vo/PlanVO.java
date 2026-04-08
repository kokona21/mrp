package com.sxg.mrp.web.plan.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 计划值对象
 * @author: jisai
 * @date: 2026/4/7 17:02
 */
@Data
@Schema(name = "计划值对象", description = "计划值对象")
public class PlanVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 4450454509197055595L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "计划名称")
    private String planName;

    @Schema(description = "计划类型")
    private String planType;

    @JsonIgnore
    private Integer typeCode;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "完成率")
    private BigDecimal completionRate;

    @Schema(description = "审批状态")
    private Integer approvalStatus;

    @JsonIgnore
    private Long creator;

    @Schema(description = "创建人名称")
    private String creatorName;

    @Schema(description = "创建时间")
    private LocalDateTime created;

    @JsonIgnore
    private Long editor;

    @Schema(description = "更新人名称")
    private String editorName;

    @Schema(description = "更新时间")
    private LocalDateTime updated;
}
