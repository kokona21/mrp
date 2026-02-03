package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.sxg.common.Result;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.GatewayHelper;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.vo.GsMaterialSortVO;
import com.sxg.mrp.vo.GsTableResult;
import com.sxg.mrp.web.material.entity.MaterialTypeEntity;
import com.sxg.mrp.web.material.form.MaterialTypeQueryForm;
import com.sxg.mrp.web.material.mapper.MaterialTypeMapper;
import com.sxg.mrp.web.material.service.MaterialTypeService;
import com.sxg.mrp.web.material.vo.MaterialTypeTreeVO;
import com.sxg.mrp.web.material.vo.MaterialTypeVO;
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
        log.info("开始同步GS物料类别数据");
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
            List<MaterialTypeEntity> insertList = new ArrayList<>();
            List<MaterialTypeEntity> updateList = new ArrayList<>();
            for (GsMaterialSortVO gsVO : gsMaterialSortVOList) {
                if (gsVO == null || StringUtils.isBlank(gsVO.getCode())) {
                    continue;
                }
                String code = gsVO.getCode();
                gsCodeMap.put(code, gsVO);
                MaterialTypeEntity localEntity = localCodeMap.get(code);
                if (localEntity == null) {
                    MaterialTypeEntity typeEntity = CglibBeanUtils.copy(gsVO, MaterialTypeEntity::new);
                    typeEntity.setEndLevelFlag("1".equals(gsVO.getEndLevelFlag()));
                    typeEntity.setStatus(Boolean.TRUE);
                    insertList.add(typeEntity);
                    continue;
                }
                MaterialTypeEntity updatedEntity = new MaterialTypeEntity();
                updatedEntity.setId(localEntity.getId());
                updatedEntity.setVersion(localEntity.getVersion());
                boolean needUpdate = false;
                if (!StringUtils.equals(localEntity.getName(), gsVO.getName())) {
                    updatedEntity.setName(gsVO.getName());
                    needUpdate = true;
                }
                if (!Objects.equals(localEntity.getLevel(), gsVO.getLevel())) {
                    updatedEntity.setLevel(gsVO.getLevel());
                    needUpdate = true;
                }
                boolean gsEndLevelFlag = "1".equals(gsVO.getEndLevelFlag());
                if (!Objects.equals(localEntity.getEndLevelFlag(), gsEndLevelFlag)) {
                    updatedEntity.setEndLevelFlag(gsEndLevelFlag);
                    needUpdate = true;
                }
                if (needUpdate) {
                    updateList.add(updatedEntity);
                }
            }
            // 需要删除的数据
            List<Long> delteIdList = all.stream().filter(e -> e != null && !gsCodeMap.containsKey(e.getCode())).map(MaterialTypeEntity::getId).toList();
            if (!delteIdList.isEmpty()) {
                log.info("同步GS物料类别数据，删除本地物料类别数量：{}", delteIdList.size());
                this.removeByIds(delteIdList);
            }
            if (!insertList.isEmpty()) {
                log.info("同步GS物料类别数据，新增本地物料类别数量：{}", insertList.size());
                this.saveBatch(insertList);
            }
            if (!updateList.isEmpty()) {
                log.info("同步GS物料类别数据，更新本地物料类别数量：{}", updateList.size());
                this.updateBatchById(updateList);
            }
            log.info("同步GS物料基础信息数据完成，开始构建物料类别树形结构");
            TreeMap<Integer, List<GsMaterialSortVO>> gsGroupByLevel = gsMaterialSortVOList.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode()) && e.getLevel() != null).collect(Collectors.groupingBy(GsMaterialSortVO::getLevel, TreeMap::new, Collectors.toList()));
            // 构建树形结构
            List<MaterialTypeTreeVO<GsMaterialSortVO>> gsLevelOneTreeList = gsMaterialSortVOList.stream().filter(e -> e != null && Integer.valueOf(1).equals(e.getLevel())).map(e -> {
                MaterialTypeTreeVO<GsMaterialSortVO> treeVO = new MaterialTypeTreeVO<>();
                treeVO.setCode(e.getCode());
                treeVO.setName(e.getName());
                treeVO.setMaterialType(e);
                return treeVO;
            }).toList();
            this.buildGSMaterialTypeTree(gsLevelOneTreeList, gsGroupByLevel);
            //再次查询全部本地物料类别数据
            List<MaterialTypeEntity> materialTypeEntityList = this.list();
            Map<String, MaterialTypeEntity> materialTypeCodeMap = materialTypeEntityList.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode())).collect(Collectors.toMap(MaterialTypeEntity::getCode, Function.identity(), (v1, v2) -> v2));
            // 同步物料类别数据，构建parentId
            List<MaterialTypeEntity> updateParentIdList = new ArrayList<>();
            for (MaterialTypeTreeVO<GsMaterialSortVO> treeVO : gsLevelOneTreeList) {
                this.syncMaterialType(treeVO, materialTypeCodeMap, null, updateParentIdList);
            }
            if (!updateParentIdList.isEmpty()) {
                log.info("同步GS物料类别数据，更新parentId数量：{}", updateParentIdList.size());
                this.updateBatchById(updateParentIdList);
            }
            log.info("同步GS物料类别数据完成");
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
            List<GsMaterialSortVO> currentNextLevel = nextLevelList.stream().filter(e -> e != null && StringUtils.startsWith(e.getMaterialSortPath(), materialType.getMaterialSortPath()) && materialType.getMaterialSortPath().length() + 4 == e.getMaterialSortPath().length()).toList();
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

    private void syncMaterialType(MaterialTypeTreeVO<GsMaterialSortVO> gsTree, Map<String, MaterialTypeEntity> localCodeMap, Long parentId, List<MaterialTypeEntity> updateList) {
        String code = gsTree.getCode();
        MaterialTypeEntity localEntity = localCodeMap.get(code);
        if (localEntity == null) {
            return;
        }
        Long dbParentId = localEntity.getParentId();
        if (!Objects.equals(dbParentId, parentId)) {
            MaterialTypeEntity updatedEntity = new MaterialTypeEntity();
            updatedEntity.setId(localEntity.getId());
            updatedEntity.setVersion(localEntity.getVersion());
            updatedEntity.setParentId(parentId);
            updateList.add(updatedEntity);
        }
        List<MaterialTypeTreeVO<GsMaterialSortVO>> children = gsTree.getChildren();
        if (children == null || children.isEmpty()) {
            return;
        }
        for (MaterialTypeTreeVO<GsMaterialSortVO> childTree : children) {
            this.syncMaterialType(childTree, localCodeMap, localEntity.getId(), updateList);
        }
    }

    /**
     * 根据ids获取物料id - 物料类别名称Map
     * @param ids 物料类别ids
     * @return 物料id-物料类别名称Map
     */
    @Override
    public Map<Long, String> getMaterialTypeNameMapByIds(Collection<Long> ids) {
        List<MaterialTypeEntity> materialTypeEntityList = this.listByIds(ids);
        return materialTypeEntityList.stream().collect(Collectors.toMap(MaterialTypeEntity::getId, MaterialTypeEntity::getName, (v1, v2) -> v2));
    }

    @Override
    public List<MaterialTypeVO> getMaterialType(MaterialTypeQueryForm materialTypeQueryForm, String basicTypeCode) {
        Long id = materialTypeQueryForm.getId();
        if (id != null) {
            // 查询指定节点的子节点
            LambdaQueryWrapper<MaterialTypeEntity> queryWrapper = Wrappers.lambdaQuery(MaterialTypeEntity.class);
            queryWrapper.eq(MaterialTypeEntity::getParentId, id);
            if (StringUtils.isNotBlank(basicTypeCode)) {
                queryWrapper.likeRight(MaterialTypeEntity::getCode, basicTypeCode);
            }
            List<MaterialTypeEntity> materialTypeEntityList = this.list(queryWrapper);
            return CglibBeanUtils.copyList(materialTypeEntityList, MaterialTypeVO::new);
        }
        String name = materialTypeQueryForm.getName();
        if (StringUtils.isBlank(name)) {
            // 查询一级节点 （走到这个分支说明id和name都没有值）
            LambdaQueryWrapper<MaterialTypeEntity> queryWrapper = Wrappers.lambdaQuery(MaterialTypeEntity.class);
            queryWrapper.eq(MaterialTypeEntity::getLevel, 1);
            if (StringUtils.isNotBlank(basicTypeCode)) {
                queryWrapper.likeRight(MaterialTypeEntity::getCode, basicTypeCode);
            }
            List<MaterialTypeEntity> materialTypeEntityList = this.list(queryWrapper);
            return CglibBeanUtils.copyList(materialTypeEntityList, MaterialTypeVO::new);
        }
        // name 不为空 id 为null，模糊查询并构建树形结构
        LambdaQueryWrapper<MaterialTypeEntity> queryWrapper = Wrappers.lambdaQuery(MaterialTypeEntity.class);
        if (StringUtils.isNotBlank(basicTypeCode)) {
            queryWrapper.likeRight(MaterialTypeEntity::getCode, basicTypeCode);
        }
        List<MaterialTypeEntity> all = this.list(queryWrapper);
        List<MaterialTypeVO> allTreeVOList = CglibBeanUtils.copyList(all, MaterialTypeVO::new);
        List<MaterialTypeEntity> allUntreedList = all.stream().filter(e -> StringUtils.isNotBlank(e.getName()) && StringUtils.contains(e.getName(), name)).toList();
        Map<Long, MaterialTypeEntity> materialTypeIdMap = all.stream().collect(Collectors.toMap(MaterialTypeEntity::getId, Function.identity()));
        Map<Long, MaterialTypeVO> treeVoIdMap = allTreeVOList.stream().collect(Collectors.toMap(MaterialTypeVO::getId, Function.identity()));
        Set<Long> needIdSet = new HashSet<>();
        // 构建所有需要的id集合
        for (MaterialTypeEntity matchEntity : allUntreedList) {
            Long currentId = matchEntity.getId();
            needIdSet.add(currentId);
            // 向上查找父节点
            Long parentId = matchEntity.getParentId();
            while (parentId != null) {
                MaterialTypeEntity parentType = materialTypeIdMap.get(parentId);
                if (parentType == null) break;
                needIdSet.add(parentType.getId());
                parentId = parentType.getParentId();
            }
        }
        List<MaterialTypeVO> roots = new ArrayList<>();
        // 构建树形结构
        for (MaterialTypeVO materialTypeVO : allTreeVOList) {
            if (!needIdSet.contains(materialTypeVO.getId())) {
                continue;
            }
            Long parentId = materialTypeVO.getParentId();
            if (parentId == null || !needIdSet.contains(parentId)) {
                // 根节点
                roots.add(materialTypeVO);
                continue;
            }
            MaterialTypeVO parentVO = treeVoIdMap.get(parentId);
            parentVO.getChildren().add(materialTypeVO);
        }
        return roots;
    }

    @Override
    public String getMaterialTypeCodeById(Long id) {
        LambdaQueryWrapper<MaterialTypeEntity> queryWrapper = Wrappers.lambdaQuery(MaterialTypeEntity.class);
        queryWrapper.select(MaterialTypeEntity::getCode);
        queryWrapper.eq(MaterialTypeEntity::getId, id);
        MaterialTypeEntity materialTypeEntity = this.getOne(queryWrapper, false);
        if (materialTypeEntity != null) {
            return materialTypeEntity.getCode();
        }
        return "";
    }

    @Override
    public List<String> getMaterialTypeCodeByIds(List<Long> ids) {
        LambdaQueryWrapper<MaterialTypeEntity> queryWrapper = Wrappers.lambdaQuery(MaterialTypeEntity.class);
        queryWrapper.select(MaterialTypeEntity::getCode);
        queryWrapper.in(MaterialTypeEntity::getId, ids);
        List<MaterialTypeEntity> materialTypeEntities = this.list(queryWrapper);
        return materialTypeEntities.stream().map(MaterialTypeEntity::getCode).toList();
    }
}
