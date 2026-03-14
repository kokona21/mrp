package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.bom.entity.BomDetailEntity;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.BomUpgradeForm;
import com.sxg.mrp.web.bom.mapper.BomDetailMapper;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomDetailService;
import com.sxg.mrp.web.bom.vo.BomDetailForUpgradeVO;
import com.sxg.mrp.web.bom.vo.BomDetailVO;
import com.sxg.mrp.web.bom.vo.BomUpgradePackingVO;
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

    @Resource
    private BomMapper bomMapper;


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
            materialIdSet.add(bomDetailEntity.getMaterialId());
            packingVersionIdSet.add(bomDetailEntity.getVersionId());
        });
        List<MaterialEntity> materialEntityList = materialService.listByIds(materialIdSet);
        List<PackingVersionEntity> packingVersionEntityList = packingVersionService.listByIds(packingVersionIdSet);
        Map<Long, MaterialEntity> materialIdMap = materialEntityList.stream().collect(Collectors.toMap(MaterialEntity::getId, Function.identity(), (v1, v2) -> v2));
        Map<Long, PackingVersionEntity> packingVersionIdMap = packingVersionEntityList.stream().collect(Collectors.toMap(PackingVersionEntity::getId, Function.identity(), (v1, v2) -> v2));
        List<BomDetailVO> result = new ArrayList<>(bomDetailEntityList.size());
        bomDetailEntityList.forEach(item -> {
            Long packingMaterialId = item.getMaterialId();
            Long packingVersionId = item.getVersionId();
            MaterialEntity materialEntity = materialIdMap.get(packingMaterialId);
            PackingVersionEntity packingVersionEntity = packingVersionIdMap.get(packingVersionId);
            BomDetailVO bomDetailVO = new BomDetailVO();
            bomDetailVO.setId(item.getId());
            bomDetailVO.setMaterialCode(materialEntity != null ? materialEntity.getMaterialCode() : null);
            bomDetailVO.setMaterialName(materialEntity != null ? materialEntity.getMaterialName() : null);
            bomDetailVO.setMaterialSpec(materialEntity != null ? materialEntity.getMaterialSpec() : null);
            bomDetailVO.setChildQuantity(item.getChildQuantity());
            bomDetailVO.setKitNumber(packingVersionEntity.getKitNumber());
            bomDetailVO.setMainVersion(packingVersionEntity.getMainVersion());
            bomDetailVO.setSubVersion(packingVersionEntity.getSubVersion());
            result.add(bomDetailVO);
        });
        return result;
    }

    /**
     * 检查BOM明细升级
     * @param upgradeForm BOM升级表单
     * @return BOM明细升级列表
     */
    @Override
    public List<BomDetailForUpgradeVO> checkBomDetailForUpgrade(BomUpgradeForm upgradeForm) {
        Long bomId = upgradeForm.getBomId();
        Boolean majorChange = upgradeForm.getMajorChange();
        BomEntity bomEntity = bomMapper.selectById(bomId);
        if (bomEntity == null) {
            throw new CommonException("当前BOM不存在");
        }
        LambdaQueryWrapper<BomDetailEntity> queryWrapper = Wrappers.lambdaQuery(BomDetailEntity.class);
        queryWrapper.eq(BomDetailEntity::getBomId, bomId);
        List<BomDetailEntity> detailEntityList = this.list(queryWrapper);
        if (detailEntityList.isEmpty()) {
            throw new CommonException("当前BOM没有明细");
        }
        //套装id
        Long kitId = bomEntity.getKitId();
        if (kitId == null) {
            throw new CommonException("当前BOM没有套装");
        }
        int size = detailEntityList.size();
        Set<Long> materialIdSet = new HashSet<>(size);
        Map<Long, BomDetailEntity> materialIdBomDetailMap = new HashMap<>(size);
        for (BomDetailEntity bomDetailEntity : detailEntityList) {
            Long materialId = bomDetailEntity.getMaterialId();
            materialIdSet.add(materialId);
            materialIdBomDetailMap.putIfAbsent(materialId, bomDetailEntity);
        }
        List<MaterialEntity> materialEntityList = materialService.listByIds(materialIdSet);
        Map<Long, MaterialEntity> materialIdMap = materialEntityList.stream().collect(Collectors.toMap(MaterialEntity::getId, Function.identity(), (v1, v2) -> v2));
        //当前套装和物料下，所有可用的包材版本
        List<PackingVersionEntity> currentKitAllAvailAblePackingVersionList = packingVersionService.getAllAvailablePackingVersionByKitAndMaterialIds(kitId, materialIdSet);
        //未关联的包材版本
        List<PackingVersionEntity> unRelatedPackingVersionList = this.checkAllUnRelatedPackingVersion(currentKitAllAvailAblePackingVersionList);
        Map<Long, List<PackingVersionEntity>> packingGoupByMaterialIdMap = unRelatedPackingVersionList.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
        List<BomDetailForUpgradeVO> result = new ArrayList<>(materialIdSet.size());
        for (Long materialId : materialIdSet) {
            MaterialEntity materialEntity = materialIdMap.get(materialId);
            BomDetailEntity bomDetailEntity = materialIdBomDetailMap.get(materialId);
            BomDetailForUpgradeVO upgradeVO = new BomDetailForUpgradeVO();
            upgradeVO.setMaterialId(materialId);
            upgradeVO.setMaterialName(materialEntity.getMaterialName());
            upgradeVO.setMaterialCode(materialEntity.getMaterialCode());
            upgradeVO.setMaterialSpec(materialEntity.getMaterialSpec());
            upgradeVO.setUnitName(materialEntity.getUnitName());
            upgradeVO.setParentQuantity(bomDetailEntity.getParentQuantity());
            upgradeVO.setChildQuantity(bomDetailEntity.getChildQuantity());
            List<PackingVersionEntity> unRealtedPackingList = packingGoupByMaterialIdMap.get(materialId);
            if (!majorChange && (unRealtedPackingList != null && !unRealtedPackingList.isEmpty())) {
                List<BomUpgradePackingVO> unRelatedPackingList = new ArrayList<>(unRealtedPackingList.size());
                for (PackingVersionEntity packingVersionEntity : unRealtedPackingList) {
                    BomUpgradePackingVO vo = new BomUpgradePackingVO();
                    vo.setMaterialId(packingVersionEntity.getMaterialId());
                    vo.setVersionId(packingVersionEntity.getId());
                    vo.setKitNumber(packingVersionEntity.getKitNumber());
                    vo.setMainVersion(packingVersionEntity.getMainVersion());
                    vo.setSubVersion(packingVersionEntity.getSubVersion());
                    unRelatedPackingList.add(vo);
                }
                upgradeVO.setUnRelatedBomPackings(unRelatedPackingList);
            }
            result.add(upgradeVO);
        }
        return result;
    }

    /**
     * 检测指定包材版本列表中，哪些是未关联BOM的
     * @param packingVersionEntityList 包材版本列表
     * @return 未关联BOM的包材版本列表
     */
    @Override
    public List<PackingVersionEntity> checkAllUnRelatedPackingVersion(List<PackingVersionEntity> packingVersionEntityList) {
        List<Long> versionIds = new ArrayList<>(packingVersionEntityList.size());
        packingVersionEntityList.forEach(packingVersionEntity -> versionIds.add(packingVersionEntity.getId()));
        LambdaQueryWrapper<BomDetailEntity> queryWrapper = Wrappers.lambdaQuery(BomDetailEntity.class);
        queryWrapper.in(BomDetailEntity::getVersionId, versionIds);
        List<BomDetailEntity> bomDetailEntityList = this.list(queryWrapper);
        List<PackingVersionEntity> result = new ArrayList<>();
        Set<Long> relatedPackingIdSet = bomDetailEntityList.stream().map(BomDetailEntity::getVersionId).collect(Collectors.toSet());
        for (PackingVersionEntity packingVersionEntity : packingVersionEntityList) {
            if (!relatedPackingIdSet.contains(packingVersionEntity.getId())) {
                result.add(packingVersionEntity);
            }
        }
        return result;
    }
}
