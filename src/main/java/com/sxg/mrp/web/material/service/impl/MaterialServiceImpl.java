package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.sxg.common.CursorResult;
import com.sxg.common.PageResult;
import com.sxg.common.Result;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.GatewayHelper;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.vo.GsMaterialVO;
import com.sxg.mrp.vo.GsTableResult;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.entity.MaterialTypeEntity;
import com.sxg.mrp.web.material.enums.MaterialBaseTypeCode;
import com.sxg.mrp.web.material.form.KeywordCursorForm;
import com.sxg.mrp.web.material.form.MaterialPageForm;
import com.sxg.mrp.web.material.form.KeywordQueryForm;
import com.sxg.mrp.web.material.form.ProductQueryForm;
import com.sxg.mrp.web.material.mapper.MaterialMapper;
import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.service.MaterialTypeService;
import com.sxg.mrp.web.material.vo.MaterialProductVO;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import com.sxg.mrp.web.material.vo.MaterialVO;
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
 * @date: 2025/9/19 16:27
 */
@Slf4j
@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, MaterialEntity> implements MaterialService {

    @Resource
    private GatewayHelper gatewayHelper;

    @Resource
    private MaterialTypeService materialTypeService;

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void syncFromGS() {
        log.info("开始同步GS物料数据");
        try {
            Result<GsTableResult<GsMaterialVO>> gsTableResultResult = gatewayHelper.sendPostRequest("gs/cwbase/ossi/wapi/ossi_opendata/getAllmaterials", null, new TypeReference<>() {
            }, null);
            if (gsTableResultResult == null) {
                throw new CommonException("获取GS物料数据失败，返回结果为空");
            }
            GsTableResult<GsMaterialVO> gsTableData = gsTableResultResult.getData();
            if (gsTableData == null) {
                throw new CommonException("获取GS物料数据失败，数据为空");
            }
            List<GsMaterialVO> gsMaterialVOList = gsTableData.getTable();
            if (gsMaterialVOList == null || gsMaterialVOList.isEmpty()) {
                throw new CommonException("获取GS物料数据失败，数据列表为空");
            }
            List<MaterialTypeEntity> allMaterialType = materialTypeService.list();
            Map<String, Long> typeCodeIdMap = allMaterialType.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode())).collect(Collectors.toMap(MaterialTypeEntity::getCode, MaterialTypeEntity::getId, (v1, v2) -> v2));
            List<MaterialEntity> all = this.list();
            Map<String, MaterialEntity> localCodeMap = all.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getMaterialCode())).collect(Collectors.toMap(MaterialEntity::getMaterialCode, Function.identity(), (v1, v2) -> v2));
            Map<String, GsMaterialVO> gsCodeMap = new HashMap<>();
            List<MaterialEntity> insertList = new ArrayList<>();
            List<MaterialEntity> updateList = new ArrayList<>();
            for (GsMaterialVO gsMaterialVO : gsMaterialVOList) {
                if (gsMaterialVO == null || StringUtils.isBlank(gsMaterialVO.getMaterialCode())) {
                    continue;
                }
                String materialCode = gsMaterialVO.getMaterialCode();
                gsCodeMap.put(materialCode, gsMaterialVO);
                MaterialEntity materialEntity = localCodeMap.get(materialCode);
                if (materialEntity == null) {
                    // 新增
                    MaterialEntity insertEntity = CglibBeanUtils.copy(gsMaterialVO, MaterialEntity::new);
                    insertEntity.setStatus("0".equals(gsMaterialVO.getStatus()));
                    Long materialTypeId = typeCodeIdMap.get(gsMaterialVO.getMaterialTypeCode());
                    insertEntity.setMaterialType(materialTypeId);
                    insertEntity.setChannelingFlag("1".equals(gsMaterialVO.getChannelingFlag()));
                    insertList.add(insertEntity);
                    continue;
                }
                // 更新
                MaterialEntity updateEntity = this.compareAndUpdate(materialEntity, gsMaterialVO, typeCodeIdMap);
                if (updateEntity != null) {
                    updateList.add(updateEntity);
                }
            }
            List<Long> deleteIdList = all.stream().filter(e -> e != null && !gsCodeMap.containsKey(e.getMaterialCode())).map(MaterialEntity::getId).toList();
            if (!insertList.isEmpty()) {
                this.saveBatch(insertList);
                log.info("同步GS物料数据，新增物料数量：{}", insertList.size());
            }
            if (!updateList.isEmpty()) {
                this.updateBatchById(updateList);
                log.info("同步GS物料数据，更新物料数量：{}", updateList.size());
            }
            if (!deleteIdList.isEmpty()) {
                this.removeByIds(deleteIdList);
                log.info("同步GS物料数据，删除本地物料数量：{}", deleteIdList.size());
            }
            log.info("同步GS物料数据完成");
        } catch (Exception e) {
            log.error("同步GS物料数据失败", e);
            throw new CommonException("同步GS物料数据失败：" + e.getMessage(), e);
        }
    }

    private MaterialEntity compareAndUpdate(MaterialEntity localEntity, GsMaterialVO gsMaterialVO, Map<String, Long> typeCodeIdMap) {
        MaterialEntity updatedEntity = new MaterialEntity();
        updatedEntity.setId(localEntity.getId());
        updatedEntity.setVersion(localEntity.getVersion());
        boolean needUpdate = false;
        if (!StringUtils.equals(localEntity.getMaterialName(), gsMaterialVO.getMaterialName())) {
            updatedEntity.setMaterialName(gsMaterialVO.getMaterialName());
            needUpdate = true;
        }
        Long newTypeId = typeCodeIdMap.get(gsMaterialVO.getMaterialTypeCode());
        if (!Objects.equals(newTypeId, localEntity.getMaterialType())) {
            updatedEntity.setMaterialType(newTypeId);
            needUpdate = true;
        }
        if (!StringUtils.equals(localEntity.getMaterialSpec(), gsMaterialVO.getMaterialSpec())) {
            updatedEntity.setMaterialSpec(gsMaterialVO.getMaterialSpec());
            needUpdate = true;
        }
        if (!StringUtils.equals(localEntity.getMnemonicCode(), gsMaterialVO.getMnemonicCode())) {
            updatedEntity.setMnemonicCode(gsMaterialVO.getMnemonicCode());
            needUpdate = true;
        }
        boolean gsStatus = "0".equals(gsMaterialVO.getStatus());
        if (!Objects.equals(localEntity.getStatus(), gsStatus)) {
            updatedEntity.setStatus(gsStatus);
            needUpdate = true;
        }
        String unitName = gsMaterialVO.getUnitName();
        if (!StringUtils.equals(localEntity.getUnitName(), unitName)) {
            updatedEntity.setUnitName(unitName);
            needUpdate = true;
        }
        BigDecimal unitWeight = localEntity.getUnitWeight();
        BigDecimal gsMaterialVOUnitWeight = gsMaterialVO.getUnitWeight();
        if (unitWeight != null && gsMaterialVOUnitWeight != null) {
            if (unitWeight.compareTo(gsMaterialVOUnitWeight) != 0) {
                updatedEntity.setUnitWeight(gsMaterialVOUnitWeight);
                needUpdate = true;
            }
        } else if (unitWeight == null && gsMaterialVOUnitWeight != null) {
            updatedEntity.setUnitWeight(gsMaterialVOUnitWeight);
            needUpdate = true;
        } else if (unitWeight != null) {
            updatedEntity.setUnitWeight(null);
            needUpdate = true;
        }
        boolean gsChannelingFlag = "1".equals(gsMaterialVO.getChannelingFlag());
        if (!Objects.equals(localEntity.getChannelingFlag(), gsChannelingFlag)) {
            updatedEntity.setChannelingFlag(gsChannelingFlag);
            needUpdate = true;
        }
        BigDecimal overflowPercentage = localEntity.getOverflowPercentage();
        BigDecimal gsMaterialVOOverflowPercentage = gsMaterialVO.getOverflowPercentage();
        if (overflowPercentage != null && gsMaterialVOOverflowPercentage != null) {
            if (overflowPercentage.compareTo(gsMaterialVOOverflowPercentage) != 0) {
                updatedEntity.setOverflowPercentage(gsMaterialVOOverflowPercentage);
                needUpdate = true;
            }
        } else if (overflowPercentage == null && gsMaterialVOOverflowPercentage != null) {
            updatedEntity.setOverflowPercentage(gsMaterialVOOverflowPercentage);
            needUpdate = true;
        } else if (overflowPercentage != null) {
            updatedEntity.setOverflowPercentage(null);
            needUpdate = true;
        }
        BigDecimal deliveryOverflowPercentage = localEntity.getDeliveryOverflowPercentage();
        BigDecimal gsMaterialVODeliveryOverflowPercentage = gsMaterialVO.getDeliveryOverflowPercentage();
        if (deliveryOverflowPercentage != null && gsMaterialVODeliveryOverflowPercentage != null) {
            if (deliveryOverflowPercentage.compareTo(gsMaterialVODeliveryOverflowPercentage) != 0) {
                updatedEntity.setDeliveryOverflowPercentage(gsMaterialVODeliveryOverflowPercentage);
                needUpdate = true;
            }
        } else if (deliveryOverflowPercentage == null && gsMaterialVODeliveryOverflowPercentage != null) {
            updatedEntity.setDeliveryOverflowPercentage(gsMaterialVODeliveryOverflowPercentage);
            needUpdate = true;
        } else if (deliveryOverflowPercentage != null) {
            updatedEntity.setDeliveryOverflowPercentage(null);
            needUpdate = true;
        }
        BigDecimal retailPrice = localEntity.getRetailPrice();
        BigDecimal gsMaterialVORetailPrice = gsMaterialVO.getRetailPrice();
        if (retailPrice != null && gsMaterialVORetailPrice != null) {
            if (retailPrice.compareTo(gsMaterialVORetailPrice) != 0) {
                updatedEntity.setRetailPrice(gsMaterialVORetailPrice);
                needUpdate = true;
            }
        } else if (retailPrice == null && gsMaterialVORetailPrice != null) {
            updatedEntity.setRetailPrice(gsMaterialVORetailPrice);
            needUpdate = true;
        } else if (retailPrice != null) {
            updatedEntity.setRetailPrice(null);
            needUpdate = true;
        }
        if (!StringUtils.equals(localEntity.getOriginPlace(), gsMaterialVO.getOriginPlace())) {
            updatedEntity.setOriginPlace(gsMaterialVO.getOriginPlace());
            needUpdate = true;
        }
        return  needUpdate ? updatedEntity : null;
    }

    /**
     * 根据物料编码列表获取物料信息
     * @param materialCodes 物料编码列表
     * @return 物料信息列表
     */
    @Override
    public List<MaterialEntity> listByMaterialCodes(Collection<String> materialCodes) {
        if (materialCodes == null || materialCodes.isEmpty()) {
            return Collections.emptyList();
        }
        return this.lambdaQuery().in(MaterialEntity::getMaterialCode, materialCodes).list();
    }

    /**
     * 分页获取物料基础信息
     * @param materialPageForm 物料分页查询表单
     * @return 物料基础信息分页结果
     */
    @Override
    public PageResult<MaterialVO> getMaterialBasicInfoPage(MaterialPageForm materialPageForm) {
        LambdaQueryWrapper<MaterialEntity> queryWrapper = Wrappers.lambdaQuery(MaterialEntity.class);
        Integer pageIndex = materialPageForm.getPageIndex();
        Integer pageSize = materialPageForm.getPageSize();
        String materialName = materialPageForm.getMaterialName();
        String materialCode = materialPageForm.getMaterialCode();
        Long materialType = materialPageForm.getMaterialType();
        if (StringUtils.isNotBlank(materialName)) {
            queryWrapper.like(MaterialEntity::getMaterialName, materialName);
        }
        if (StringUtils.isNotBlank(materialCode)) {
            queryWrapper.eq(MaterialEntity::getMaterialCode, materialCode);
        }
        if (materialType != null) {
            queryWrapper.eq(MaterialEntity::getMaterialType, materialType);
        }
        Page<MaterialEntity> pageResult = this.page(new Page<>(pageIndex, pageSize), queryWrapper);
        List<MaterialEntity> records = pageResult.getRecords();
        if (records.isEmpty()) {
            return PageResult.buildPage(pageIndex, pageSize, pageResult.getTotal(), Collections.emptyList());
        }
        Set<Long> materialTypeSet = records.stream().map(MaterialEntity::getMaterialType).collect(Collectors.toSet());
        Map<Long, String> materialTypeIdNameMap = materialTypeService.getMaterialTypeNameMapByIds(materialTypeSet);
        List<MaterialVO>  result = new ArrayList<>(records.size());
        for (MaterialEntity materialEntity : records) {
            MaterialVO materialVO = CglibBeanUtils.copy(materialEntity, MaterialVO::new);
            String materialTypeName = materialTypeIdNameMap.get(materialEntity.getMaterialType());
            materialVO.setMaterialType(materialTypeName);
            result.add(materialVO);
        }
        return PageResult.buildPage(pageIndex, pageSize, pageResult.getTotal(), result);
    }

    /**
     * 分页获取产成品信息
     * @param queryForm 产成品查询表单
     * @return 产成品信息分页结果
     */
    @Override
    public PageResult<MaterialProductVO> getMaterialProductPage(ProductQueryForm queryForm) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        String code = queryForm.getCode();
        String name = queryForm.getName();
        String spec = queryForm.getSpec();
        Page<MaterialProductVO> page = new Page<>(pageIndex, pageSize);
        List<MaterialProductVO> pageResult = this.baseMapper.selectMaterialProduct(page, code, name, spec, queryForm.getMaterialType());
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), pageResult);
    }

    /**
     * 分页获取产成品物料信息（简易结果）
     * @param queryForm 产成品物料查询表单
     * @param baseTypeCode 物料分类编码例如：04的是包材，06的是成品
     * @return 产成品物料信息分页结果
     */
    @Override
    public PageResult<MaterialSimpleVO> getBasicTypeMaterialPage(KeywordQueryForm queryForm, String baseTypeCode) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        String keyword = queryForm.getKeyword();
        Page<MaterialSimpleVO> page = new Page<>(pageIndex, pageSize);
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectSimpleMaterialProduct(page, keyword, baseTypeCode);
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), pageResult);
    }

    /**
     * 判断是否是产成品
     * @param materialId 物料ID
     * @return 是否是产成品
     */
    @Override
    public boolean isProduction(Long materialId) {
        LambdaQueryWrapper<MaterialEntity> queryWrapper = Wrappers.lambdaQuery(MaterialEntity.class);
        queryWrapper.select(MaterialEntity::getMaterialType);
        queryWrapper.eq(MaterialEntity::getId, materialId);
        MaterialEntity materialEntity = this.getOne(queryWrapper, false);
        if (materialEntity != null && materialEntity.getMaterialType() != null) {
            String materialTypeCOde = materialTypeService.getMaterialTypeCodeById(materialEntity.getMaterialType());
            return StringUtils.startsWith(materialTypeCOde, MaterialBaseTypeCode.PRODUCTION.getCode());
        }
        return false;
    }

    /**
     * 判断是否是所有包材
     * @param materialIds 物料ID列表
     * @return 是否是所有包材
     */
    @Override
    public boolean isAllPacking(List<Long> materialIds) {
        if (materialIds == null || materialIds.isEmpty()) {
            return false;
        }
        LambdaQueryWrapper<MaterialEntity> queryWrapper = Wrappers.lambdaQuery(MaterialEntity.class);
        queryWrapper.select(MaterialEntity::getMaterialType);
        queryWrapper.in(MaterialEntity::getId, materialIds);
        List<MaterialEntity> materialEntities = this.list(queryWrapper);
        List<String> materialTypeCodes = materialTypeService.getMaterialTypeCodeByIds(materialEntities.stream().map(MaterialEntity::getMaterialType).distinct().toList());
        String packagingCode = MaterialBaseTypeCode.PACKAGING.getCode();
        return materialTypeCodes.stream().allMatch(code -> code.startsWith(packagingCode));
    }

    /**
     * 判断是否是包材
     * @param materialId 物料ID
     * @return 是否是包材
     */
    @Override
    public boolean isPacking(Long materialId) {
        LambdaQueryWrapper<MaterialEntity> queryWrapper = Wrappers.lambdaQuery(MaterialEntity.class);
        queryWrapper.select(MaterialEntity::getMaterialType);
        queryWrapper.eq(MaterialEntity::getId, materialId);
        MaterialEntity materialEntity = this.getOne(queryWrapper, false);
        if (materialEntity != null && materialEntity.getMaterialType() != null) {
            String materialTypeCOde = materialTypeService.getMaterialTypeCodeById(materialEntity.getMaterialType());
            return StringUtils.startsWith(materialTypeCOde, MaterialBaseTypeCode.PACKAGING.getCode());
        }
        return false;
    }

    /**
     * 根据物料编码取物料信息
      * @param cursorForm 物料编码查询表单
     * @return 物料信息分页结果
     */
    @Override
    public CursorResult<MaterialSimpleVO> getMaterialByCode(KeywordCursorForm cursorForm) {
        Integer pageSize = cursorForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(1, pageSize + 1);
        String materialCode = cursorForm.getKeyword();
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectMaterialByCode(page, materialCode);
        boolean isLastPage = pageResult.size() <= pageSize;
        List<MaterialSimpleVO> result = pageResult.subList(0, pageSize);
        return CursorResult.buildData(result.getLast().getId(), isLastPage, result);
    }

    /**
     * 根据物料名称取物料信息
     * @param cursorForm 物料名称查询表单
     * @return 物料信息分页结果
     */
    @Override
    public CursorResult<MaterialSimpleVO> getMaterialByName(KeywordCursorForm cursorForm) {
        Integer pageSize = cursorForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(1, pageSize + 1);
        String materialName = cursorForm.getKeyword();
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectMaterialByName(page, materialName);
        boolean isLastPage = pageResult.size() <= pageSize;
        List<MaterialSimpleVO> result = pageResult.subList(0, pageSize);
        return CursorResult.buildData(result.getLast().getId(), isLastPage, result);
    }

    /**
     * 根据物料规格取物料信息
     * @param cursorForm 物料规格查询表单
     * @return 物料信息分页结果
     */
    @Override
    public CursorResult<MaterialSimpleVO> getMaterialBySpec(KeywordCursorForm cursorForm) {
        Integer pageSize = cursorForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(1, pageSize + 1);
        String materialSpec = cursorForm.getKeyword();
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectMaterialBySpec(page, materialSpec);
        boolean isLastPage = pageResult.size() <= pageSize;
        List<MaterialSimpleVO> result = pageResult.subList(0, pageSize);
        return CursorResult.buildData(result.getLast().getId(), isLastPage, result);
    }

    /**
     * 根据物料编码取产成品信息
     * @param cursorForm 物料编码查询表单
     * @return 产成品信息分页结果
     */
    @Override
    public CursorResult<MaterialSimpleVO> getProductionByCode(KeywordCursorForm cursorForm) {
        Integer pageSize = cursorForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(1, pageSize + 1);
        String materialCode = cursorForm.getKeyword();
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectProductionByCode(page, materialCode);
        boolean isLastPage = pageResult.size() <= pageSize;
        List<MaterialSimpleVO> result = pageResult.subList(0, pageSize);
        return CursorResult.buildData(result.getLast().getId(), isLastPage, result);
    }

    /**
     * 根据物料名称取产成品信息
     * @param cursorForm 物料名称查询表单
     * @return 产成品信息分页结果
     */
    @Override
    public CursorResult<MaterialSimpleVO> getProductionByName(KeywordCursorForm cursorForm) {
        Integer pageSize = cursorForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(1, pageSize + 1);
        String materialName = cursorForm.getKeyword();
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectProductionByName(page, materialName);
        boolean isLastPage = pageResult.size() <= pageSize;
        List<MaterialSimpleVO> result = pageResult.subList(0, pageSize);
        return CursorResult.buildData(result.getLast().getId(), isLastPage, result);
    }

    /**
     * 根据物料规格取产成品信息
     * @param cursorForm 物料规格查询表单
     * @return 产成品信息分页结果
     */
    @Override
    public CursorResult<MaterialSimpleVO> getProductionBySpec(KeywordCursorForm cursorForm) {
        Integer pageSize = cursorForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(1, pageSize + 1);
        String materialSpec = cursorForm.getKeyword();
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectProductionBySpec(page, materialSpec);
        boolean isLastPage = pageResult.size() <= pageSize;
        List<MaterialSimpleVO> result = pageResult.subList(0, pageSize);
        return CursorResult.buildData(result.getLast().getId(), isLastPage, result);
    }
}
