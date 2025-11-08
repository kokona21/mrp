package com.sxg.mrp.web.material.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/11/8 11:18
 */
@Data
@Schema(name = "包材版本变更原因值对象", description = "包材版本变更原因值对象")
public class PackingVersionChangeReasonVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 3096945940346303514L;

    @Schema(description = "变更原因id")
    private Long id;

    @Schema(description = "变更原因名称")
    private String name;

    @Schema(description = "变更原因等级 1：一级 2：二级 3：三级")
    private Integer level;
}
