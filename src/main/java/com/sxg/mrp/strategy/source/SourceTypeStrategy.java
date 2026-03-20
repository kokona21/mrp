package com.sxg.mrp.strategy.source;

import com.sxg.mrp.form.SourceForm;
import com.sxg.mrp.vo.SourceVO;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/20 15:43
 */
public interface SourceTypeStrategy {

    /**
     * 批量获取来源信息
     * @param sourceForms 来源表单集合
     * @return 来源信息集合
     */
    List<SourceVO> getBatchSourceInfo(Collection<SourceForm> sourceForms);

}
