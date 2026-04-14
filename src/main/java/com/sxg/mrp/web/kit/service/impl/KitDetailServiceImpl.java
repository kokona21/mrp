package com.sxg.mrp.web.kit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.form.KitDetailAddForm;
import com.sxg.mrp.web.kit.mapper.KitDetailMapper;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.vo.KitPackingDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2026/2/3 13:45
 */
@Slf4j
@Service
public class KitDetailServiceImpl extends ServiceImpl<KitDetailMapper, KitDetailEntity> implements KitDetailService {

    /**
     * 根据套装号id查询套装号详情
     * @param kitId 套装号id
     * @return 套装号详情
     */
    @Override
    public List<KitPackingDetailVO> getPackingDetailByKitId(Long kitId) {
        return this.baseMapper.selectPackingDetailByKitId(kitId);
    }

    /**
     * 根据套装号id删除套装号详情
     * @param kitId 套装号id
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void removeByKitId(Long kitId) {
        LambdaQueryWrapper<KitDetailEntity> queryWrapper = Wrappers.lambdaQuery(KitDetailEntity.class);
        queryWrapper.eq(KitDetailEntity::getKitId, kitId);
        this.remove(queryWrapper);
    }

    /**
     * 根据套装号id和详情更新套装号详情
     * @param kitId 套装号id
     * @param details 套装号详情
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void updateKitDetailByKitIdAndDetail(Long kitId, List<KitDetailAddForm> details) {
        LambdaQueryWrapper<KitDetailEntity> queryWrapper = Wrappers.lambdaQuery(KitDetailEntity.class);
        queryWrapper.eq(KitDetailEntity::getKitId, kitId);
        List<KitDetailEntity> all = this.list(queryWrapper);
        Set<String> localSet = new HashSet<>();
        for (KitDetailEntity kitDetailEntity : all) {
            localSet.add(kitDetailEntity.getMaterialId() + "-" + kitDetailEntity.getPackingVersionId());
        }
        Set<String> detailSet = new HashSet<>();
        for (KitDetailAddForm detail : details) {
            detailSet.add(detail.getMaterialId() + "-" + detail.getPackingVersionId());
        }
        List<KitDetailEntity> addList = new ArrayList<>();
        for (KitDetailAddForm detail : details) {
            if (!localSet.contains(detail.getMaterialId() + "-" + detail.getPackingVersionId())) {
                KitDetailEntity kitDetailEntity = new KitDetailEntity();
                kitDetailEntity.setKitId(kitId);
                kitDetailEntity.setMaterialId(detail.getMaterialId());
                kitDetailEntity.setPackingVersionId(detail.getPackingVersionId());
                addList.add(kitDetailEntity);
            }
        }
        List<Long> deleteList = new ArrayList<>();
        for (KitDetailEntity kitDetailEntity : all) {
            if (!detailSet.contains(kitDetailEntity.getMaterialId() + "-" + kitDetailEntity.getPackingVersionId())) {
                deleteList.add(kitDetailEntity.getId());
            }
        }
        if (!addList.isEmpty()) {
            this.saveBatch(addList);
        }
        if (!deleteList.isEmpty()) {
            this.removeByIds(deleteList);
        }
    }

    @Override
    public boolean checkAllMaterialInKit(Collection<Long> materials, Long kitId) {
        LambdaQueryWrapper<KitDetailEntity> queryWrapper = Wrappers.lambdaQuery(KitDetailEntity.class);
        queryWrapper.eq(KitDetailEntity::getKitId, kitId);
        List<KitDetailEntity> currentKitDetails = this.list(queryWrapper);
        if (!currentKitDetails.isEmpty()) {
            Set<Long> materialIdSet = currentKitDetails.stream().map(KitDetailEntity::getMaterialId).collect(Collectors.toSet());
            for (Long material : materials) {
                if (!materialIdSet.contains(material)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}
