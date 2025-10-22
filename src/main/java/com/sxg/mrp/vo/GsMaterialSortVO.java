package com.sxg.mrp.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * gs 物料分类 VO
 * @author: jisai
 * @date: 2025/10/22 9:54
 */
@Data
public class GsMaterialSortVO implements Serializable {

    @Serial
    private static final long serialVersionUID = -7425712874572790901L;

    /**
     * 物料分类名称
     */
    @JsonAlias("MaterialSortName")
    private String name;

    /**
     * 物料分类编码
     */
    @JsonAlias("MaterialSortCode")
    private String code;

    /**
     * 层级
     */
    @JsonAlias("Layer")
    private Integer level;

    /**
     * 物料分类路径
     */
    @JsonAlias("MaterialSortPath")
    private String materialSortPath;

    /**
     * 末级标识
     */
    @JsonAlias("IsDetail")
    private String endLevelFlag;
}
