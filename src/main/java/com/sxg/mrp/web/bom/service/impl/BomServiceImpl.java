package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewDetailVO;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewVO;
import com.sxg.mrp.web.material.entity.MaterialStorageEntity;
import com.sxg.mrp.web.material.entity.StorageOrgEntity;
import com.sxg.mrp.web.material.service.MaterialStorageService;
import com.sxg.mrp.web.material.service.StorageOrgService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * BOM服务实现类
 * @author: jisai
 * @date: 2025/9/19 15:34
 */
@Slf4j
@Service
public class BomServiceImpl extends ServiceImpl<BomMapper, BomEntity> implements BomService {

    @Resource
    private MaterialStorageService materialStorageService;

    @Resource
    private StorageOrgService storageOrgService;

    /**
     * 预览包材版本变更引起BOM更新
     * @param packingVersionId 包材版本id
     * @param changeType 变更类型
     * @return 包材版本变更引起BOM更新预览VO
     */
    @Override
    public PackingVersionChangeBomPreviewVO previewChange(Long packingVersionId, Integer changeType) {
        List<PackingVersionChangeBomPreviewDetailVO> detailList = this.baseMapper.selectPackingVersionChangeBomPreviewDetails(packingVersionId);
        if (detailList == null || detailList.isEmpty()) {
            return new PackingVersionChangeBomPreviewVO();
        }
        //查库存
        Set<Long> materialIdSet = new HashSet<>();
        Set<Long> storageIdSet = new HashSet<>();
        detailList.forEach(detail -> {
            materialIdSet.add(detail.getMaterialId());
            storageIdSet.add(detail.getStorageOrgId());
        });
        List<MaterialStorageEntity> storageEntityList = materialStorageService.getBatchStorageByOrgAndMaterialId(storageIdSet, materialIdSet);
        Map<Long, Map<Long, BigDecimal>> groupAndSumMap = storageEntityList.stream().collect(Collectors.groupingBy(MaterialStorageEntity::getStorageOrgId, Collectors.groupingBy(MaterialStorageEntity::getMaterialId, Collectors.reducing(BigDecimal.ZERO, MaterialStorageEntity::getStorageQuantity, BigDecimal::add))));
        //查库存组织
        List<StorageOrgEntity> storageOrgEntityList = storageOrgService.listByIds(storageIdSet);
        Map<Long, StorageOrgEntity> storageOrgIdMap = storageOrgEntityList.stream().collect(Collectors.toMap(StorageOrgEntity::getId, Function.identity(), (v1, v2) -> v2));
        //设置库存
        detailList.forEach(detail -> {
            Long storageOrgId = detail.getStorageOrgId();
            detail.setCurrentStock(groupAndSumMap.getOrDefault(storageOrgId, Map.of()).getOrDefault(detail.getMaterialId(), BigDecimal.ZERO));
            detail.setStorageOrgName(storageOrgIdMap.getOrDefault(storageOrgId, new StorageOrgEntity()).getName());
            detail.setStorageOrgCode(storageOrgIdMap.getOrDefault(storageOrgId, new StorageOrgEntity()).getCode());
        });
        //todo 周一继续
        return null;
    }
}
