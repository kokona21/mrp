package com.sxg.mrp.vo;

/**
 * @param sourceType   来源类型
 * @param sourceId     来源ID
 * @param sourceDestId 目标ID
 * @author: jisai
 * @date: 2026/3/20 16:39
 */
public record SourceOptionKey(Integer sourceType, Long sourceId, Long sourceDestId) {
}
