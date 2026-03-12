package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.BomAddFirstStepForm;
import com.sxg.mrp.web.bom.form.BomQueryForm;
import com.sxg.mrp.web.bom.form.BomSubMaterialForm;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.*;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.user.entity.UserEntity;
import com.sxg.mrp.web.user.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
    private UserService userService;

    @Resource
    private MaterialService materialService;

    @Resource
    private KitService kitService;

    @Resource
    private KitDetailService kitDetailService;

    @Resource
    private PackingVersionService packingVersionService;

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
    public List<BomEntity> getAllBomByProductIds(Collection<Long> productIds) {
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.in(BomEntity::getMaterialId, productIds);
        return this.list(queryWrapper);
    }

    @Override
    public List<BomAddFirstStepResultVO> addBomFirstStep(BomAddFirstStepForm stepForm) {
        Long kitId = stepForm.getKitId();
        Long materialId = stepForm.getMaterialId();
        List<BomSubMaterialForm> subList = stepForm.getSubList();
        if (subList == null || subList.isEmpty()) {
            throw new CommonException("当前子物料列表为空");
        }
        boolean isProduction = materialService.isProduction(materialId);
        if (isProduction) {
            throw new CommonException("当前物料不是产成品物料，不能添加BOM");
        }
        boolean kitIdExists = kitService.checkKitIdExists(kitId);
        if (!kitIdExists) {
            throw new CommonException("当前套装号不存在");
        }
        Map<Long, BomSubMaterialForm> subMaterialMap = subList.stream().collect(Collectors.toMap(BomSubMaterialForm::getMaterialId, Function.identity(), (v1, v2) -> v2));
        if (subMaterialMap.size() != subList.size()) {
            throw new CommonException("当前子物料列表存在重复物料");
        }
        // 检查当前物料是否全部包含在指定套装号中
        Set<Long> materialIdSet = subMaterialMap.keySet();
        boolean isAllInKit = kitDetailService.checkAllMaterialInKit(materialIdSet, kitId);
        if (!isAllInKit) {
            throw new CommonException("当前物料不全部包含在指定套装号中");
        }
        List<PackingVersionEntity> currentMaterialAllAvailablePackingVersions = packingVersionService.getAllAvailablePackingVersionByMaterialIds(materialIdSet);
        Map<Long, List<PackingVersionEntity>> groupByMaterialIdMap = currentMaterialAllAvailablePackingVersions.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
        Map<String, List<PackingVersionEntity>> groupByMaterialIdAndKitNumberAndMainVersionMap = currentMaterialAllAvailablePackingVersions.stream().collect(Collectors.groupingBy(e -> e.getMaterialId() + "" + e.getKitNumber() + e.getMainVersion()));
        int size = 1;
        for (List<PackingVersionEntity> value : groupByMaterialIdAndKitNumberAndMainVersionMap.values()) {
            size *= value.size();
        }
        List<BomAddFirstStepResultVO> resultVOList = new ArrayList<>(size);
        for (Map.Entry<Long, List<PackingVersionEntity>> entry : groupByMaterialIdMap.entrySet()) {
            Long currentMaterial = entry.getKey();
            // todo 明天继续
            log.info("currentMaterial: {}", currentMaterial);
        }
        return resultVOList;
    }
}
