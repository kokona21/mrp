package com.sxg.mrp.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/5/22 16:43
 */
@Data
public class GsTableResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1121671422790249678L;

    @JsonAlias("Table")
    private List<T> table;

}
