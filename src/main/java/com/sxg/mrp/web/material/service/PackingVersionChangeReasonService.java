package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.PackingVersionChangeReasonEntity;
import com.sxg.mrp.web.material.vo.PackingVersionChangeReasonVO;

import java.util.List;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/11/8 11:07
 */
public interface PackingVersionChangeReasonService extends IService<PackingVersionChangeReasonEntity> {

    /**
     * 获取一级变更原因列表
     * @return 一级变更原因列表
     */
    List<PackingVersionChangeReasonVO> getLevelOneChangeReason();

    /**
     * 根据父级id获取变更原因列表
     * @param parentId 父级id
     * @return 变更原因列表
     */
    List<PackingVersionChangeReasonVO> getByParentId(Long parentId);

    /**
     * 根据变更原因id列表获取变更原因Map
     * @param changeIds 变更原因id列表
     * @return 变更原因id -> name Map
     */
    Map<Long, String> getChangeReasonMapByIds(List<Long> changeIds);
}
