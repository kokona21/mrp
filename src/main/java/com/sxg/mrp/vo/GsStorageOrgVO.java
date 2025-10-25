package com.sxg.mrp.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/10/25 16:28
 */
@Data
public class GsStorageOrgVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 9052223375855241083L;


    /**
     * code
     */
    @JsonAlias("OrganizationCode")
    private String code;

    /**
     * 库存组织名称
     */
    @JsonAlias("OrganizationName")
    private String name;
}
