package com.sxg.mrp.utils;

import org.springframework.cglib.beans.BeanCopier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * 使用cglib 拷贝对象属性(效率极高)适用于普通JavaBean
 * Author 汲赛
 * Date 2021/8/8 2:35
 */
public final class CglibBeanUtils {

    private CglibBeanUtils(){}

    private static final ConcurrentHashMap<String, BeanCopier> BEAN_COPIER_MAP = new ConcurrentHashMap<>();


    /**
     * Bean 属性复制方法
     * @param source 目标对象
     * @param supplier 目标类::new(eg: UserVO::new)
     * @param <T>  目标对象泛型
     * @return 转换后的目标对象
     */
    public static <T> T copy(Object source, Supplier<T> supplier){
        T t = supplier.get();
        copy(source, t);
        return t;
    }

    /**
     * Bean 属性复制方法
     * @param source 原始对象
     * @param target 目标对象
     */
    public static void copy(Object source, Object target){
        getBeanCopier(source.getClass(), target.getClass(), false).copy(source, target, null);
    }

    /**
     * bean 属性复制方法 <br/>
     * 要求：原始集合泛型必须为同一类型
     * @param sources 原始集合
     * @param supplier 目标列::new(eg: UserVO:new)
     * @param <S> 原始集合泛型
     * @param <T> 目标集合泛型
     * @return 转换后的集合
     */
    public static <S, T> List<T> copyList(List<S> sources, Supplier<T> supplier) {
        if (sources == null || sources.isEmpty()) {
            return new ArrayList<>();
        }
        T targetExampleInstance = supplier.get();
        S sourceExampleInstance = sources.getFirst();
        BeanCopier beanCopier = getBeanCopier(sourceExampleInstance.getClass(), targetExampleInstance.getClass(), false);
        List<T> list = new ArrayList<>(sources.size());
        for (S source : sources){
            T t = supplier.get();
            beanCopier.copy(source, t, null);
            list.add(t);
        }
        return list;
    }

    /**
     * Bean 属性复制方法
     * @param source 原始对象
     * @param supplier 目标生产者
     * @param ignoreProperties 忽略的属性
     * @return 目标类型对象
     * @param <T> 泛型
     */
    public static <T> T copy(Object source, Supplier<T> supplier, String... ignoreProperties) {
        T t = supplier.get();
        copy(source, t, ignoreProperties);
        return t;
    }

    /**
     * Bean 属性复制方法
     * @param source 原始对象
     * @param target 目标对象
     * @param ignoreProperties 忽略的属性
     */
    public static void copy(Object source, Object target, String... ignoreProperties){
        IgnorePropertiesConverter ignorePropertiesConverter = new IgnorePropertiesConverter(ignoreProperties);
        BeanCopier beanCopier = getBeanCopier(source.getClass(), target.getClass(), true);
        beanCopier.copy(source, target, ignorePropertiesConverter);
    }


    /**
     * 获取BeanCopier对象，如果缓存中有，则从缓存中获取，如果没有则新创建对象并加入缓存
     * @param sourceClass 原始对象类型
     * @param targetClass 目标对象类型
     * @return 对应的BeanCopier对象
     */
    private static BeanCopier getBeanCopier(Class<?> sourceClass, Class<?> targetClass, boolean useConverter){
        String key = getKey(sourceClass.getName(), targetClass.getName(), useConverter);
        BeanCopier beanCopier = BEAN_COPIER_MAP.get(key);
        if (beanCopier == null){
            beanCopier = BeanCopier.create(sourceClass, targetClass, useConverter);
            BEAN_COPIER_MAP.put(key, beanCopier);
        }
        return beanCopier;
    }

    /**
     * 生产缓存key
     * @param sourceClassName 原始对象类型名称
     * @param targetClassName 目标对象类型名称
     * @return 原始对象类型名称+目标对象类型名称
     */
    private static String getKey(String sourceClassName, String targetClassName, boolean useConverter){
        return sourceClassName + ":" + targetClassName + ":" + useConverter;
    }

}
