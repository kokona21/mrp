package com.sxg.mrp.web.bom.vo;

/**
 * 包材版本key
 *
 * @param materialId  材料ID
 * @param kitNumber   套装号
 * @param mainVersion 主版本号
 * @author: jisai
 * @date: 2026/3/13 13:43
 */
public record PackingOptionKey(Long materialId, Integer kitNumber, Integer mainVersion) {

}
