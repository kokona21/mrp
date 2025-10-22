package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.sxg.common.Result;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.GatewayHelper;
import com.sxg.mrp.vo.GsMaterialSortVO;
import com.sxg.mrp.vo.GsTableResult;
import com.sxg.mrp.web.material.entity.MaterialTypeEntity;
import com.sxg.mrp.web.material.mapper.MaterialTypeMapper;
import com.sxg.mrp.web.material.service.MaterialTypeService;
import com.sxg.mrp.web.material.vo.MaterialTypeTreeVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/10/21 14:54
 */
@Slf4j
@Service
public class MaterialTypeServiceImpl extends ServiceImpl<MaterialTypeMapper, MaterialTypeEntity> implements MaterialTypeService {

    @Resource
    private GatewayHelper gatewayHelper;

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void syncFromGS() {
        try {
            Result<GsTableResult<GsMaterialSortVO>> gsTableResultResult = gatewayHelper.sendPostRequest("/gs/cwbase/ossi/wapi/ossi_opendata/GetAllMaterialSorts", null, new TypeReference<>() {
            }, null);
            if (gsTableResultResult == null) {
                throw new CommonException("获取GS物料类别数据失败，返回结果为空");
            }
            GsTableResult<GsMaterialSortVO> gsTableData = gsTableResultResult.getData();
            if (gsTableData == null) {
                throw new CommonException("获取GS物料类别数据失败，数据为空");
            }
            List<GsMaterialSortVO> gsMaterialSortVOList = gsTableData.getTable();
            if (gsMaterialSortVOList == null || gsMaterialSortVOList.isEmpty()) {
                throw new CommonException("获取GS物料类别数据失败，数据列表为空");
            }
            List<MaterialTypeEntity> all = this.list();
            Map<String, MaterialTypeEntity> localCodeMap = all.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode())).collect(Collectors.toMap(MaterialTypeEntity::getCode, Function.identity(), (v1, v2) -> v2));
            Map<String, GsMaterialSortVO> gsCodeMap = new HashMap<>();
            TreeMap<Integer, List<GsMaterialSortVO>> groupByLevel = gsMaterialSortVOList.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode()) && e.getLevel() != null).collect(Collectors.groupingBy(GsMaterialSortVO::getLevel, TreeMap::new, Collectors.toList()));
            Map<Integer, List<MaterialTypeEntity>> localGroupByLevel = all.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode()) && e.getLevel() != null).collect(Collectors.groupingBy(MaterialTypeEntity::getLevel));
            log.info("开始同步GS物料类别数据，共计{}级类别", groupByLevel.size());

        } catch (Exception e) {
            log.error("同步GS物料类别数据失败", e);
            throw new CommonException("同步GS物料类别数据失败：" + e.getMessage(), e);
        }
    }

    private void buildGSMaterialTypeTree(List<MaterialTypeTreeVO<GsMaterialSortVO>> sameLevelSortList, Map<Integer, List<GsMaterialSortVO>> gsLevelMaterialMap) {
        for (MaterialTypeTreeVO<GsMaterialSortVO> treeVO : sameLevelSortList) {
            GsMaterialSortVO materialType = treeVO.getMaterialType();
            Integer level = materialType.getLevel();
            List<GsMaterialSortVO> nextLevelList = gsLevelMaterialMap.get(level + 1);
            if (nextLevelList == null || nextLevelList.isEmpty()) {
                continue;
            }
            List<GsMaterialSortVO> currentNextLevel = nextLevelList.stream().filter(e -> e != null && StringUtils.startsWith(materialType.getMaterialSortPath(), e.getMaterialSortPath()) && materialType.getMaterialSortPath().length() + 4 == e.getMaterialSortPath().length()).toList();
            if (currentNextLevel.isEmpty()) {
                continue;
            }
            List<MaterialTypeTreeVO<GsMaterialSortVO>> children = new ArrayList<>(currentNextLevel.size());
            for (GsMaterialSortVO gsMaterialSortVO : currentNextLevel) {
                MaterialTypeTreeVO<GsMaterialSortVO> childTreeVO = new MaterialTypeTreeVO<>();
                childTreeVO.setCode(gsMaterialSortVO.getCode());
                childTreeVO.setName(gsMaterialSortVO.getName());
                childTreeVO.setMaterialType(gsMaterialSortVO);
                children.add(childTreeVO);
            }
            treeVO.setChildren(children);
            this.buildGSMaterialTypeTree(children, gsLevelMaterialMap);
        }
    }

    private void buildLocalMaterialTypeTree(List<MaterialTypeTreeVO<MaterialTypeEntity>> sameLevelLocalTypeList, List<MaterialTypeEntity> materialTypeEntityList) {
        for (MaterialTypeTreeVO<MaterialTypeEntity> treeVO : sameLevelLocalTypeList) {
            MaterialTypeEntity materialType = treeVO.getMaterialType();
            Integer level = materialType.getLevel();
            List<MaterialTypeEntity> nextLevel = materialTypeEntityList.stream().filter(e -> e != null && Objects.equals(e.getParentId(), materialType.getId()) && Objects.equals(e.getLevel(), level + 1)).toList();
            //todo 明天继续
        }
    }
}
