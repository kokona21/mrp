package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.mrp.web.bom.entity.BomDetailEntity;
import com.sxg.mrp.web.bom.mapper.BomDetailMapper;
import com.sxg.mrp.web.bom.service.BomDetailService;
import com.sxg.mrp.web.bom.vo.BomDetailVO;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/10/30 17:09
 */
@Slf4j
@Service
public class BomDetailServiceImpl extends ServiceImpl<BomDetailMapper, BomDetailEntity> implements BomDetailService {

    @Resource
    private MaterialService materialService;

    @Resource
    private PackingVersionService packingVersionService;

    /**
     * 获取BOM明细
     * @param bomId BOM id
     * @return BOM明细列表
     */
    @Override
    public List<BomDetailVO> getBomDetail(Long bomId) {
        List<BomDetailEntity> bomDetailEntityList = this.lambdaQuery().eq(BomDetailEntity::getBomId, bomId).list();
        Set<Long> materialIdSet = new HashSet<>();
        Set<Long> packingVersionIdSet = new HashSet<>();
        bomDetailEntityList.forEach(bomDetailEntity -> {
            materialIdSet.add(bomDetailEntity.getPackingMaterialId());
            packingVersionIdSet.add(bomDetailEntity.getPackingVersionId());
        });
        List<MaterialEntity> materialEntityList = materialService.listByIds(materialIdSet);
        List<PackingVersionEntity> packingVersionEntityList = packingVersionService.listByIds(packingVersionIdSet);
        Map<Long, MaterialEntity> materialIdMap = materialEntityList.stream().collect(Collectors.toMap(MaterialEntity::getId, Function.identity(), (v1, v2) -> v2));
        Map<Long, PackingVersionEntity> packingVersionIdMap = packingVersionEntityList.stream().collect(Collectors.toMap(PackingVersionEntity::getId, Function.identity(), (v1, v2) -> v2));
        List<BomDetailVO> result = new ArrayList<>(bomDetailEntityList.size());
        bomDetailEntityList.forEach(item -> {
            Long packingMaterialId = item.getPackingMaterialId();
            Long packingVersionId = item.getPackingVersionId();
            MaterialEntity materialEntity = materialIdMap.get(packingMaterialId);
            PackingVersionEntity packingVersionEntity = packingVersionIdMap.get(packingVersionId);
            BomDetailVO bomDetailVO = new BomDetailVO();
            bomDetailVO.setId(item.getId());
            bomDetailVO.setMaterialCode(materialEntity != null ? materialEntity.getMaterialCode() : null);
            bomDetailVO.setMaterialName(materialEntity != null ? materialEntity.getMaterialName() : null);
            bomDetailVO.setMaterialSpec(materialEntity != null ? materialEntity.getMaterialSpec() : null);
            bomDetailVO.setChildQuantity(item.getChildQuantity());
            bomDetailVO.setSetNumber(packingVersionEntity.getSetNumber());
            bomDetailVO.setMainVersion(packingVersionEntity.getMainVersion());
            bomDetailVO.setSubVersion(packingVersionEntity.getSubVersion());
            result.add(bomDetailVO);
        });
        return result;
    }
}
