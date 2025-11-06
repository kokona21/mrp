package com.sxg.mrp.web.material.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/11/5 10:08
 */
@Data
@Schema(name = "物料类别视图对象", description = "物料类别视图对象")
public class MaterialTypeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -130385744489484390L;

    /**
     * 物料类别ID
     */
    @Schema(description = "物料类别ID")
    private Long id;

    /**
     * 物料类别名称
     */
    @Schema(description = "物料类别名称")
    private String name;

    /**
     * 物料类别编码
     */
    @Schema(description = "物料类别编码")
    private String code;

    /**
     * 末级标识
     */
    @Schema(description = "末级标识")
    private Boolean endLevelFlag;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Boolean status;

    /**
     * 父节点id
     */
    @JsonIgnore
    private Long parentId;

    /**
     * 子节点
     */
    @Schema(description = "子节点")
    private List<MaterialTypeVO> children = new ArrayList<>();
}
