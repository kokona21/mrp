package com.sxg.mrp.web.kit.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 套装号下个可用的版本
 * 可用的版本：
 * 1.未启用（待启用）
 * 2.已启用
 * 主要用于包材版本升级检测是否有新的套装号
 * @author: jisai
 * @date: 2026/3/3 15:59
 */
@Data
public class KitNextAvailableVersionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 4793540959551152051L;

    /**
     * 套装号ID
     */
    private Long kitId;

    /**
     * 套装号
     */
    private Integer kitNumber;

}
