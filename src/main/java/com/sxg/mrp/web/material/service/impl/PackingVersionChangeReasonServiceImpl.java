package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.web.material.entity.PackingVersionChangeReasonEntity;
import com.sxg.mrp.web.material.mapper.PackingVersionChangeReasonMapper;
import com.sxg.mrp.web.material.service.PackingVersionChangeReasonService;
import com.sxg.mrp.web.material.vo.PackingVersionChangeReasonVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/11/8 11:08
 */
@Slf4j
@Service
public class PackingVersionChangeReasonServiceImpl extends ServiceImpl<PackingVersionChangeReasonMapper, PackingVersionChangeReasonEntity> implements PackingVersionChangeReasonService {

    /**
     * 获取一级变更原因列表
     * @return 一级变更原因列表
     */
    @Override
    public List<PackingVersionChangeReasonVO> getLevelOneChangeReason() {
        List<PackingVersionChangeReasonEntity> reasonEntityList = this.lambdaQuery().eq(PackingVersionChangeReasonEntity::getLevel, 1).list();
        return CglibBeanUtils.copyList(reasonEntityList, PackingVersionChangeReasonVO::new);
    }

    /**
     * 根据父级id获取变更原因列表
     * @param parentId 父级id
     * @return 变更原因列表
     */
    @Override
    public List<PackingVersionChangeReasonVO> getByParentId(Long parentId) {
        List<PackingVersionChangeReasonEntity> reasonEntityList = this.lambdaQuery().eq(PackingVersionChangeReasonEntity::getParentId, parentId).list();
        return CglibBeanUtils.copyList(reasonEntityList, PackingVersionChangeReasonVO::new);
    }

    /**
     * 根据变更原因id列表获取变更原因Map
     * @param changeIds 变更原因id列表
     * @return 变更原因id -> name Map
     */
    @Override
    public Map<Long, String> getChangeReasonMapByIds(List<Long> changeIds) {
        List<PackingVersionChangeReasonEntity> reasonEntityList = this.lambdaQuery().in(PackingVersionChangeReasonEntity::getId, changeIds).list();
        return reasonEntityList.stream().collect(Collectors.toMap(PackingVersionChangeReasonEntity::getId, PackingVersionChangeReasonEntity::getName, (v1, v2) -> v2));
    }
}
