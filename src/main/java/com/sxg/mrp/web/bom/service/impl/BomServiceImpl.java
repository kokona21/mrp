package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.enums.EnableStaus;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.utils.StreamUtils;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.BomQueryForm;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.*;
import com.sxg.mrp.web.material.entity.MaterialStorageEntity;
import com.sxg.mrp.web.material.entity.StorageOrgEntity;
import com.sxg.mrp.web.material.service.MaterialStorageService;
import com.sxg.mrp.web.material.service.StorageOrgService;
import com.sxg.mrp.web.user.entity.UserEntity;
import com.sxg.mrp.web.user.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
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

    @Resource
    private UserService userService;

    /**
     * 预览包材版本变更引起BOM更新
     * @param packingVersionId 包材版本id
     * @param changeType 变更类型
     * @return 包材版本变更引起BOM更新预览VO
     */
    @Override
    public PackingVersionChangeBomPreviewVO previewChange(Long packingVersionId, Integer changeType) {
        List<PackingVersionChangeBomPreviewDetailVO> detailList = this.baseMapper.selectPackingVersionChangeBomPreviewDetails(packingVersionId);
        PackingVersionChangeBomPreviewVO result = new PackingVersionChangeBomPreviewVO();
        if (detailList == null || detailList.isEmpty()) {
            return result;
        }
        //查库存
        Set<Long> materialIdSet = new HashSet<>();
        Set<Long> storageIdSet = new HashSet<>();
        detailList.forEach(detail -> {
            materialIdSet.add(detail.getMaterialId());
            storageIdSet.add(detail.getStorageOrgId());
        });
        Map<Long, Map<Long, List<PackingVersionChangeBomPreviewDetailVO>>> groupByStorageAndMaterialMap = detailList.stream().collect(Collectors.groupingBy(PackingVersionChangeBomPreviewDetailVO::getStorageOrgId, Collectors.groupingBy(PackingVersionChangeBomPreviewDetailVO::getMaterialId)));
        List<MaterialStorageEntity> storageEntityList = materialStorageService.getBatchStorageByOrgAndMaterialId(storageIdSet, materialIdSet);
        Map<Long, Map<Long, BigDecimal>> groupAndSumMap = storageEntityList.stream().collect(Collectors.groupingBy(MaterialStorageEntity::getStorageOrgId, Collectors.groupingBy(MaterialStorageEntity::getMaterialId, Collectors.reducing(BigDecimal.ZERO, MaterialStorageEntity::getStorageQuantity, BigDecimal::add))));
        //查库存组织
        List<StorageOrgEntity> storageOrgEntityList = storageOrgService.listByIds(storageIdSet);
        Map<Long, StorageOrgEntity> storageOrgIdMap = storageOrgEntityList.stream().collect(Collectors.toMap(StorageOrgEntity::getId, Function.identity(), (v1, v2) -> v2));
        //按照库存组织+物料去重
        List<PackingVersionChangeBomPreviewDetailVO> filteredDetailList = detailList.stream().filter(StreamUtils.distinctByProperties(e -> e.getStorageOrgId() + "-" + e.getMaterialId())).toList();
        //设置库存
        LocalDate now = LocalDate.now();
        filteredDetailList.forEach(detail -> {
            Long storageOrgId = detail.getStorageOrgId();
            Long materialId = detail.getMaterialId();
            List<PackingVersionChangeBomPreviewDetailVO> currentOrgMaterialList = groupByStorageAndMaterialMap.getOrDefault(storageOrgId, Map.of()).get(materialId);
            List<PackingVersionChangeBomChangeVO> changeBomList = new ArrayList<>(currentOrgMaterialList.size());
            for (PackingVersionChangeBomPreviewDetailVO packingVersionChangeBomPreviewDetailVO : currentOrgMaterialList) {
                PackingVersionChangeBomChangeVO bomChangeVO = CglibBeanUtils.copy(packingVersionChangeBomPreviewDetailVO, PackingVersionChangeBomChangeVO::new);
                bomChangeVO.setId(packingVersionChangeBomPreviewDetailVO.getId());
                bomChangeVO.setMainVersion(packingVersionChangeBomPreviewDetailVO.getMainVersion());
                bomChangeVO.setSubVersion(packingVersionChangeBomPreviewDetailVO.getSubVersion());
                bomChangeVO.setEffectiveDate(packingVersionChangeBomPreviewDetailVO.getEffectiveDate());
                bomChangeVO.setNewMainVersion(packingVersionChangeBomPreviewDetailVO.getMainVersion() + 1);
                bomChangeVO.setNewSubVersion(1);
                bomChangeVO.setNewEffectiveDate(now);
                changeBomList.add(bomChangeVO);
            }
            detail.setChangeBomList(changeBomList);
            detail.setCurrentStock(groupAndSumMap.getOrDefault(storageOrgId, Map.of()).getOrDefault(materialId, BigDecimal.ZERO));
            detail.setStorageOrgName(storageOrgIdMap.getOrDefault(storageOrgId, new StorageOrgEntity()).getName());
            detail.setStorageOrgCode(storageOrgIdMap.getOrDefault(storageOrgId, new StorageOrgEntity()).getCode());
        });
        // 计算此包材版本涉及到的产品数和有效bOM数
        result.setBomCount(( (int) detailList.stream().filter(StreamUtils.distinctByProperties(PackingVersionChangeBomPreviewDetailVO::getId)).count()));
        result.setProductCount(materialIdSet.size());
        result.setDetailList(filteredDetailList);
        return result;
    }

    /**
     * 分页查询BOM列表
     * @param queryForm 查询表单
     * @return BOM列表分页结果
     */
    @Override
    public PageResult<BomVO> queryBomByPage(BomQueryForm queryForm) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        Page<BomVO> bomVOPage = new Page<>(pageIndex, pageSize);
        List<BomVO> bomVOList = this.baseMapper.selectBomByPage(bomVOPage, queryForm);
        if (bomVOList == null || bomVOList.isEmpty()) {
            return PageResult.buildPage(pageIndex, pageSize, 0L, 0L, Collections.emptyList());
        }
        Set<Long> materialIdSet = new HashSet<>(bomVOList.size());
        Set<Long> userIdSet = new HashSet<>(bomVOList.size());
        for (BomVO bomVO : bomVOList) {
            materialIdSet.add(bomVO.getMaterialId());
            userIdSet.add(bomVO.getCreator());
            userIdSet.add(bomVO.getEditor());
        }
        List<UserEntity> userEntityList = userService.listByIds(userIdSet);
        Map<Long, String> userIdNameMap = userEntityList.stream().collect(Collectors.toMap(UserEntity::getId, UserEntity::getUsername, (v1, v2) -> v2));
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.in(BomEntity::getMaterialId, materialIdSet);
        List<BomEntity> bomEntityList = this.list(queryWrapper);
        for (BomVO bomVO : bomVOList) {
            Long materialId = bomVO.getMaterialId();
            LocalDateTime created = bomVO.getCreated();
            bomVO.setHistoricalProductCount((int) bomEntityList.stream().filter(e -> Objects.equals(e.getMaterialId(), materialId) && e.getCreated().isBefore(created)).count());
            bomVO.setCreatorName(userIdNameMap.get(bomVO.getCreator()));
            bomVO.setEditorName(userIdNameMap.get(bomVO.getEditor()));
        }
        return PageResult.buildPage(pageIndex, pageSize, bomVOPage.getTotal(), bomVOPage.getPages(), bomVOList);
    }

    /**
     * 获取历史BOM列表
     * @param bomId BOM主键id
     * @return 历史BOM列表
     */
    @Override
    public List<HistoryBomVO> getHistoryBom(Long bomId) {
        BomEntity bomEntity = this.getById(bomId);
        if (bomEntity == null) {
            throw new CommonException("当前bom不存在");
        }
        Long materialId = bomEntity.getMaterialId();
        LocalDateTime created = bomEntity.getCreated();
        return this.baseMapper.selectHistoryBomByMaterialAndCreated(materialId, created);
    }

    /**
     * 根据产品id集合获取可用的BOM列表
     * @param productIds 产品id集合
     * @return 可用的BOM列表
     */
    @Override
    public List<BomEntity> getAvailBomByProductIds(Collection<Long> productIds) {
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.in(BomEntity::getMaterialId, productIds);
        List<BomEntity> bomEntityList = this.list(queryWrapper);
        List<BomEntity> availableBomList = new ArrayList<>(bomEntityList.size());
        for (BomEntity bomEntity : bomEntityList) {
            LocalDate enableDate = bomEntity.getEnableDate();
            LocalDate disableDate = bomEntity.getDisableDate();
            EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
            if (enableStaus == EnableStaus.WAIT_ENABLE || enableStaus == EnableStaus.ENABLE) {
                availableBomList.add(bomEntity);
            }
        }
        return availableBomList;
    }
}
