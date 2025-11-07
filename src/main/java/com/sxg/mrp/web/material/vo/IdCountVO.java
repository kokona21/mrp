package com.sxg.mrp.web.material.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 包材版本id，产成品引用次数计数值对象
 * @author: jisai
 * @date: 2025/11/7 15:48
 */
@Data
public class IdCountVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 446266236919265023L;

    /**
     * 包材版本id
     */
    private Long id;

    /**
     * 产成品引用次数
     */
    private Long times;
}
