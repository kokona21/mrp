package com.sxg.mrp.aop.annotation;

import java.lang.annotation.*;

/**
 * 操作锁注解，用于一系列的操作加锁，防止并发操作导致数据不一致
 * 相同业务，相同数据id的操作会被锁定，直到锁被释放
 * @author: jisai
 * @date: 2025/11/10 14:09
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperateLock {

    /**
     * 锁的key(例如数据id)，可以使用SpEL表达式
     * @return dataId
     */
    String dataId();

    /**
     * 锁前缀 区分不同的业务操作
     * @return prefix
     */
    String businessName() default "";

    /**
     * 步骤名称，用于标识当前操作步骤
     * @return stepName
     */
    String stepName() default "";

    /**
     * 是否为最后一步操作，最后一步操作会释放锁
     * @return finalStep
     */
    boolean finalStep() default false;
}
