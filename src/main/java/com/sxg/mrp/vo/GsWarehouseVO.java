package com.sxg.mrp.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2025/7/11 10:06
 */
@Data
public class GsWarehouseVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 8964046228479599230L;

    /**
     * 仓库名称
     */
    @JsonAlias("WareHouseName")
    private String name;

    /**
     * code
     */
    @JsonAlias("WareHouseCode")
    private String code;
}
