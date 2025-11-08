package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.sxg.common.Result;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.GatewayHelper;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.vo.WmsStorageVO;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.entity.MaterialStorageEntity;
import com.sxg.mrp.web.material.entity.StorageOrgEntity;
import com.sxg.mrp.web.material.entity.WarehouseEntity;
import com.sxg.mrp.web.material.mapper.MaterialStorageMapper;
import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.service.MaterialStorageService;
import com.sxg.mrp.web.material.service.StorageOrgService;
import com.sxg.mrp.web.material.service.WarehouseService;
import com.sxg.mrp.web.material.vo.MaterialStorageVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/10/25 15:49
 */
@Slf4j
@Service
public class MaterialStorageServiceImpl extends ServiceImpl<MaterialStorageMapper, MaterialStorageEntity> implements MaterialStorageService {

    @Resource
    private GatewayHelper gatewayHelper;

    /**
     * 库存组织
     */
    @Resource
    private StorageOrgService storageOrgService;

    /**
     * 仓库
     */
    @Resource
    private WarehouseService warehouseService;

    /**
     * 物料
     */
    @Resource
    private MaterialService materialService;

    /**
     * 从WMS同步物料库存数据
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void syncFromWms() {
        log.info("开始从WMS同步物料库存数据");
        try {
            Result<List<WmsStorageVO>> wmsResult = gatewayHelper.sendGetRequest("wms/common/list-new-storage", new TypeReference<>() {
            }, null);
            if (wmsResult == null) {
                throw new CommonException("从WMS获取物料库存数据失败，返回结果为空");
            }
            List<WmsStorageVO> wmsStorageVOList = wmsResult.getData();
            if (wmsStorageVOList == null || wmsStorageVOList.isEmpty()) {
                throw new CommonException("从WMS获取物料库存数据失败，返回数据为空");
            }
            Set<String> orgCodes = new HashSet<>(wmsStorageVOList.size());
            Set<String> warehouseCodes = new HashSet<>(wmsStorageVOList.size());
            Set<String> materialCodes = new HashSet<>(wmsStorageVOList.size());
            for (WmsStorageVO vo : wmsStorageVOList) {
                orgCodes.add(vo.getStorageOrgCode());
                warehouseCodes.add(vo.getWarehouseCode());
                materialCodes.add(vo.getMaterialCode());
            }
            List<StorageOrgEntity> storageOrgEntities = storageOrgService.listByOrgCodes(orgCodes);
            List<WarehouseEntity> warehouseEntities = warehouseService.listByWarehouseCodes(warehouseCodes);
            List<MaterialEntity> materialEntities = materialService.listByMaterialCodes(materialCodes);
            List<MaterialStorageVO> materialStorageVOList = new ArrayList<>(wmsStorageVOList.size());
            Map<String, StorageOrgEntity> storageOrgCodeMap = storageOrgEntities.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode())).collect(Collectors.toMap(StorageOrgEntity::getCode, Function.identity(), (v1, v2) -> v2));
            Map<String, WarehouseEntity> warehouseCodeMap = warehouseEntities.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode())).collect(Collectors.toMap(WarehouseEntity::getCode, Function.identity(), (v1, v2) -> v2));
            Map<String, MaterialEntity> materialCodeMap = materialEntities.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getMaterialCode())).collect(Collectors.toMap(MaterialEntity::getMaterialCode, Function.identity(), (v1, v2) -> v2));
            for (WmsStorageVO wmsStorageVO : wmsStorageVOList) {
                String storageOrgCode = wmsStorageVO.getStorageOrgCode();
                String warehouseCode = wmsStorageVO.getWarehouseCode();
                String materialCode = wmsStorageVO.getMaterialCode();
                if (StringUtils.isBlank(storageOrgCode) || StringUtils.isBlank(warehouseCode) || StringUtils.isBlank(materialCode)) {
                    log.warn("库存组织编码、仓库编码或物料编码为空，跳过该条数据: {}", wmsStorageVO);
                    continue;
                }
                StorageOrgEntity storageOrgEntity = storageOrgCodeMap.get(storageOrgCode);
                WarehouseEntity warehouseEntity = warehouseCodeMap.get(warehouseCode);
                MaterialEntity materialEntity = materialCodeMap.get(materialCode);
                if (storageOrgEntity == null || warehouseEntity == null || materialEntity == null) {
                    log.warn("库存组织、仓库或物料在本地不存在，跳过该条数据: {}", wmsStorageVO);
                    continue;
                }
                MaterialStorageVO storageVO = new MaterialStorageVO();
                storageVO.setStorageOrgId(storageOrgEntity.getId());
                storageVO.setWarehouseId(warehouseEntity.getId());
                storageVO.setMaterialId(materialEntity.getId());
                storageVO.setBatchNo(wmsStorageVO.getBatchNo());
                storageVO.setStorageQuantity(wmsStorageVO.getStorageQuantity());
                storageVO.setInboundNotifyQty(wmsStorageVO.getInboundNotifyQty());
                storageVO.setUnQualityQty(wmsStorageVO.getUnQualityQty());
                materialStorageVOList.add(storageVO);
            }
            List<MaterialStorageEntity> all = this.list();
            Map<String, MaterialStorageEntity> localMap = all.stream().filter(e -> e != null && e.getStorageOrgId() != null && e.getWarehouseId() != null && e.getMaterialId() != null).collect(Collectors.toMap(e -> e.getStorageOrgId() + "_" + e.getWarehouseId() + "_" + e.getMaterialId() + "_" + e.getBatchNo(), Function.identity(), (v1, v2) -> v2));
            List<MaterialStorageEntity> insertList = new ArrayList<>();
            List<MaterialStorageEntity> updateList = new ArrayList<>();
            for (MaterialStorageVO storageVO : materialStorageVOList) {
                if (storageVO == null || storageVO.getStorageOrgId() == null || storageVO.getWarehouseId() == null || storageVO.getMaterialId() == null || StringUtils.isBlank(storageVO.getBatchNo())) {
                    log.warn("库存组织ID、仓库ID、物料ID或批号为空，跳过该条数据: {}", storageVO);
                    continue;
                }
                String key = storageVO.getStorageOrgId() + "_" + storageVO.getWarehouseId() + "_" + storageVO.getMaterialId() + "_" + storageVO.getBatchNo();
                MaterialStorageEntity localStorage = localMap.get(key);
                if (localStorage == null) {
                    // 新增
                    MaterialStorageEntity storageEntity = CglibBeanUtils.copy(storageVO, MaterialStorageEntity::new);
                    insertList.add(storageEntity);
                    continue;
                }
                // 更新
                boolean needUpdate = false;
                MaterialStorageEntity updateEntity = new MaterialStorageEntity();
                updateEntity.setId(localStorage.getId());
                updateEntity.setVersion(localStorage.getVersion());
            //    库存数量
                BigDecimal wmsQuantity = storageVO.getStorageQuantity();
                BigDecimal localQuantity = localStorage.getStorageQuantity();
                if (wmsQuantity != null && localQuantity != null) {
                    if (wmsQuantity.compareTo(localQuantity) != 0) {
                        updateEntity.setStorageQuantity(wmsQuantity);
                        needUpdate = true;
                    }
                } else {
                    if (wmsQuantity != null) {
                        updateEntity.setStorageQuantity(wmsQuantity);
                        needUpdate = true;
                    }
                }
            //    在途数量
                BigDecimal wmsInboundQty = storageVO.getInboundNotifyQty();
                BigDecimal localInboundQty = localStorage.getInboundNotifyQty();
                if (wmsInboundQty != null && localInboundQty != null) {
                    if (wmsInboundQty.compareTo(localInboundQty) != 0) {
                        updateEntity.setInboundNotifyQty(wmsInboundQty);
                        needUpdate = true;
                    }
                } else {
                    if (wmsInboundQty != null) {
                        updateEntity.setInboundNotifyQty(wmsInboundQty);
                        needUpdate = true;
                    }
                }
            //    待质检数量
                BigDecimal wmsUnQualityQty = storageVO.getUnQualityQty();
                BigDecimal localUnQualityQty = localStorage.getUnQualityQty();
                if (wmsUnQualityQty != null && localUnQualityQty != null) {
                    if (wmsUnQualityQty.compareTo(localUnQualityQty) != 0) {
                        updateEntity.setUnQualityQty(wmsUnQualityQty);
                        needUpdate = true;
                    }
                } else {
                    if (wmsUnQualityQty != null) {
                        updateEntity.setUnQualityQty(wmsUnQualityQty);
                        needUpdate = true;
                    }
                }
                if (needUpdate) {
                    updateList.add(updateEntity);
                }
            }
            if (!insertList.isEmpty()) {
                this.saveBatch(insertList);
                log.info("从WMS同步物料库存数据，新增{}条数据", insertList.size());
            }
            if (!updateList.isEmpty()) {
                this.updateBatchById(updateList);
                log.info("从WMS同步物料库存数据，更新{}条数据", updateList.size());
            }
            log.info("从WMS同步物料库存数据成功");
        } catch (Exception e) {
            log.error("从WMS同步物料库存数据失败", e);
            throw new CommonException("从WMS同步物料库存数据失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据组织id集合和物料id集合批量获取物料库存信息
     * @param orgIds 组织id集合
     * @param materialIds 物料id集合
     * @return 物料库存信息列表
     */
    @Override
    public List<MaterialStorageEntity> getBatchStorageByOrgAndMaterialId(Collection<Long> orgIds, Collection<Long> materialIds) {
        LambdaQueryWrapper<MaterialStorageEntity> queryWrapper = Wrappers.lambdaQuery(MaterialStorageEntity.class);
        queryWrapper.select(MaterialStorageEntity::getId, MaterialStorageEntity::getMaterialId, MaterialStorageEntity::getStorageOrgId, MaterialStorageEntity::getStorageQuantity);
        queryWrapper.in(MaterialStorageEntity::getMaterialId, materialIds);
        queryWrapper.in(MaterialStorageEntity::getStorageOrgId, orgIds);
        return this.list(queryWrapper);
    }
}
