package com.sxg.mrp.helper;

import com.sxg.common.exception.CommonException;
import com.sxg.mrp.enums.SourceType;
import com.sxg.mrp.form.SourceForm;
import com.sxg.mrp.strategy.source.SourceTypeStrategy;
import com.sxg.mrp.vo.SourceOptionKey;
import com.sxg.mrp.vo.SourceVO;
import jakarta.annotation.Resource;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author: jisai
 * @date: 2026/3/20 16:33
 */
@Component
public class SourceTypeHelper {

    @Resource
    private ApplicationContext applicationContext;

    private final Map<SourceType, SourceTypeStrategy> sourceTypeStrategyMap = new HashMap<>(SourceType.values().length);

    @EventListener(ApplicationReadyEvent.class)
    public void initStrategy() {
        for (SourceType type : SourceType.values()) {
            Class<? extends SourceTypeStrategy> strategyClass = type.getBizServiceClass();
            if (strategyClass != null) {
                SourceTypeStrategy strategy = applicationContext.getBean(strategyClass);
                sourceTypeStrategyMap.put(type, strategy);
            }
        }
    }


    /**
     * 获取来源信息
     * @param sourceTypeMap 来源类型
     */
    public Map<SourceOptionKey, SourceVO> getSourceInfo(Map<Integer, List<SourceForm>> sourceTypeMap) {
        Set<Integer> typeSet = sourceTypeMap.keySet();
        for (Integer type : typeSet) {
            SourceType sourceType = SourceType.of(type);
            if (sourceType == null || sourceType.getBizServiceClass() == null) {
                throw new CommonException("当前来源类型不存在");
            }
        }
        Map<SourceOptionKey, SourceVO> result = new HashMap<>(sourceTypeMap.size());
        for (Map.Entry<Integer, List<SourceForm>> entry : sourceTypeMap.entrySet()) {
            Integer sourceType = entry.getKey();
            SourceTypeStrategy bizServiceClass = sourceTypeStrategyMap.get(SourceType.of(sourceType));
            List<SourceVO> batchSourceInfo = bizServiceClass.getBatchSourceInfo(entry.getValue());
            batchSourceInfo.forEach(sourceVO -> result.put(new SourceOptionKey(sourceType, sourceVO.getSourceId(), sourceVO.getSourceDestId()), sourceVO));
        }
        return result;
    }

}
