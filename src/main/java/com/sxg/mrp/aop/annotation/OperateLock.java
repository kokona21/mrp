package com.sxg.mrp.aop.annotation;

import com.sxg.mrp.enums.OperateLockType;

import java.lang.annotation.*;

/**
 * 操作锁注解，用于一系列的操作加锁，防止并发操作导致数据不一致
 * 相同业务，相同数据id的操作会被锁定，直到锁被释放
 * 开始操作加锁，中间步骤重入并验证锁，最后一步操作释放锁。其他情况报错
 * @author: jisai
 * @date: 2025/11/10 14:09
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperateLock {

    /**
     * 数据id：例如某行数据，后续会根据该id通过策略类拿到真正要锁定的id，可以使用SpEL表达式
     * @return dataId
     */
    String dataId();

    /**
     * 锁的类型
     * @return type
     */
    OperateLockType type();

    /**
     * 步骤名称，用于标识当前操作步骤
     * @return stepName
     */
    String stepName() default "";

    /**
     * 是否为第一步操作，第一步操作会创建锁 其他步骤会验证锁是否存在
     * @return startStep
     */
    boolean startStep() default false;

    /**
     * 是否为最后一步操作，最后一步操作会释放锁
     * @return finalStep
     */
    boolean finalStep() default false;
}
