package com.sxg.mrp.utils;

import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author jisai
 * @date 2023/11/21 04:47
 */
public final class SpringElUtils {

    private SpringElUtils(){}

    private static final SpelExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();

    private static final DefaultParameterNameDiscoverer PARAMETER_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    private static final ConcurrentHashMap<String, Expression> EXPRESSION_CACHE = new ConcurrentHashMap<>();

    public static String parseSpringEL(Method method, Object[] args, String springEL) {
        String[] params = Optional.ofNullable(PARAMETER_NAME_DISCOVERER.getParameterNames(method)).orElse(new String[0]);
        StandardEvaluationContext context = new StandardEvaluationContext();
        for (int i = 0; i < params.length; i++) {
            context.setVariable(params[i], args[i]);
        }
        Expression expression = EXPRESSION_CACHE.get(springEL);
        if (expression == null) {
            expression = EXPRESSION_PARSER.parseExpression(springEL);
            EXPRESSION_CACHE.put(springEL, expression);
        }
        return expression.getValue(context, String.class);
    }

}
