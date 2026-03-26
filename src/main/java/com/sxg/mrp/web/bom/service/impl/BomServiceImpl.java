package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.leaf.snowflake.SnowflakeService;
import com.sxg.mrp.enums.EnableStaus;
import com.sxg.mrp.enums.SourceType;
import com.sxg.mrp.form.MaterialUnionQueryForm;
import com.sxg.mrp.form.SourceForm;
import com.sxg.mrp.helper.SourceTypeHelper;
import com.sxg.mrp.vo.SourceOptionKey;
import com.sxg.mrp.vo.SourceVO;
import com.sxg.mrp.web.approval.enums.ApprovalBizType;
import com.sxg.mrp.web.approval.enums.ApprovalOperateType;
import com.sxg.mrp.web.approval.enums.ApprovalStatus;
import com.sxg.mrp.web.approval.form.ApprovalForUpgradeForm;
import com.sxg.mrp.web.approval.service.ApprovalService;
import com.sxg.mrp.web.bom.entity.BomDetailEntity;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.form.*;
import com.sxg.mrp.web.bom.mapper.BomDetailMapper;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomDetailService;
import com.sxg.mrp.web.bom.service.BomFileService;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.*;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.mapper.KitMapper;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.vo.KitSimpleVO;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import com.sxg.mrp.web.user.entity.UserEntity;
import com.sxg.mrp.web.user.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Resource
    private MaterialService materialService;

    @Resource
    private KitService kitService;

    @Resource
    private KitDetailService kitDetailService;

    @Lazy
    @Resource
    private PackingVersionService packingVersionService;

    @Resource
    private SnowflakeService snowflakeService;

    @Resource
    private BomDetailMapper bomDetailMapper;

    @Resource
    private BomFileService bomFileService;

    @Lazy
    @Resource
    private BomDetailService bomDetailService;

    @Resource
    private KitMapper kitMapper;

    @Resource
    private ApprovalService approvalService;

    @Resource
    private SourceTypeHelper sourceTypeHelper;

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
        Map<Integer, List<SourceForm>> sourceFormMap = new HashMap<>();
        for (BomVO bomVO : bomVOList) {
            materialIdSet.add(bomVO.getMaterialId());
            userIdSet.add(bomVO.getCreator());
            userIdSet.add(bomVO.getEditor());
            Long sourceId = bomVO.getSourceId();
            Long destId = bomVO.getSourceDestId();
            if (sourceId != null && destId != null) {
                sourceFormMap.computeIfAbsent(bomVO.getSourceType(), k -> new ArrayList<>()).add(new SourceForm(sourceId, destId));
            }
        }
        List<UserEntity> userEntityList = userService.listByIds(userIdSet);
        Map<Long, String> userIdNameMap = userEntityList.stream().collect(Collectors.toMap(UserEntity::getId, UserEntity::getUsername, (v1, v2) -> v2));
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.in(BomEntity::getMaterialId, materialIdSet);
        List<BomEntity> bomEntityList = this.list(queryWrapper);
        Map<SourceOptionKey, SourceVO> sourceInfoMap = sourceTypeHelper.getSourceInfo(sourceFormMap);
        for (BomVO bomVO : bomVOList) {
            Long materialId = bomVO.getMaterialId();
            LocalDateTime created = bomVO.getCreated();
            bomVO.setHistoricalProductCount((int) bomEntityList.stream().filter(e -> Objects.equals(e.getMaterialId(), materialId) && e.getCreated().isBefore(created)).count());
            bomVO.setCreatorName(userIdNameMap.get(bomVO.getCreator()));
            bomVO.setEditorName(userIdNameMap.get(bomVO.getEditor()));
            Integer sourceType = bomVO.getSourceType();
            Long sourceId = bomVO.getSourceId();
            Long destId = bomVO.getSourceDestId();
            if (sourceType != null && sourceId != null && destId != null) {
                SourceType type = SourceType.of(sourceType);
                SourceVO sourceVO = sourceInfoMap.get(new SourceOptionKey(sourceType, sourceId, destId));
                bomVO.setSourceTypeDesc(type.getDesc());
                bomVO.setSourceVersion(sourceVO.getSourceVersion());
                bomVO.setDestVersion(sourceVO.getDestVersion());
            }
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
    public List<BomCalculateResultVO> addBomFirstStep(BomAddFirstStepForm stepForm) {
        Long kitId = stepForm.getKitId();
        Long materialId = stepForm.getMaterialId();
        List<BomSubMaterialForm> subList = stepForm.getSubList();
        Integer mainVersion = stepForm.getMainVersion();
        if (subList == null || subList.isEmpty()) {
            throw new CommonException("当前子物料列表为空");
        }
        boolean isProduction = materialService.isProduction(materialId);
        if (!isProduction) {
            throw new CommonException("当前物料不是产成品物料，不能添加BOM");
        }
        boolean kitIdExists = kitService.checkKitIdExists(kitId);
        if (!kitIdExists) {
            throw new CommonException("当前套装号不存在");
        }
        boolean mainVersionExists = this.checkMainVersionExists(materialId, mainVersion);
        if (mainVersionExists) {
            throw new CommonException("当前主版本已存在");
        }
        Map<Long, BomSubMaterialForm> subMaterialMap = subList.stream().collect(Collectors.toMap(BomSubMaterialForm::getMaterialId, Function.identity(), (v1, v2) -> v2));
        if (subMaterialMap.size() != subList.size()) {
            throw new CommonException("当前子物料列表存在重复物料");
        }
        Set<Long> materialIdSet = subMaterialMap.keySet();
        // 查询物料
        List<MaterialEntity> materialList = materialService.listByIds(materialIdSet);
        Map<Long, MaterialEntity> materialIdMap = materialList.stream().collect(Collectors.toMap(MaterialEntity::getId, Function.identity(), (v1, v2) -> v2));
        // 检查当前物料是否全部包含在指定套装号中
        boolean isAllInKit = kitDetailService.checkAllMaterialInKit(materialIdSet, kitId);
        if (!isAllInKit) {
            throw new CommonException("当前物料不全部包含在指定套装号中");
        }
        // 获取当前套装号下所有物料的可用包材版本
        List<PackingVersionEntity> currentKitMaterialAllAvailablePackingVersions = packingVersionService.getAllAvailablePackingVersionByKitAndMaterialIds(kitId, materialIdSet);
        // 按物料分组
        Map<Long, List<PackingVersionEntity>> groupByMaterialIdMap = currentKitMaterialAllAvailablePackingVersions.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
        List<List<MaterialPackingOption>> dimensions = new ArrayList<>();
        // 对子物料列表按物料id排序，以保证每次生成的组合顺序一致
        subList.sort(Comparator.comparing(BomSubMaterialForm::getMaterialId));
        for (BomSubMaterialForm subMaterialForm : subList) {
            Long subMaterialId = subMaterialForm.getMaterialId();
            List<PackingVersionEntity> vessionList = groupByMaterialIdMap.get(subMaterialId);
            if (vessionList == null || vessionList.isEmpty()) {
                throw new CommonException("物料：" + subMaterialId + "不存在可用的包材版本");
            }
            List<MaterialPackingOption> options = buildMaterialOptions(vessionList);
            if (options.isEmpty()) {
                throw new CommonException("物料：" + subMaterialId + "不存在可用的包材组合");
            }
            dimensions.add(options);
        }
        int size = 1;
        for (List<MaterialPackingOption> options : dimensions) {
            size *= options.size();
        }
        // 生成所有组合，即笛卡尔积
        List<List<MaterialPackingOption>> combinations = new ArrayList<>(size);
        this.backtrack(dimensions, 0, new ArrayList<>(), combinations);
        // 转换返回结果
        List<BomCalculateResultVO> result = new ArrayList<>(combinations.size());
        int subVersion = 1;
        LocalDate now = LocalDate.now();
        LocalDate threeYearsLater = now.plusYears(3L);
        for (List<MaterialPackingOption> combination : combinations) {
            BomCalculateResultVO resultVO = this.buildBomAddFirstStepResultVO(combination, mainVersion, subVersion, now, threeYearsLater, materialIdMap, subMaterialMap);
            result.add(resultVO);
            subVersion++;
        }
        return result;
    }

    /**
     * 检查主版本是否存在
     * @param materialId 物料主键id
     * @param mainVersion 主版本
     * @return 是否存在
     */
    private boolean checkMainVersionExists(Long materialId, Integer mainVersion) {
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.eq(BomEntity::getMaterialId, materialId);
        queryWrapper.eq(BomEntity::getMainVersion, mainVersion);
        queryWrapper.last("limit 1");
        return this.exists(queryWrapper);
    }

    /**
     * 构建物料包材选项
     * @param versionList 包材版本列表
     * @return 物料包材选项列表
     */
    private List<MaterialPackingOption> buildMaterialOptions(List<PackingVersionEntity> versionList) {
        Map<PackingOptionKey, List<PackingVersionEntity>> optionMap = versionList.stream().collect(Collectors.groupingBy(e -> new PackingOptionKey(e.getMaterialId(), e.getKitNumber(), e.getMainVersion())));
        List<MaterialPackingOption> options = new ArrayList<>(optionMap.size());
        for (Map.Entry<PackingOptionKey, List<PackingVersionEntity>> entry : optionMap.entrySet()) {
            PackingOptionKey key = entry.getKey();
            MaterialPackingOption option = new MaterialPackingOption();
            option.setMaterialId(key.materialId());
            option.setKitNumber(key.kitNumber());
            option.setMainVersion(key.mainVersion());
            option.setVersionList(entry.getValue());
            options.add(option);
        }
        options.sort(Comparator.comparing(MaterialPackingOption::getKitNumber).thenComparing(MaterialPackingOption::getMainVersion));
        return options;
    }

    /**
     * 回溯法生成所有组合
     * @param dimensions 维度列表
     * @param index 当前维度索引
     * @param currentPath 当前路径
     * @param result 结果列表
     */
    private void backtrack(List<List<MaterialPackingOption>> dimensions, int index, List<MaterialPackingOption> currentPath, List<List<MaterialPackingOption>> result) {
        if (index == dimensions.size()) {
            result.add(new ArrayList<>(currentPath));
            return;
        }
        List<MaterialPackingOption> currentOptions = dimensions.get(index);
        for (MaterialPackingOption currentOption : currentOptions) {
            currentPath.add(currentOption);
            backtrack(dimensions, index + 1, currentPath, result);
            currentPath.removeLast();
        }
    }

    /**
     * 构建BOM添加第一步结果VO
     * 一条 combination 生成一个 BOM；这个 BOM 用统一的 BOM 主版本和递增的 BOM 子版本标识；其明细由该组合中每个物料选中的包材主版本下的全部包材子版本展开而成。
     * @param combination 组合
     * @return BOM添加第一步结果VO
     */
    private BomCalculateResultVO buildBomAddFirstStepResultVO(List<MaterialPackingOption> combination, int mainVersion, int subVersion, LocalDate enableDate, LocalDate disableDate, Map<Long, MaterialEntity> materialIdMap, Map<Long, BomSubMaterialForm> subMaterialMap) {
        BomCalculateResultVO result = new BomCalculateResultVO();
        result.setMainVersion(mainVersion);
        result.setSubVersion(subVersion);
        result.setEnableDate(enableDate);
        result.setDisableDate(disableDate);
        List<BomAddFirstStepDetailResultVO> details = new ArrayList<>(combination.size() << 2);
        for (MaterialPackingOption option : combination) {
            Long materialId = option.getMaterialId();
            Integer kitNumber = option.getKitNumber();
            Integer packingMainVersion = option.getMainVersion();
            MaterialEntity material = materialIdMap.get(materialId);
            List<PackingVersionEntity> versionList = option.getVersionList();
            BomSubMaterialForm bomSubMaterialForm = subMaterialMap.get(materialId);
            for (PackingVersionEntity packingVersionEntity : versionList) {
                BomAddFirstStepDetailResultVO detail = new BomAddFirstStepDetailResultVO();
                detail.setMaterialId(materialId);
                detail.setVersionId(packingVersionEntity.getId());
                detail.setMaterialName(material.getMaterialName());
                detail.setMaterialCode(material.getMaterialCode());
                detail.setMaterialSpec(material.getMaterialSpec());
                detail.setUnitName(material.getUnitName());
                detail.setParentQuantity(bomSubMaterialForm.getParentQuantity());
                detail.setChildQuantity(bomSubMaterialForm.getChildQuantity());
                detail.setKitNumber(kitNumber);
                detail.setMainVersion(packingMainVersion);
                detail.setSubVersion(packingVersionEntity.getSubVersion());
                detail.setEnableDate(packingVersionEntity.getEnableDate());
                detail.setDisableDate(packingVersionEntity.getDisableDate());
                detail.setEnableStatus(EnableStaus.calculateStatus(packingVersionEntity.getEnableDate(), packingVersionEntity.getDisableDate()).getCode());
                details.add(detail);
            }
        }
        result.setDetails(details);
        return result;
    }

    /**
     * 添加BOM预检查
     * @param previewForm 添加BOM预检查表单
     */
    @Override
    public void addBomPreviewCheck(BomAddBomPreviewForm previewForm) {
        Long materialId = previewForm.getMaterialId();
        Integer mainVersion = previewForm.getMainVersion();
        boolean exists = this.checkMainVersionExists(materialId, mainVersion);
        if (exists) {
            throw new CommonException("主版本已存在");
        }
    }

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void addBom(BomAddForm addForm) {
        Long kitId = addForm.getKitId();
        Long materialId = addForm.getMaterialId();
        List<BomSubMaterialForm> subList = addForm.getSubList();
        Integer mainVersion = addForm.getMainVersion();
        if (subList == null || subList.isEmpty()) {
            throw new CommonException("当前子物料列表为空");
        }
        boolean isProduction = materialService.isProduction(materialId);
        if (!isProduction) {
            throw new CommonException("当前物料不是产成品物料，不能添加BOM");
        }
        boolean kitIdExists = kitService.checkKitIdExists(kitId);
        if (!kitIdExists) {
            throw new CommonException("当前套装号不存在");
        }
        boolean mainVersionExists = this.checkMainVersionExists(materialId, mainVersion);
        if (mainVersionExists) {
            throw new CommonException("当前主版本已存在");
        }
        Map<Long, BomSubMaterialForm> subMaterialMap = subList.stream().collect(Collectors.toMap(BomSubMaterialForm::getMaterialId, Function.identity(), (v1, v2) -> v2));
        if (subMaterialMap.size() != subList.size()) {
            throw new CommonException("当前子物料列表存在重复物料");
        }
        Set<Long> materialIdSet = subMaterialMap.keySet();
        // 检查当前物料是否全部包含在指定套装号中
        boolean isAllInKit = kitDetailService.checkAllMaterialInKit(materialIdSet, kitId);
        if (!isAllInKit) {
            throw new CommonException("当前物料不全部包含在指定套装号中");
        }
        // 获取当前套装号下所有物料的可用包材版本
        List<PackingVersionEntity> currentKitMaterialAllAvailablePackingVersions = packingVersionService.getAllAvailablePackingVersionByKitAndMaterialIds(kitId, materialIdSet);
        // 按物料分组
        Map<Long, List<PackingVersionEntity>> groupByMaterialIdMap = currentKitMaterialAllAvailablePackingVersions.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
        List<List<MaterialPackingOption>> dimensions = new ArrayList<>();
        // 对子物料列表按物料id排序，以保证每次生成的组合顺序一致
        subList.sort(Comparator.comparing(BomSubMaterialForm::getMaterialId));
        for (BomSubMaterialForm subMaterialForm : subList) {
            Long subMaterialId = subMaterialForm.getMaterialId();
            List<PackingVersionEntity> vessionList = groupByMaterialIdMap.get(subMaterialId);
            if (vessionList == null || vessionList.isEmpty()) {
                throw new CommonException("物料：" + subMaterialId + "不存在可用的包材版本");
            }
            List<MaterialPackingOption> options = buildMaterialOptions(vessionList);
            if (options.isEmpty()) {
                throw new CommonException("物料：" + subMaterialId + "不存在可用的包材组合");
            }
            dimensions.add(options);
        }
        int size = 1;
        for (List<MaterialPackingOption> options : dimensions) {
            size *= options.size();
        }
        // 生成所有组合，即笛卡尔积
        List<List<MaterialPackingOption>> combinations = new ArrayList<>(size);
        this.backtrack(dimensions, 0, new ArrayList<>(), combinations);
        List<BomEntity> insertList = new ArrayList<>(size);
        // 构建BOM详情列表
        List<BomDetailEntity> bomDetailList = new ArrayList<>(size << 1);
        List<BomAddRetainForm> retainList = addForm.getRetainList();
        Map<Integer, BomAddRetainForm> retainMap = retainList.stream().collect(Collectors.toMap(BomAddRetainForm::getSubVersion, Function.identity(), (v1, v2) -> v2));
        int subVersion = 1;
        int realSubVersion = 1;
        LocalDateTime approvalTime = LocalDateTime.now();
        List<ApprovalForUpgradeForm> approvalList = new ArrayList<>(combinations.size());
        List<Long> bomIds = new ArrayList<>(combinations.size());
        for (List<MaterialPackingOption> combination : combinations) {
            BomAddRetainForm retainForm = retainMap.get(subVersion);
            Boolean retain = retainForm.getRetain();
            subVersion++;
            if (!retain) {
                continue;
            }
            LocalDate enableDate = retainForm.getEnableDate();
            LocalDate disableDate = retainForm.getDisableDate();
            long id = snowflakeService.getId();
            long approvalId = snowflakeService.getId();
            bomIds.add(id);
            BomEntity bom = new BomEntity();
            bom.setId(id);
            bom.setMaterialId(materialId);
            bom.setMainVersion(mainVersion);
            bom.setSubVersion(realSubVersion++);
            bom.setKitId(kitId);
            bom.setEnableDate(enableDate);
            bom.setDisableDate(disableDate);
            bom.setEnableStatus(EnableStaus.calculateStatus(enableDate, disableDate).getCode());
            bom.setDescription(addForm.getDescription());
            bom.setApprovalId(approvalId);
            bom.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
            bom.setLatestApprovalTime(approvalTime);
            insertList.add(bom);
            approvalList.add(new ApprovalForUpgradeForm(ApprovalBizType.BOM_MANAGEMENT, id, ApprovalOperateType.ADD, null, approvalId));
            combination.stream().map(MaterialPackingOption::getVersionList).flatMap(List::stream).forEach(version -> {
                BomSubMaterialForm subMaterialForm = subMaterialMap.get(version.getMaterialId());
                BomDetailEntity bomDetail = new BomDetailEntity();
                bomDetail.setBomId(id);
                bomDetail.setMaterialId(version.getMaterialId());
                bomDetail.setVersionId(version.getId());
                bomDetail.setParentQuantity(subMaterialForm.getParentQuantity());
                bomDetail.setChildQuantity(subMaterialForm.getChildQuantity());
                bomDetailList.add(bomDetail);
            });
        }
        this.saveBatch(insertList);
        approvalService.saveUpgradeApprovalList(approvalList);
        bomDetailMapper.insert(bomDetailList);
        Long fileSessionId = addForm.getFileSessionId();
        if (fileSessionId != null) {
            bomFileService.saveBomFile(bomIds, fileSessionId);
        }
    }

    /**
     * 检查BOM升级
     * @param upgradeForm 升级表单
     * @return 升级结果
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public BomForUpgradeVO checkBomUpgrade(BomUpgradeForm upgradeForm) {
        Long bomId = upgradeForm.getBomId();
        Boolean majorChange = upgradeForm.getMajorChange();
        BomEntity bomEntity = this.getById(bomId);
        if (bomEntity == null) {
            throw new CommonException("当前BOM不存在");
        }
        Long materialId = bomEntity.getMaterialId();
        Long kitId = bomEntity.getKitId();
        MaterialEntity materialEntity = materialService.getById(materialId);
        List<KitSimpleVO> kits = new ArrayList<>();
        int mainVersion = bomEntity.getMainVersion();
        if (!majorChange) {
            KitEntity kitEntity = kitService.getById(kitId);
            kits.add(new KitSimpleVO(kitEntity.getId(), kitEntity.getKitNumber()));
        } else {
            List<KitSimpleVO> unApplyKits = kitMapper.selectUnApplyKitIdAndNumber();
            kits.addAll(unApplyKits);
            //查询最新主版本号
            Integer latestMainVersion = this.getLatestMainVersionByMaterialId(materialId);
            mainVersion = latestMainVersion + 1;
        }
        BomForUpgradeVO upgradeVO = new BomForUpgradeVO();
        upgradeVO.setMaterialName(materialEntity.getMaterialName());
        upgradeVO.setMaterialCode(materialEntity.getMaterialCode());
        upgradeVO.setMaterialSpec(materialEntity.getMaterialSpec());
        upgradeVO.setMainVersion(mainVersion);
        upgradeVO.setKits(kits);
        return upgradeVO;
    }

    private Integer getLatestMainVersionByMaterialId(Long materialId) {
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.select(BomEntity::getMainVersion);
        queryWrapper.eq(BomEntity::getMaterialId, materialId);
        queryWrapper.orderByDesc(BomEntity::getMainVersion);
        queryWrapper.last("limit 1");
        return this.getOne(queryWrapper, false).getMainVersion();
    }

    /**
     * 计算BOM升级
     * @param calculateForm 计算表单
     * @return 计算结果
     */
    @Override
    public List<BomCalculateResultVO> calculateBomForUpgrade(BomUpgradeCalculateForm calculateForm) {
        Long bomId = calculateForm.getBomId();
        Boolean majorChange = calculateForm.getMajorChange();
        BomEntity bomEntity = this.getById(bomId);
        if (bomEntity == null) {
            throw new CommonException("当前BOM不存在");
        }
        List<BomUpgradeDetailForm> details = calculateForm.getDetails();
        Map<Long, List<Long>> unRelatedVersionIdMap = new HashMap<>(details.size());
        Set<Long> upgradeMaterialIdSet = new HashSet<>(details.size());
        Map<Long, BomSubMaterialForm> subMaterialMap = new HashMap<>(details.size());
        for (BomUpgradeDetailForm detail : details) {
            Long materialId = detail.getMaterialId();
            List<Long> versionIds = detail.getVersionIds();
            upgradeMaterialIdSet.add(materialId);
            if (versionIds != null && !versionIds.isEmpty()) {
                unRelatedVersionIdMap.put(materialId, versionIds);
            }
            subMaterialMap.put(materialId, new BomSubMaterialForm(materialId, detail.getParentQuantity(), detail.getChildQuantity()));
        }
        List<MaterialEntity> materialEntityList = materialService.listByIds(upgradeMaterialIdSet);
        Map<Long, MaterialEntity> materialIdMap = materialEntityList.stream().collect(Collectors.toMap(MaterialEntity::getId, Function.identity(), (v1, v2) -> v2));
        Long kitId = bomEntity.getKitId();
        // 构建包材组合
        List<List<MaterialPackingOption>> dimensions = new ArrayList<>();
        if (!majorChange) {
            // 非主要版本变更，查询原有的包材组合，并查出未关联的包材版本，并构建包材组合
            LambdaQueryWrapper<BomDetailEntity> queryWrapper = Wrappers.lambdaQuery(BomDetailEntity.class);
            queryWrapper.eq(BomDetailEntity::getBomId, bomId);
            List<BomDetailEntity> bomDetailEntities = bomDetailMapper.selectList(queryWrapper);
            if (bomDetailEntities.isEmpty()) {
                throw new CommonException("当前BOM不存在BOM明细");
            }
            Set<Long> materialIdSet = new HashSet<>(bomDetailEntities.size());
            for (BomDetailEntity bomDetailEntity : bomDetailEntities) {
                Long materialId = bomDetailEntity.getMaterialId();
                if (!upgradeMaterialIdSet.contains(materialId)) {
                    throw new CommonException("当前bom中缺少物料：" + materialId);
                }
                materialIdSet.add(materialId);
            }
            //根据套装id和物料查询所有可用的包材版本
            List<PackingVersionEntity> allAvailablePackingVersions = packingVersionService.getAllAvailablePackingVersionByKitAndMaterialIds(kitId, materialIdSet);
            List<PackingVersionEntity> unRelatedPackingVersionList = bomDetailService.checkAllUnRelatedPackingVersion(allAvailablePackingVersions);
            Map<Long, List<PackingVersionEntity>> unRealtedPackingGroupByMaterialIdMap = unRelatedPackingVersionList.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
            Map<Long, List<PackingVersionEntity>> origionPackingGroupByMaterialIdMap = allAvailablePackingVersions.stream().filter(e -> !unRealtedPackingGroupByMaterialIdMap.containsKey(e.getMaterialId())).collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
            // 对物料id进行排序，以保证每次生成的组合顺序一致
            List<Long> sortedMaterialIdList = materialIdSet.stream().sorted().toList();
            for (Long materialId : sortedMaterialIdList) {
                // 当前物料未关联的包材版本，只有有未关联的包材版本才参与排列组合，其他的就只有一个（暨当前的bom关联的包材版本）
                List<PackingVersionEntity> currentMaterialUnRelatedVersionList = unRealtedPackingGroupByMaterialIdMap.get(materialId);
                if (currentMaterialUnRelatedVersionList != null && !currentMaterialUnRelatedVersionList.isEmpty()) {
                    // 未关联
                    List<Long> currentIdVersions = unRelatedVersionIdMap.get(materialId);
                    if (currentIdVersions != null && !currentIdVersions.isEmpty()) {
                        // 如果前端选择了自定义的包材版本，则将其过滤出来，参与后续排列组合
                        currentMaterialUnRelatedVersionList = currentMaterialUnRelatedVersionList.stream().filter(e -> currentIdVersions.contains(e.getId())).toList();
                    }
                    List<MaterialPackingOption> options = buildMaterialOptions(currentMaterialUnRelatedVersionList);
                    if (options.isEmpty()) {
                        throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                    }
                    dimensions.add(options);
                } else {
                    // 已关联，查询原来的，应该只有一个参与运算的包材版本
                    List<PackingVersionEntity> currentMaterialOrigionVersionList = origionPackingGroupByMaterialIdMap.get(materialId);
                    if (currentMaterialOrigionVersionList == null || currentMaterialOrigionVersionList.isEmpty()) {
                        throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                    }
                    List<MaterialPackingOption> options = buildMaterialOptions(currentMaterialOrigionVersionList);
                    if (options.isEmpty()) {
                        throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                    }
                    dimensions.add(options);
                }
            }
        } else {
            //重大变更，直接和新增逻辑一致
            Long formKitId = calculateForm.getKitId();
            // 检查当前物料是否全部包含在指定套装号中
            boolean isAllInKit = kitDetailService.checkAllMaterialInKit(upgradeMaterialIdSet, formKitId);
            if (!isAllInKit) {
                throw new CommonException("当前物料不全部包含在指定套装号中");
            }
            // 获取当前套装号下所有物料的可用包材版本
            List<PackingVersionEntity> currentKitMaterialAllAvailablePackingVersions = packingVersionService.getAllAvailablePackingVersionByKitAndMaterialIds(formKitId, upgradeMaterialIdSet);
            // 按物料分组
            Map<Long, List<PackingVersionEntity>> groupByMaterialIdMap = currentKitMaterialAllAvailablePackingVersions.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
            // 对子物料列表按物料id排序，以保证每次生成的组合顺序一致
            List<Long> upgradeMaterialIdList = upgradeMaterialIdSet.stream().sorted().toList();
            for (Long materialId : upgradeMaterialIdList) {
                List<PackingVersionEntity> vessionList = groupByMaterialIdMap.get(materialId);
                if (vessionList == null || vessionList.isEmpty()) {
                    throw new CommonException("物料：" + materialId + "不存在可用的包材版本");
                }
                List<MaterialPackingOption> options = buildMaterialOptions(vessionList);
                if (options.isEmpty()) {
                    throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                }
                dimensions.add(options);
            }
        }
        int size = 1;
        for (List<MaterialPackingOption> dimension : dimensions) {
            size *= dimension.size();
        }
        List<List<MaterialPackingOption>> combinations = new ArrayList<>(size);
        this.backtrack(dimensions, 0, new ArrayList<>(dimensions.size()), combinations);
        int subVersion = 1;
        int mainVersion = bomEntity.getMainVersion();
        if (majorChange) {
            mainVersion = this.getLatestMainVersionByMaterialId(bomEntity.getMaterialId()) + 1; // 获取最新主版本号并加1
        } else {
            subVersion = this.getLatestSubBomVersionByMaterialId(bomEntity.getMaterialId(), bomEntity.getMainVersion()) + 1;
        }
        LocalDate now = LocalDate.now();
        LocalDate threeYearsLater = now.plusYears(3L);
        List<BomCalculateResultVO> result = new ArrayList<>(size);
        for (List<MaterialPackingOption> combination : combinations) {
            BomCalculateResultVO vo = this.buildBomAddFirstStepResultVO(combination, mainVersion, subVersion, now, threeYearsLater, materialIdMap, subMaterialMap);
            result.add(vo);
            subVersion++;
        }
        return result;
    }

    /**
     * 根据物料id和主版本号获取当前bom最子版本号
     * @param materialId 物料id
     * @return 最新版本
     */
    private int getLatestSubBomVersionByMaterialId(Long materialId, Integer mainVersion) {
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.eq(BomEntity::getMaterialId, materialId);
        queryWrapper.eq(BomEntity::getMainVersion, mainVersion);
        queryWrapper.orderByDesc(BomEntity::getSubVersion);
        queryWrapper.last("limit 1");
        BomEntity bomEntity = this.getOne(queryWrapper, false);
        if (bomEntity != null) {
            return bomEntity.getSubVersion();
        }
        throw new CommonException("无法找到当前Bom的最子版本号");
    }

    /**
     * 保存bom升级
     * @param saveForm 保存bom升级表单
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void saveBomUpgrade(BomSaveForm saveForm) {
        Long bomId = saveForm.getBomId();
        Boolean majorChange = saveForm.getMajorChange();
        BomEntity bomEntity = this.getById(bomId);
        if (bomEntity == null) {
            throw new CommonException("当前BOM不存在");
        }
        List<BomUpgradeDetailForm> details = saveForm.getDetails();
        Map<Long, List<Long>> unRelatedVersionIdMap = new HashMap<>(details.size());
        Set<Long> upgradeMaterialIdSet = new HashSet<>(details.size());
        Map<Long, BomUpgradeDetailForm> detailMap = new HashMap<>(details.size());
        for (BomUpgradeDetailForm detail : details) {
            Long materialId = detail.getMaterialId();
            List<Long> versionIds = detail.getVersionIds();
            detailMap.put(materialId, detail);
            upgradeMaterialIdSet.add(materialId);
            if (versionIds != null && !versionIds.isEmpty()) {
                unRelatedVersionIdMap.put(materialId, versionIds);
            }
        }
        Long kitId;
        // 构建包材组合
        List<List<MaterialPackingOption>> dimensions = new ArrayList<>();
        if (!majorChange) {
            kitId = bomEntity.getKitId();
            // 非主要版本变更，查询原有的包材组合，并查出未关联的包材版本，并构建包材组合
            LambdaQueryWrapper<BomDetailEntity> queryWrapper = Wrappers.lambdaQuery(BomDetailEntity.class);
            queryWrapper.eq(BomDetailEntity::getBomId, bomId);
            List<BomDetailEntity> bomDetailEntities = bomDetailMapper.selectList(queryWrapper);
            if (bomDetailEntities.isEmpty()) {
                throw new CommonException("当前BOM不存在BOM明细");
            }
            Set<Long> materialIdSet = new HashSet<>(bomDetailEntities.size());
            for (BomDetailEntity bomDetailEntity : bomDetailEntities) {
                Long materialId = bomDetailEntity.getMaterialId();
                if (!upgradeMaterialIdSet.contains(materialId)) {
                    throw new CommonException("当前bom中缺少物料：" + materialId);
                }
                materialIdSet.add(materialId);
            }
            //根据套装id和物料查询所有可用的包材版本
            List<PackingVersionEntity> allAvailablePackingVersions = packingVersionService.getAllAvailablePackingVersionByKitAndMaterialIds(kitId, materialIdSet);
            List<PackingVersionEntity> unRelatedPackingVersionList = bomDetailService.checkAllUnRelatedPackingVersion(allAvailablePackingVersions);
            Map<Long, List<PackingVersionEntity>> unRealtedPackingGroupByMaterialIdMap = unRelatedPackingVersionList.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
            Map<Long, List<PackingVersionEntity>> origionPackingGroupByMaterialIdMap = allAvailablePackingVersions.stream().filter(e -> !unRealtedPackingGroupByMaterialIdMap.containsKey(e.getMaterialId())).collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
            // 对物料id进行排序，以保证每次生成的组合顺序一致
            List<Long> sortedMaterialIdList = materialIdSet.stream().sorted().toList();
            for (Long materialId : sortedMaterialIdList) {
                // 当前物料未关联的包材版本，只有有未关联的包材版本才参与排列组合，其他的就只有一个（暨当前的bom关联的包材版本）
                List<PackingVersionEntity> currentMaterialUnRelatedVersionList = unRealtedPackingGroupByMaterialIdMap.get(materialId);
                if (currentMaterialUnRelatedVersionList != null && !currentMaterialUnRelatedVersionList.isEmpty()) {
                    // 未关联
                    List<Long> currentIdVersions = unRelatedVersionIdMap.get(materialId);
                    if (currentIdVersions != null && !currentIdVersions.isEmpty()) {
                        // 如果前端选择了自定义的包材版本，则将其过滤出来，参与后续排列组合
                        currentMaterialUnRelatedVersionList = currentMaterialUnRelatedVersionList.stream().filter(e -> currentIdVersions.contains(e.getId())).toList();
                    }
                    List<MaterialPackingOption> options = buildMaterialOptions(currentMaterialUnRelatedVersionList);
                    if (options.isEmpty()) {
                        throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                    }
                    dimensions.add(options);
                } else {
                    // 已关联，查询原来的，应该只有一个参与运算的包材版本
                    List<PackingVersionEntity> currentMaterialOrigionVersionList = origionPackingGroupByMaterialIdMap.get(materialId);
                    if (currentMaterialOrigionVersionList == null || currentMaterialOrigionVersionList.isEmpty()) {
                        throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                    }
                    List<MaterialPackingOption> options = buildMaterialOptions(currentMaterialOrigionVersionList);
                    if (options.isEmpty()) {
                        throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                    }
                    dimensions.add(options);
                }
            }
        } else {
            //重大变更，直接和新增逻辑一致
            kitId = saveForm.getKitId();
            // 检查当前物料是否全部包含在指定套装号中
            boolean isAllInKit = kitDetailService.checkAllMaterialInKit(upgradeMaterialIdSet, kitId);
            if (!isAllInKit) {
                throw new CommonException("当前物料不全部包含在指定套装号中");
            }
            // 获取当前套装号下所有物料的可用包材版本
            List<PackingVersionEntity> currentKitMaterialAllAvailablePackingVersions = packingVersionService.getAllAvailablePackingVersionByKitAndMaterialIds(kitId, upgradeMaterialIdSet);
            // 按物料分组
            Map<Long, List<PackingVersionEntity>> groupByMaterialIdMap = currentKitMaterialAllAvailablePackingVersions.stream().collect(Collectors.groupingBy(PackingVersionEntity::getMaterialId));
            // 对子物料列表按物料id排序，以保证每次生成的组合顺序一致
            List<Long> upgradeMaterialIdList = upgradeMaterialIdSet.stream().sorted().toList();
            for (Long materialId : upgradeMaterialIdList) {
                List<PackingVersionEntity> vessionList = groupByMaterialIdMap.get(materialId);
                if (vessionList == null || vessionList.isEmpty()) {
                    throw new CommonException("物料：" + materialId + "不存在可用的包材版本");
                }
                List<MaterialPackingOption> options = buildMaterialOptions(vessionList);
                if (options.isEmpty()) {
                    throw new CommonException("物料：" + materialId + "不存在可用的包材组合");
                }
                dimensions.add(options);
            }
        }
        int size = 1;
        for (List<MaterialPackingOption> dimension : dimensions) {
            size *= dimension.size();
        }
        List<List<MaterialPackingOption>> combinations = new ArrayList<>(size);
        this.backtrack(dimensions, 0, new ArrayList<>(dimensions.size()), combinations);
        int subVersion = 1;
        int realSubVersion = 1;
        int mainVersion = bomEntity.getMainVersion();
        if (majorChange) {
            mainVersion = this.getLatestMainVersionByMaterialId(bomEntity.getMaterialId()) + 1; // 获取最新主版本号并加1
        } else {
            subVersion = this.getLatestSubBomVersionByMaterialId(bomEntity.getMaterialId(), bomEntity.getMainVersion()) + 1;
            realSubVersion = subVersion;
        }
        List<BomEntity> bomInsertList = new ArrayList<>(size);
        List<BomDetailEntity> bomDetailInsertList = new ArrayList<>(size << 1);
        List<ApprovalForUpgradeForm> approvalList = new ArrayList<>(size);
        List<BomAddRetainForm> retainList = saveForm.getRetainList();
        Map<Integer, BomAddRetainForm> retainMap = retainList.stream().collect(Collectors.toMap(BomAddRetainForm::getSubVersion, Function.identity(), (v1, v2) -> v2));
        List<Long> bomIds = new  ArrayList<>(size);
        LocalDateTime approvalTime = LocalDateTime.now();
        for (List<MaterialPackingOption> combination : combinations) {
            BomAddRetainForm retainForm = retainMap.get(subVersion);
            Boolean retain = retainForm.getRetain();
            subVersion++;
            if (!retain) {
                continue;
            }
            LocalDate enableDate = retainForm.getEnableDate();
            LocalDate disableDate = retainForm.getDisableDate();
            long id = snowflakeService.getId();
            long approvalId = snowflakeService.getId();
            bomIds.add(id);
            BomEntity insertBomEntity = new BomEntity();
            insertBomEntity.setId(id);
            insertBomEntity.setMaterialId(bomEntity.getMaterialId());
            insertBomEntity.setMainVersion(mainVersion);
            insertBomEntity.setSubVersion(realSubVersion++);
            insertBomEntity.setKitId(kitId);
            insertBomEntity.setEnableDate(enableDate);
            insertBomEntity.setDisableDate(disableDate);
            insertBomEntity.setEnableStatus(EnableStaus.calculateStatus(enableDate, disableDate).getCode());
            insertBomEntity.setFromId(bomEntity.getId());
            insertBomEntity.setDescription(saveForm.getDescription());
            insertBomEntity.setApprovalId(approvalId);
            insertBomEntity.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
            insertBomEntity.setLatestApprovalTime(approvalTime);
            insertBomEntity.setSourceType(SourceType.BOM_UPGRADE.getType());
            insertBomEntity.setSourceId(bomId);
            insertBomEntity.setSourceDestId(id);
            bomInsertList.add(insertBomEntity);
            approvalList.add(new ApprovalForUpgradeForm(ApprovalBizType.BOM_MANAGEMENT, id, ApprovalOperateType.UPGRADE, bomEntity.getId(), approvalId));
            combination.stream().map(MaterialPackingOption::getVersionList).flatMap(List::stream).forEach(version -> {
                BomUpgradeDetailForm bomUpgradeDetailForm = detailMap.get(version.getMaterialId());
                BomDetailEntity bomDetailEntity = new BomDetailEntity();
                bomDetailEntity.setBomId(id);
                bomDetailEntity.setMaterialId(version.getMaterialId());
                bomDetailEntity.setVersionId(version.getId());
                bomDetailEntity.setParentQuantity(bomUpgradeDetailForm.getParentQuantity());
                bomDetailEntity.setChildQuantity(bomUpgradeDetailForm.getChildQuantity());
                bomDetailInsertList.add(bomDetailEntity);
            });
        }
        if (!bomInsertList.isEmpty()) {
            this.saveBatch(bomInsertList);
            approvalService.saveUpgradeApprovalList(approvalList);
        }
        bomDetailMapper.insert(bomDetailInsertList);
        Long fileSessionId = saveForm.getFileSessionId();
        if (fileSessionId != null) {
            bomFileService.saveBomFile(bomIds, fileSessionId);
        }
    }

    /**
     * 根据关键字查询bom物料
     * @param queryForm 查询表单
     * @return 物料列表
     */
    @Override
    public PageResult<MaterialSimpleVO> getBomMaterial(MaterialUnionQueryForm queryForm) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(pageIndex, pageSize);
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectMaterialForBom(page, queryForm);
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), pageResult);
    }

    /**
     * 根据数据ID获取主锁ID
     * 数据id为某个bom的id，主锁id为bom对应的产成品id
     * @param dataId 数据ID
     * @return 主锁ID
     */
    @Override
    public Long getMainLockId(Long dataId) {
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.select(BomEntity::getMaterialId);
        queryWrapper.eq(BomEntity::getId, dataId);
        BomEntity bomEntity = this.getOne(queryWrapper);
        if (bomEntity == null || bomEntity.getMaterialId() == null) {
            throw new CommonException("BOM不存在");
        }
        return bomEntity.getMaterialId();
    }

    /**
     * 根据数据ID获取相关锁ID列表
     * lockId为对应产成品id，关联id为该产成品id对应的所有bom的id
     * @param lockId 数据ID
     * @return 相关锁ID列表
     */
    @Override
    public List<Long> getRelatedLockIdList(Long lockId) {
        LambdaQueryWrapper<BomEntity> queryWrapper = Wrappers.lambdaQuery(BomEntity.class);
        queryWrapper.select(BomEntity::getId);
        queryWrapper.eq(BomEntity::getMaterialId, lockId);
        List<BomEntity> bomEntityList = this.list(queryWrapper);
        if (bomEntityList == null || bomEntityList.isEmpty()) {
            return List.of();
        }
        return bomEntityList.stream().map(BomEntity::getId).collect(Collectors.toList());
    }

    @Override
    public String getRelatedBusinessName() {
        return "BOM管理";
    }

    @Override
    public List<SourceVO> getBatchSourceInfo(Collection<SourceForm> sourceForms) {
        List<Long> ids = new ArrayList<>(sourceForms.size() << 1);
        for (SourceForm sourceForm : sourceForms) {
            ids.add(sourceForm.getSourceId());
            ids.add(sourceForm.getDestId());
        }
        List<BomEntity> bomEntityList = this.listByIds(ids);
        if (bomEntityList.isEmpty()) {
            return List.of();
        }
        Map<Long, BomEntity> bomIdMap = bomEntityList.stream().collect(Collectors.toMap(BomEntity::getId, Function.identity()));
        List<SourceVO>  sourceVOList = new ArrayList<>(sourceForms.size());
        for (SourceForm sourceForm : sourceForms) {
            Long sourceId = sourceForm.getSourceId();
            Long destId = sourceForm.getDestId();
            BomEntity sourceBomEntity = bomIdMap.get(sourceId);
            BomEntity destBomEntity = bomIdMap.get(destId);
            if (sourceBomEntity != null && destBomEntity != null) {
                SourceVO sourceVO = new SourceVO();
                sourceVO.setSourceId(sourceId);
                sourceVO.setSourceDestId(destId);
                sourceVO.setSourceVersion(String.format("%02d.%d", sourceBomEntity.getMainVersion(), sourceBomEntity.getSubVersion()));
                sourceVO.setDestVersion(String.format("%02d.%d", destBomEntity.getMainVersion(), destBomEntity.getSubVersion()));
                sourceVOList.add(sourceVO);
            }
        }
        return sourceVOList;
    }
}
