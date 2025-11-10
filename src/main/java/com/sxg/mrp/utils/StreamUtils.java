package com.sxg.mrp.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @author jisai
 * @date 2024/5/19 19:03
 */
public final class StreamUtils {

    private StreamUtils(){}

    /**
     * 按照属性去重
     * @param propertiesFunction 属性表达式
     * @return 断言
     * @param <T> 范型
     */
    public static <T> Predicate<T> distinctByProperties(Function<? super T, ?> propertiesFunction) {
        Map<Object, Boolean> map = new ConcurrentHashMap<>();
        return t -> map.putIfAbsent(propertiesFunction.apply(t), Boolean.TRUE) == null;
    }

}
