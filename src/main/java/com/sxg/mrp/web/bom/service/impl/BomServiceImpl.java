package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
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
    private UserService userService;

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
}
