package com.sxg.mrp.utils;

import org.springframework.cglib.core.Converter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * @author jisai
 * @date 2023/12/7 18:55
 */
public class IgnorePropertiesConverter implements Converter {

    private final Set<String> ignorePropertiesSet;

    public IgnorePropertiesConverter(String[] ignoreProperties) {
        ignorePropertiesSet = new HashSet<>(Arrays.asList(ignoreProperties));
    }

    @Override
    public Object convert(Object value, Class target, Object context) {
        if (ignorePropertiesSet.contains((String) context)) {
            return null;
        }
        return value;
    }
}
