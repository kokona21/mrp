package com.sxg.mrp.helper.enums;

import lombok.Getter;

/**
 * @author: jisai
 * @date: 2025/6/7 13:36
 */
@Getter
public enum DateHeader {

    DATE("date"),

    X_DATE("x-date"),
    ;

    final String name;

    DateHeader(String name) {
        this.name = name;
    }

}
