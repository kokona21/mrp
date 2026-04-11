package com.sxg.mrp.web.material.service.impl;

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
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.helper.SourceTypeHelper;
import com.sxg.mrp.vo.SourceOptionKey;
import com.sxg.mrp.vo.SourceVO;
import com.sxg.mrp.web.approval.enums.ApprovalBizType;
import com.sxg.mrp.web.approval.enums.ApprovalOperateType;
import com.sxg.mrp.web.approval.enums.ApprovalStatus;
import com.sxg.mrp.web.approval.form.ApprovalForUpgradeForm;
import com.sxg.mrp.web.approval.form.ApprovalForm;
import com.sxg.mrp.web.approval.service.ApprovalService;
import com.sxg.mrp.web.approval.vo.ApprovalResult;
import com.sxg.mrp.web.bom.entity.BomDetailEntity;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.mapper.BomDetailMapper;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.BomDetailPackingVO;
import com.sxg.mrp.web.bom.vo.BomSimpleVO;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.mapper.KitDetailMapper;
import com.sxg.mrp.web.material.entity.PackingVersionChangeReasonEntity;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.enums.PackingChangeType;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.mapper.MaterialMapper;
import com.sxg.mrp.web.material.mapper.PackingVersionChangeReasonMapper;
import com.sxg.mrp.web.material.mapper.PackingVersionMapper;
import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.service.PackingVersionChangeReasonService;
import com.sxg.mrp.web.material.service.PackingVersionFileService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.material.vo.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/10/28 14:38
 */
@Slf4j
@Service
public class PackingVersionServiceImpl extends ServiceImpl<PackingVersionMapper, PackingVersionEntity> implements PackingVersionService {

    @Resource
    private PackingVersionFileService packingVersionFileService;

    @Resource
    private PackingVersionChangeReasonService packingVersionChangeReasonService;

    @Resource
    private ApprovalService approvalService;

    @Resource
    private MaterialService materialService;

    @Resource
    private BomMapper bomMapper;

    @Resource
    private BomService bomService;

    @Resource
    private BomDetailMapper bomDetailMapper;

    @Resource
    private MaterialMapper materialMapper;

    @Resource
    private PackingVersionChangeReasonMapper packingVersionChangeReasonMapper;

    @Resource
    private SnowflakeService snowflakeService;

    @Resource
    private KitDetailMapper kitDetailMapper;

    @Resource
    private SourceTypeHelper sourceTypeHelper;

    /**
     * 包材版本变更预览
     * @param packingVersionChangePreviewForm 包材变更表单
     * @return 包材版本预览变更VO
     */
    @Override
    public PackingVersionPreviewChangeVO previewPackingVersionChange(PackingVersionChangePreviewForm packingVersionChangePreviewForm) {
        Long id = packingVersionChangePreviewForm.getPackingVersionId();
        Integer changeType = packingVersionChangePreviewForm.getChangeType();
        boolean validateCode = PackingChangeType.validateCode(changeType);
        if (!validateCode) {
            throw new CommonException("包材版本变更类型不合法，无法进行变更");
        }
        PackingVersionEntity packingVersionEntity = this.getById(id);
        if (packingVersionEntity == null) {
            throw new CommonException("包材版本不存在，无法进行变更");
        }
        // 变更规则：1套装号变更 将套装号(最新的) + 1，子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
        PackingVersionPreviewChangeVO previewChangeVO = CglibBeanUtils.copy(packingVersionEntity, PackingVersionPreviewChangeVO::new);
        LocalDate now = LocalDate.now();
        previewChangeVO.setEnableDate(now);
        previewChangeVO.setDisableDate(now.plusYears(3L));
        if (PackingChangeType.KIT_NUMBER_CHANGE.getCode().equals(changeType)) {
            Integer latestPackingKitNumber = this.getLatestPackingKitNumber(packingVersionEntity.getMaterialId());
            previewChangeVO.setKitNumber(latestPackingKitNumber + 1);
            previewChangeVO.setMainVersion(packingVersionEntity.getMainVersion());
            previewChangeVO.setSubVersion(1);
        }
        if (PackingChangeType.MAIN_VERSION_CHANGE.getCode().equals(changeType)) {
            Integer latestMainVersion = this.getLatestMainVersion(packingVersionEntity.getMaterialId(), packingVersionEntity.getKitNumber());
            previewChangeVO.setKitNumber(packingVersionEntity.getKitNumber());
            previewChangeVO.setMainVersion(latestMainVersion + 1);
            previewChangeVO.setSubVersion(1);
        }
        if (PackingChangeType.SUB_VERSION_CHANGE.getCode().equals(changeType)) {
            Integer latestSubVersion = this.getLatestSubVersion(packingVersionEntity.getMaterialId(), packingVersionEntity.getKitNumber(), packingVersionEntity.getMainVersion());
            previewChangeVO.setKitNumber(packingVersionEntity.getKitNumber());
            previewChangeVO.setMainVersion(packingVersionEntity.getMainVersion());
            previewChangeVO.setSubVersion(latestSubVersion + 1);
        }
        return  previewChangeVO;
    }

    /**
     * 获取最新的包材套装号
      * @param materialId 物料ID
     * @return 最新包材套装号
     */
    private Integer getLatestPackingKitNumber(Long materialId) {
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.select(PackingVersionEntity::getKitNumber);
        queryWrapper.eq(PackingVersionEntity::getMaterialId, materialId);
        queryWrapper.orderByDesc(PackingVersionEntity::getKitNumber);
        queryWrapper.last("limit 1");
        return this.getOne(queryWrapper, false).getKitNumber();
    }

    /**
     * 获取最新的主版本号
     * @param materialId 物料ID
     * @return 最新主版本号
     */
    private Integer getLatestMainVersion(Long materialId, Integer kitNumber) {
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.select(PackingVersionEntity::getMainVersion);
        queryWrapper.eq(PackingVersionEntity::getMaterialId, materialId);
        queryWrapper.eq(PackingVersionEntity::getKitNumber, kitNumber);
        queryWrapper.orderByDesc(PackingVersionEntity::getMainVersion);
        queryWrapper.last("limit 1");
        return this.getOne(queryWrapper, false).getMainVersion();
    }

    /**
     * 获取最新的子版本号
     * @param materialId 物料ID
      * @return 最新的子版本号
     */
    private Integer getLatestSubVersion(Long materialId, Integer kitNumber, Integer mainVersion) {
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.select(PackingVersionEntity::getSubVersion);
        queryWrapper.eq(PackingVersionEntity::getMaterialId, materialId);
        queryWrapper.eq(PackingVersionEntity::getKitNumber, kitNumber);
        queryWrapper.eq(PackingVersionEntity::getMainVersion, mainVersion);
        queryWrapper.orderByDesc(PackingVersionEntity::getSubVersion);
        queryWrapper.last("limit 1");
        return this.getOne(queryWrapper, false).getSubVersion();
    }

    /**
     * 分页获取包材列表
     * @param queryForm 包材查询表单
     * @return 包材列表
     */
    @Override
    public PageResult<PackingVersionResultVO> getPackingVersionByPage(PackingVersionQueryForm queryForm) {
        Page<PackingVersionResultVO> page = new Page<>(queryForm.getPageIndex(), queryForm.getPageSize());
        List<PackingVersionResultVO> result = this.baseMapper.selectPackingVersionByPage(page, queryForm.getMaterialCode(), queryForm.getMaterialName(), queryForm.getProductId());
        if (result == null || result.isEmpty()) {
            return PageResult.buildPage(queryForm.getPageIndex(), queryForm.getPageSize(), 0, 0, new ArrayList<>());
        }
        //关联产成品个数查询
        List<Long> packingVersionIds = new ArrayList<>(result.size());
        List<Long> changeIds = new ArrayList<>(result.size());
        Map<Integer, List<SourceForm>> sourceTypeFromMap = new HashMap<>();
        for (PackingVersionResultVO packingVersionResultVO : result) {
            packingVersionIds.add(packingVersionResultVO.getId());
            changeIds.add(packingVersionResultVO.getChangeReason());
            Long sourceId = packingVersionResultVO.getSourceId();
            Long destId = packingVersionResultVO.getSourceDestId();
            Integer sourceType = packingVersionResultVO.getSourceType();
            if (sourceId != null &&  sourceType != null &&destId != null) {
                sourceTypeFromMap.computeIfAbsent(sourceType, type -> new ArrayList<>()).add(new SourceForm(sourceId, destId));
            }
        }
        //查询变更原因描述
        Map<Long, String> changeReasonMap = packingVersionChangeReasonService.getChangeReasonMapByIds(changeIds);
        //查询包材版本被产成品引用次数
        List<IdCountVO> idCountVOList = this.baseMapper.countProductReferenceTimes(packingVersionIds);
        Map<SourceOptionKey, SourceVO> sourceInfoMap = sourceTypeHelper.getSourceInfo(sourceTypeFromMap);
        Map<Long, Long> idCountMap = idCountVOList.stream().collect(java.util.stream.Collectors.toMap(IdCountVO::getId, IdCountVO::getTimes));
        //查询关联文件
        for (PackingVersionResultVO packingVersionResultVO : result) {
            packingVersionResultVO.setUnionProductNumber(idCountMap.get(packingVersionResultVO.getId()));
            packingVersionResultVO.setChangeReasonDesc(changeReasonMap.get(packingVersionResultVO.getChangeReason()));
            Integer sourceType = packingVersionResultVO.getSourceType();
            Long sourceId = packingVersionResultVO.getSourceId();
            Long destId = packingVersionResultVO.getSourceDestId();
            SourceVO sourceVO = sourceInfoMap.get(new SourceOptionKey(sourceType, sourceId, destId));
            SourceType type = SourceType.of(sourceType);
            if (sourceVO != null) {
                packingVersionResultVO.setSourceVersion(sourceVO.getSourceVersion());
                packingVersionResultVO.setDestVersion(sourceVO.getDestVersion());
                packingVersionResultVO.setSourceTypeDesc(type.getDesc());
            }
        }
        return PageResult.buildPage(queryForm.getPageIndex(), queryForm.getPageSize(), page.getTotal(), page.getPages(), result);
    }

    /**
     * 新增包材版本
     * @param addForm 包材版本新增表单
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void addPackingVersion(PackingVersionAddForm addForm) {
        Long materialId = addForm.getMaterialId();
        // 验证物料是否是包材
        boolean packing = materialService.isPacking(materialId);
        if (!packing) {
            throw new CommonException("请选择包材物料");
        }
        // 判断该包材是否已经被添加过包材版本
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.eq(PackingVersionEntity::getMaterialId, materialId);
        queryWrapper.last("limit 1");
        boolean exists = this.exists(queryWrapper);
        if (exists) {
            throw new CommonException("该包材已经添加过包材版本，请对现有包材版本进行编辑或升级");
        }
        PackingVersionEntity versionEntity = CglibBeanUtils.copy(addForm, PackingVersionEntity::new);
        versionEntity.setEnableStatus(EnableStaus.calculateStatus(addForm.getEnableDate(), addForm.getDisableDate()).getCode());
        this.save(versionEntity);
        Long fileSessionId = addForm.getFileSessionId();
        if (fileSessionId != null) {
            packingVersionFileService.savePackingVersionFile(versionEntity.getId(), fileSessionId);
        }
        this.approvalPackingVersion(versionEntity, ApprovalOperateType.ADD);
    }

    @Override
    @Transactional(rollbackFor =  {CommonException.class, Exception.class})
    public void updatePackingVersion(PackingVersionUpdateForm updateForm) {
        Long id = updateForm.getId();
        PackingVersionEntity packingVersionEntity = this.getById(id);
        if (packingVersionEntity == null) {
            throw new CommonException("包材版本不存在，无法更新");
        }
        PackingVersionEntity updateEntity = new PackingVersionEntity();
        updateEntity.setId(id);
        updateEntity.setVersion(packingVersionEntity.getVersion());
        boolean update = false;
        // 启用时间
        LocalDate enableDate = updateForm.getEnableDate();
        if (enableDate != null && !enableDate.isEqual(packingVersionEntity.getEnableDate())) {
            updateEntity.setEnableDate(enableDate);
            update = true;
        }
        //停用时间
        LocalDate disableDate = updateForm.getDisableDate();
        if (disableDate != null && !disableDate.isEqual(packingVersionEntity.getDisableDate())) {
            updateEntity.setDisableDate(disableDate);
            update = true;
        }
        //变更原因
        Long changeReason = updateForm.getChangeReason();
        if (changeReason != null && !changeReason.equals(packingVersionEntity.getChangeReason())) {
            updateEntity.setChangeReason(changeReason);
            update = true;
        }
        // 备注
        String remark = updateForm.getRemark();
        if (!StringUtils.equals(remark, packingVersionEntity.getRemark())) {
            updateEntity.setRemark(remark);
            update = true;
        }
        //描述
        if (!StringUtils.equals(packingVersionEntity.getDescription(), updateEntity.getDescription())) {
            updateEntity.setDescription(updateForm.getDescription());
            update = true;
        }
        if (update) {
            this.updateById(updateEntity);
        }
        if (updateForm.getFileSessionId() != null) {
            packingVersionFileService.savePackingVersionFileForUpdate(id, updateForm.getFileSessionId());
        }
        this.approvalPackingVersion(updateEntity, ApprovalOperateType.EDIT);
    }

    /**
     * 验证包材版本是否可用
     * @param packingMaterialId 包材物料id
     * @param kitNumber 套装号
     * @param mainVersion 主版本号
     * @param subVersion 子版本号
     */
    @Override
    public void validatePackingVersionAvailable(Long packingMaterialId, Integer kitNumber, Integer mainVersion, Integer subVersion) {
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.eq(PackingVersionEntity::getMaterialId, packingMaterialId);
        queryWrapper.eq(PackingVersionEntity::getKitNumber, kitNumber);
        queryWrapper.eq(PackingVersionEntity::getMainVersion, mainVersion);
        queryWrapper.eq(PackingVersionEntity::getSubVersion, subVersion);
        queryWrapper.last("limit 1");
        boolean exists = this.exists(queryWrapper);
        if (exists) {
            throw new CommonException("包材版本已存在，请更换版本后重试");
        }
    }

    /**
     * 保存包材版本变更
     * 包材版本升级，引起的BOM更新，BOM对应的包材版本也应一并更新（包含关联状态）相当于生成了新的一套
     * @param changeForm 包材版本变更表单
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void savePackingVersionChange(PackingVersionChangeForm changeForm) {
        Integer changeType = changeForm.getChangeType();
        Long packingVersionId = changeForm.getPackingVersionId();
        PackingChangeType packingChangeType = PackingChangeType.of(changeType);
        if (packingChangeType == null) {
            throw new CommonException("变更类型不合法");
        }
        PackingVersionEntity versionEntity = this.getById(packingVersionId);
        if (versionEntity == null) {
            throw new CommonException("包材版本不存在");
        }
        Long changeReasonId = changeForm.getChangeReasonId();
        PackingVersionChangeReasonEntity reasonEntity = packingVersionChangeReasonMapper.selectById(changeReasonId);
        if (reasonEntity == null) {
            throw new CommonException("变更原因不存在");
        }
        //校验Bom
        List<BomSimpleVO> bomSimpleList = bomMapper.selectBomSimpleByPackingVersionId(packingVersionId);
        if (bomSimpleList == null || bomSimpleList.isEmpty()) {
            throw new CommonException("包材版本不存在关联的BOM");
        }
        long newVersionId = snowflakeService.getId();
        PackingVersionEntity upgradeEntity = new PackingVersionEntity();
        upgradeEntity.setId(newVersionId);
        upgradeEntity.setMaterialId(versionEntity.getMaterialId());
        upgradeEntity.setEnableDate(changeForm.getNewEnableDate());
        upgradeEntity.setDisableDate(changeForm.getNewDisableDate());
        upgradeEntity.setChangeType(changeType);
        upgradeEntity.setChangeReason(changeReasonId);
        upgradeEntity.setFromVersionId(packingVersionId);
        upgradeEntity.setDescription(changeForm.getChangeDescription());
        upgradeEntity.setRemark(changeForm.getRemark());
        upgradeEntity.setSourceType(SourceType.PACKING_VERSION_UPGRADE.getType());
        upgradeEntity.setSourceId(packingVersionId);
        upgradeEntity.setSourceDestId(newVersionId);
        // 变更规则：1套装号变更 将套装号 + 1，子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
        if (PackingChangeType.KIT_NUMBER_CHANGE == packingChangeType) {
            Integer latestPackingKitNumber = this.getLatestPackingKitNumber(versionEntity.getMaterialId());
            upgradeEntity.setKitNumber(latestPackingKitNumber + 1);
            upgradeEntity.setMainVersion(versionEntity.getMainVersion());
            upgradeEntity.setSubVersion(1);
        }
        if (PackingChangeType.MAIN_VERSION_CHANGE == packingChangeType) {
            Integer latestMainVersion = this.getLatestMainVersion(versionEntity.getMaterialId(), versionEntity.getKitNumber());
            upgradeEntity.setKitNumber(versionEntity.getKitNumber());
            upgradeEntity.setMainVersion(latestMainVersion + 1);
            upgradeEntity.setSubVersion(1);
        }
        if (PackingChangeType.SUB_VERSION_CHANGE == packingChangeType) {
            Integer latestSubVersion = this.getLatestSubVersion(versionEntity.getMaterialId(), versionEntity.getKitNumber(), versionEntity.getMainVersion());
            upgradeEntity.setKitNumber(versionEntity.getKitNumber());
            upgradeEntity.setMainVersion(versionEntity.getMainVersion());
            upgradeEntity.setSubVersion(latestSubVersion + 1);
        }
        this.save(upgradeEntity);
        //审批预留注释
        //需要再次查询所关联的所有bom和包材，然后进行升级
        Set<Long> productIds = new HashSet<>(bomSimpleList.size());
        for (BomSimpleVO bomSimpleVO : bomSimpleList) {
            LocalDate enableDate = bomSimpleVO.getEnableDate();
            LocalDate disableDate = bomSimpleVO.getDisableDate();
            EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
            if (enableStaus == EnableStaus.ENABLE || enableStaus == EnableStaus.WAIT_ENABLE) {
                productIds.add(bomSimpleVO.getMaterialId());
            }
        }
        List<BomEntity> bomList = bomService.getAllBomByProductIds(productIds);
        Set<Long> bomIdSet = new HashSet<>(bomList.size());
        for (BomEntity bomEntity : bomList) {
            bomIdSet.add(bomEntity.getId());
        }
        Map<Long, List<BomEntity>> bomGroupByProduct = bomList.stream().filter(Objects::nonNull).filter(e -> e.getMaterialId() != null).collect(Collectors.groupingBy(BomEntity::getMaterialId));
        List<BomDetailPackingVO> bomDetailPackingList = bomDetailMapper.selectBomDetailAndPackingByBomIds(bomIdSet);
        // 按照物料/套装号/主版本号分组并排序
        TreeMap<Long, TreeMap<Integer, TreeMap<Integer, List<Integer>>>> materialIdPackingVersionMap = bomDetailPackingList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getMaterialId, TreeMap::new,
                Collectors.groupingBy(BomDetailPackingVO::getKitNumber, TreeMap::new, Collectors.groupingBy(BomDetailPackingVO::getMainVersion, TreeMap::new,
                        Collectors.collectingAndThen(Collectors.toList(), list -> list.stream().map(BomDetailPackingVO::getSubVersion).sorted().toList())))));
        //按照BOM ID分组
        Map<Long, List<BomDetailPackingVO>> bomIdPackingMap = new HashMap<>(bomDetailPackingList.size());
        //按照物料ID分组
        Map<Long, List<BomDetailPackingVO>> materialIdPackingMap = new HashMap<>(bomDetailPackingList.size());
        // 如果多个bom引用了同一个包材的不同版本，哪个排在最前面，它就采用新的第一位顺序的新包材版本号
        // 考虑到当前升级的包材版本已经获取到最新版，所以要先判断物料是否已经包含升级过的包材版本，如果包含，则在升级的时候递进 + 1
        boolean isAlreadyAddNewVersion = false;
        //遍历
        for (BomDetailPackingVO bomDetailPackingVO : bomDetailPackingList) {
            Long bomId = bomDetailPackingVO.getBomId();
            Long materialId = bomDetailPackingVO.getMaterialId();
            Long versionId = bomDetailPackingVO.getVersionId();
            bomIdPackingMap.computeIfAbsent(bomId, k -> new ArrayList<>()).add(bomDetailPackingVO);
            materialIdPackingMap.computeIfAbsent(materialId, k -> new ArrayList<>()).add(bomDetailPackingVO);
            if (Objects.equals(packingVersionId, versionId) && !isAlreadyAddNewVersion) {
                TreeMap<Integer, TreeMap<Integer, List<Integer>>> currentMaterialVersionMap = materialIdPackingVersionMap.get(materialId);
                if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                    Integer lastKey = currentMaterialVersionMap.lastKey();
                    currentMaterialVersionMap.put(lastKey + 1, new TreeMap<>());
                }
                if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                    TreeMap<Integer, List<Integer>> currentMaterialAndKitNumberMap = currentMaterialVersionMap.get(versionEntity.getKitNumber());
                    Integer lastKey = currentMaterialAndKitNumberMap.lastKey();
                    currentMaterialAndKitNumberMap.put(lastKey + 1, new ArrayList<>());
                }
                if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                    TreeMap<Integer, List<Integer>> currentMaterialAndKitNumberMap = currentMaterialVersionMap.get(versionEntity.getKitNumber());
                    List<Integer> currentMaterialAndKitAndMainVersionForSubVersionList = currentMaterialAndKitNumberMap.get(versionEntity.getMainVersion());
                    currentMaterialAndKitAndMainVersionForSubVersionList.add(currentMaterialAndKitAndMainVersionForSubVersionList.getLast() + 1);
                }
                isAlreadyAddNewVersion = true;
            }
        }
        // 多个bom引用了同一个包材版本，只生成一个，使用Map记录
        Map<Long, Integer> latestVersionMap = new HashMap<>(bomDetailPackingList.size());
        Map<Long, List<BomDetailPackingVO>> bomDetailGroupByMaterialMap = bomDetailPackingList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getMaterialId));
        for (Map.Entry<Long, List<BomDetailPackingVO>> materialEntry : bomDetailGroupByMaterialMap.entrySet()) {
            Long materialId = materialEntry.getKey();
            TreeMap<Integer, TreeMap<Integer, List<Integer>>> kitNumberMap = materialIdPackingVersionMap.get(materialId);
            List<BomDetailPackingVO> currentMaterialPackingList = materialEntry.getValue();
            TreeMap<Integer, List<BomDetailPackingVO>> groupByKitNumber = currentMaterialPackingList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getKitNumber, TreeMap::new, Collectors.toList()));
            for (Map.Entry<Integer, List<BomDetailPackingVO>> kitNumberEntry : groupByKitNumber.entrySet()) {
                Integer kitNumber = kitNumberEntry.getKey();
                TreeMap<Integer, List<Integer>> mainVersionMap = kitNumberMap.get(kitNumber);
                List<BomDetailPackingVO> currentKitNumberPackingList = kitNumberEntry.getValue();
                TreeMap<Integer, List<BomDetailPackingVO>> groupByMainVersionMap = currentKitNumberPackingList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getMainVersion, TreeMap::new, Collectors.toList()));
                for (Map.Entry<Integer, List<BomDetailPackingVO>> mainVersionEntry : groupByMainVersionMap.entrySet()) {
                    Integer mainVersion = mainVersionEntry.getKey();
                    List<Integer> subVersoinList = mainVersionMap.get(mainVersion);
                    List<BomDetailPackingVO> sortedList = mainVersionEntry.getValue().stream().sorted(Comparator.comparing(BomDetailPackingVO::getSubVersion)).toList();
                    for (BomDetailPackingVO bomDetailPackingVO : sortedList) {
                        Long versionId = bomDetailPackingVO.getVersionId();
                        LocalDate enableDate = bomDetailPackingVO.getEnableDate();
                        LocalDate disableDate = bomDetailPackingVO.getDisableDate();
                        EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
                        if (enableStaus == EnableStaus.DISABLE) {
                            continue;
                        }
                        if (Objects.equals(versionId, packingVersionId)) {
                            //当前的包材版本就是要变更的包材版本，跳过
                            continue;
                        }
                        Integer newVersion = latestVersionMap.get(versionId);
                        // 变更规则：1套装号变更 将套装号 + 1，子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
                        if (newVersion == null) {
                            if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                                Integer latestKitNumber = kitNumberMap.lastKey();
                                int newKitNumber = latestKitNumber + 1;
                                latestVersionMap.put(versionId, newKitNumber);
                                kitNumberMap.put(newKitNumber, new TreeMap<>());
                                bomDetailPackingVO.setNewKitNumber(newKitNumber);
                                bomDetailPackingVO.setNewMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setNewSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                                Integer latestMainVersion = mainVersionMap.lastKey();
                                int newMainVersion = latestMainVersion + 1;
                                latestVersionMap.put(versionId, newMainVersion);
                                mainVersionMap.put(newMainVersion, new ArrayList<>());
                                bomDetailPackingVO.setNewKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setNewMainVersion(newMainVersion);
                                bomDetailPackingVO.setNewSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                                Integer latestSubVersion = subVersoinList.getLast();
                                int newSubVersion = latestSubVersion + 1;
                                latestVersionMap.put(versionId, newSubVersion);
                                bomDetailPackingVO.setNewKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setNewMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setNewSubVersion(newSubVersion);
                            }
                        } else {
                            if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                                bomDetailPackingVO.setNewKitNumber(newVersion);
                                bomDetailPackingVO.setNewMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setNewSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                                bomDetailPackingVO.setNewKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setNewMainVersion(newVersion);
                                bomDetailPackingVO.setNewSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                                bomDetailPackingVO.setNewKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setNewMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setNewSubVersion(newVersion);
                            }
                        }
                    }
                }
            }
        }
        //开始生成
        List<BomForPackingUpgradeForm> bomFormList = changeForm.getBomFormList();
        int bomSize = bomFormList.size();
        int bomDetailSize = bomSize << 1;
        LocalDate now = LocalDate.now();
        LocalDate threeYearsLater = now.plusYears(3L);
        LocalDateTime approvalTime = LocalDateTime.now();
        List<BomEntity> bomInsertList = new ArrayList<>(bomSize);
        List<BomEntity> bomUpdateList = new ArrayList<>(bomSize);
        List<PackingVersionEntity> packingInsertList = new ArrayList<>(bomDetailSize);
        List<PackingVersionEntity> packingUpdateList = new ArrayList<>(bomDetailSize);
        List<BomDetailEntity> bomDetailInsertList = new ArrayList<>(bomDetailSize << 1);
        List<ApprovalForUpgradeForm> approvalList = new ArrayList<>(bomDetailSize << 2);
        Map<Long, BomForPackingUpgradeForm> bomIdUpgradeMap = bomFormList.stream().collect(Collectors.toMap(BomForPackingUpgradeForm::getBomId, Function.identity(), (v1, v2) -> v2));
        for (Map.Entry<Long, List<BomEntity>> prodcutEntry : bomGroupByProduct.entrySet()) {
            List<BomEntity> currentProductBomList = prodcutEntry.getValue().stream().sorted(Comparator.comparing(BomEntity::getMainVersion).thenComparing(BomEntity::getSubVersion)).toList();
            // 按照主版本号分组并排序子版本号
            TreeMap<Integer, List<Integer>> groupAndSortMap = currentProductBomList.stream().collect(Collectors.groupingBy(BomEntity::getMainVersion, TreeMap::new, Collectors.collectingAndThen(Collectors.toList(), list -> list.stream().map(BomEntity::getSubVersion).sorted().toList())));
            List<Integer> mainVersionList = new ArrayList<>(groupAndSortMap.keySet());
            for (BomEntity bomEntity : currentProductBomList) {
                Long bomId = bomEntity.getId();
                LocalDate enableDate = bomEntity.getEnableDate();
                LocalDate disableDate = bomEntity.getDisableDate();
                EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
                if (enableStaus == EnableStaus.DISABLE) {
                    // 跳过停用的BOM
                    continue;
                }
                BomForPackingUpgradeForm upgradeForm = bomIdUpgradeMap.get(bomId);
                if (upgradeForm == null) {
                    throw new CommonException("BOM ID 为" + bomId + "的升级参数不存在");
                }
                LocalDate currentDisableDate = upgradeForm.getDisableDate();
                if (currentDisableDate != null) {
                    BomEntity updateEntity = new BomEntity();
                    updateEntity.setId(bomId);
                    updateEntity.setVersion(bomEntity.getVersion());
                    updateEntity.setDisableDate(currentDisableDate);
                    bomUpdateList.add(updateEntity);
                }
                Boolean newVersionRetained = upgradeForm.getNewVersionRetained();
                if (!newVersionRetained) {
                    //新版本不保留，不保存新版本bom,同样的，对应的包材版本也不保存
                    continue;
                }
                long nowBomId = snowflakeService.getId();
                long bomApprovalId = snowflakeService.getId();
                BomEntity insertEntity = new BomEntity();
                insertEntity.setId(nowBomId);
                insertEntity.setMaterialId(bomEntity.getMaterialId());
                insertEntity.setKitId(bomEntity.getKitId());
                insertEntity.setFromId(bomEntity.getId());
                insertEntity.setApprovalId(bomApprovalId);
                insertEntity.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
                insertEntity.setLatestApprovalTime(approvalTime);
                insertEntity.setSourceType(SourceType.PACKING_VERSION_UPGRADE.getType());
                insertEntity.setSourceId(packingVersionId);
                insertEntity.setSourceDestId(newVersionId);
                LocalDate newEnableDate = upgradeForm.getNewEnableDate();
                LocalDate newDisableDate = upgradeForm.getNewDisableDate();
                if (newEnableDate == null) {
                    newEnableDate = now;
                }
                if (newDisableDate == null) {
                    newDisableDate = threeYearsLater;
                }
                EnableStaus newEnableStatus = EnableStaus.calculateStatus(newEnableDate, newDisableDate);
                insertEntity.setEnableStatus(newEnableStatus.getCode());
                insertEntity.setEnableDate(newEnableDate);
                insertEntity.setDisableDate(newDisableDate);
                // 新bom版本号
                // 变更规则：1套装号变更：bom主版本号 +1 包材主版本号，子版本好变更：bom子版本号+1
                if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                    Integer latestVersion = mainVersionList.getLast();
                    int newVersion = latestVersion + 1;
                    insertEntity.setMainVersion(newVersion);
                    insertEntity.setSubVersion(bomEntity.getSubVersion());
                    mainVersionList.add(newVersion);
                }
                if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE ||  packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                    List<Integer> subVersionList = groupAndSortMap.get(bomEntity.getMainVersion());
                    int newSubVersion = subVersionList.getLast() + 1;
                    insertEntity.setMainVersion(bomEntity.getMainVersion());
                    insertEntity.setSubVersion(newSubVersion);
                    subVersionList.add(newSubVersion);
                }
                bomInsertList.add(insertEntity);
                approvalList.add(new ApprovalForUpgradeForm(ApprovalBizType.BOM_MANAGEMENT, nowBomId, ApprovalOperateType.UPGRADE, bomId, bomApprovalId));
                List<BomDetailPackingVO> currentBomPackingList = bomIdPackingMap.get(bomId);
                List<PackingForPackingUpgradeForm> packingList = upgradeForm.getPackingList();
                Map<Long, PackingForPackingUpgradeForm> packingIdUpgradeMap = packingList.stream().collect(Collectors.toMap(PackingForPackingUpgradeForm::getPackingId, Function.identity(), (v1, v2) -> v2));
                Set<Long> processedPackingIdSet = new HashSet<>();
                for (BomDetailPackingVO packingVO : currentBomPackingList) {
                    Long versionId = packingVO.getVersionId();
                    LocalDate packingEnableDate = packingVO.getEnableDate();
                    LocalDate packingDisableDate = packingVO.getDisableDate();
                    EnableStaus packingEnableStaus = EnableStaus.calculateStatus(packingEnableDate, packingDisableDate);
                    if (packingEnableStaus == EnableStaus.DISABLE) {
                        // 跳过停用的包材版本
                        continue;
                    }
                    PackingForPackingUpgradeForm packingUpgradeForm = packingIdUpgradeMap.get(versionId);
                    if (packingUpgradeForm == null) {
                        throw new CommonException("包材ID为" + versionId + "的升级参数不存在");
                    }
                    if (!processedPackingIdSet.add(versionId)) {
                        // 跳过已处理的包材版本
                        continue;
                    }
                    LocalDate packingUpgradeFormNewEnableDate = packingUpgradeForm.getNewEnableDate();
                    LocalDate packingUpgradeFormNewDisableDate = packingUpgradeForm.getNewDisableDate();
                    if (packingUpgradeFormNewEnableDate == null) {
                        packingUpgradeFormNewEnableDate = now;
                    }
                    if (packingUpgradeFormNewDisableDate == null) {
                        packingUpgradeFormNewDisableDate = threeYearsLater;
                    }
                    long newPackingId = snowflakeService.getId();
                    long packingApprovalId = snowflakeService.getId();
                    PackingVersionEntity insertPackingEntity = new PackingVersionEntity();
                    insertPackingEntity.setId(newPackingId);
                    insertPackingEntity.setMaterialId(packingVO.getMaterialId());
                    insertPackingEntity.setKitNumber(packingVO.getNewKitNumber());
                    insertPackingEntity.setMainVersion(packingVO.getNewMainVersion());
                    insertPackingEntity.setSubVersion(packingVO.getNewSubVersion());
                    insertPackingEntity.setEnableDate(packingUpgradeFormNewEnableDate);
                    insertPackingEntity.setDisableDate(packingUpgradeFormNewDisableDate);
                    insertPackingEntity.setEnableStatus(EnableStaus.calculateStatus(packingUpgradeFormNewEnableDate, packingUpgradeFormNewDisableDate).getCode());
                    insertPackingEntity.setFromVersionId(packingVO.getVersionId());
                    insertPackingEntity.setApprovalId(packingApprovalId);
                    insertPackingEntity.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
                    insertPackingEntity.setLatestApprovalTime(approvalTime);
                    insertPackingEntity.setSourceType(SourceType.PACKING_VERSION_UPGRADE.getType());
                    insertPackingEntity.setSourceId(packingVersionId);
                    insertPackingEntity.setSourceDestId(newVersionId);
                    packingInsertList.add(insertPackingEntity);
                    approvalList.add(new ApprovalForUpgradeForm(ApprovalBizType.PACKING_VERSION_MANAGEMENT, newPackingId, ApprovalOperateType.UPGRADE, packingVO.getVersionId(), packingApprovalId));
                    BomDetailEntity bomDetailEntity = new BomDetailEntity();
                    bomDetailEntity.setBomId(nowBomId);
                    bomDetailEntity.setMaterialId(packingVO.getMaterialId());
                    bomDetailEntity.setVersionId(newPackingId);
                    bomDetailEntity.setParentQuantity(packingVO.getParentQuantity());
                    bomDetailEntity.setChildQuantity(packingVO.getChildQuantity());
                    bomDetailInsertList.add(bomDetailEntity);
                    LocalDate originPackingDisableDate = packingUpgradeForm.getDisableDate();
                    if (originPackingDisableDate != null) {
                        long packingUpdateApprovalId = snowflakeService.getId();
                        PackingVersionEntity packingUpdateEntity = new PackingVersionEntity();
                        packingUpdateEntity.setId(packingVO.getVersionId());
                        packingUpdateEntity.setVersion(packingVO.getVersion());
                        packingUpdateEntity.setDisableDate(originPackingDisableDate);
                        EnableStaus originPackingEntableStatus = EnableStaus.calculateStatus(packingVO.getEnableDate(), originPackingDisableDate);
                        packingUpdateEntity.setEnableStatus(originPackingEntableStatus.getCode());
                        packingUpdateEntity.setApprovalId(packingUpdateApprovalId);
                        packingUpdateEntity.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
                        packingUpdateEntity.setLatestApprovalTime(approvalTime);
                        packingUpdateList.add(packingUpdateEntity);
                        approvalList.add(new ApprovalForUpgradeForm(ApprovalBizType.PACKING_VERSION_MANAGEMENT, packingVO.getVersionId(), ApprovalOperateType.EDIT, packingVO.getVersionId(), packingUpdateApprovalId));
                    }
                }
            }
        }
        if (!bomInsertList.isEmpty()) {
            bomService.saveBatch(bomInsertList);
        }
        if (!bomUpdateList.isEmpty()) {
            bomService.updateBatchById(bomUpdateList);
        }
        if (!packingInsertList.isEmpty()) {
            this.saveBatch(packingInsertList);
        }
        if (!packingUpdateList.isEmpty()) {
            this.updateBatchById(packingUpdateList);
        }
        if (!bomDetailInsertList.isEmpty()) {
            bomDetailMapper.insert(bomDetailInsertList);
        }
        if (!approvalList.isEmpty()) {
            approvalService.saveUpgradeApprovalList(approvalList);
        }
    }

    @Override
    public PackingVersionDetailVO getPackingVersionDetail(Long packingVersionId) {
        PackingVersionEntity packingVersionEntity = this.getById(packingVersionId);
        if (packingVersionEntity == null) {
            throw new CommonException("包材版本不存在");
        }
        List<Long> fileIds = packingVersionFileService.getFileIdsByPackingVersionId(packingVersionId);
        PackingVersionDetailVO detailVO = CglibBeanUtils.copy(packingVersionEntity, PackingVersionDetailVO::new);
        detailVO.setFileIds(fileIds);
        return detailVO;
    }

    /**
      * 审批包材版本
     * 目前是自动审批通过，不调用OA
     * @param packingVersionEntity 包材版本实体
     * @param operateType 审批操作类型
     */
    private void approvalPackingVersion(PackingVersionEntity packingVersionEntity, ApprovalOperateType operateType) {
        Long id = packingVersionEntity.getId();
        ApprovalForm approvalForm = new ApprovalForm();
        approvalForm.setBizId(id);
        approvalForm.setOperateType(operateType);
        approvalForm.setBizType(ApprovalBizType.PACKING_VERSION_MANAGEMENT);
        ApprovalResult approvalResult = approvalService.saveBizApproval(approvalForm);
        PackingVersionEntity updateEntity = new PackingVersionEntity();
        updateEntity.setId(id);
        updateEntity.setApprovalId(approvalResult.getApprovalId());
        updateEntity.setApprovalStatus(approvalResult.getApprovalStatus().getCode());
        updateEntity.setLatestApprovalTime(LocalDateTime.now());
        this.updateById(updateEntity);
    }

    /**
     * 预览包材版本变更涉及的BOM和产成品
     * @param packingVersionChangePreviewForm 包材版本变更预览表单
     * @return 包材版本变更涉及的BOM和产成品
     */
    @Override
    public InvolveVO previewPackingVersionChangeInvolveBomAndProduct(PackingVersionChangePreviewForm packingVersionChangePreviewForm) {
        Integer changeType = packingVersionChangePreviewForm.getChangeType();
        boolean isValidate = PackingChangeType.validateCode(changeType);
        if (!isValidate) {
            throw new CommonException("变更类型不合法");
        }
        Long packingVersionId = packingVersionChangePreviewForm.getPackingVersionId();
        PackingVersionEntity versionEntity = this.getById(packingVersionId);
        if (versionEntity == null) {
            throw new CommonException("包材版本不存在");
        }
        InvolveVO result = new InvolveVO();
        int productCount = 0;
        int bomCount = 0;
        PackingChangeType packingChangeType = PackingChangeType.of(changeType);
        // 查询所有能关联到该包材版本的BOM
        List<BomSimpleVO> bomSimpleList = bomMapper.selectBomSimpleByPackingVersionId(packingVersionId);
        if (bomSimpleList == null || bomSimpleList.isEmpty()) {
            log.info("包材版本id：{} 没有关联bom", packingVersionId);
            result.setBomCount(bomCount);
            result.setProductCount(productCount);
            return result;
        }
        //所有能关联到的产品
        Set<Long> productIds = new HashSet<>(bomSimpleList.size());
        for (BomSimpleVO bomSimpleVO : bomSimpleList) {
            LocalDate enableDate = bomSimpleVO.getEnableDate();
            LocalDate disableDate = bomSimpleVO.getDisableDate();
            EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
            if (enableStaus == EnableStaus.ENABLE || enableStaus == EnableStaus.WAIT_ENABLE) {
                if (productIds.add(bomSimpleVO.getMaterialId())) {
                    productCount++;
                }
            }
        }
        //根据产品查询所有关联的可用bom
        List<BomEntity> bomList = bomService.getAllBomByProductIds(productIds);
        result.setProductCount(productCount);
        result.setBomCount(bomList.size());
        List<Long> bomIds = new ArrayList<>(bomList.size());
        for (BomEntity bomEntity : bomList) {
            bomIds.add(bomEntity.getId());
        }
        Map<Long, List<BomEntity>> bomGroupByProductMap = bomList.stream().filter(Objects::nonNull).filter(e -> e.getMaterialId() != null).collect(Collectors.groupingBy(BomEntity::getMaterialId));
        Set<Long> materialIds = new HashSet<>(productIds);
        //根据bom id集合批量查询所关联的所有包材版本
        List<BomDetailPackingVO> bomDetailPackingList = bomDetailMapper.selectBomDetailAndPackingByBomIds(bomIds);
        //按照bom id分组
        Map<Long, List<BomDetailPackingVO>> bomIdPackingMap = new HashMap<>(bomDetailPackingList.size());
        //按照物料id分组
        Map<Long, List<BomDetailPackingVO>> materialIdPackingMap = new HashMap<>(bomDetailPackingList.size());
        //按照物料/套装号/主版本号分组并排序
        TreeMap<Long, TreeMap<Integer, TreeMap<Integer, List<Integer>>>> materialIdPackingVersionMap =
                bomDetailPackingList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getMaterialId, TreeMap::new,
                        Collectors.groupingBy(BomDetailPackingVO::getKitNumber, TreeMap::new, Collectors.groupingBy(BomDetailPackingVO::getMainVersion, TreeMap::new,
                                Collectors.collectingAndThen(Collectors.toList(), list -> list.stream().map(BomDetailPackingVO::getSubVersion).sorted().toList())))));
        // 如果多个bom引用了同一个包材的不同版本，哪个排在最前面，它就采用新的第一位顺序的新包材版本号
        // 考虑到当前升级的包材版本已经获取到最新版，所以要先判断物料是否已经包含升级过的包材版本，如果包含，则在升级的时候递进 + 1
        boolean isAlreadyAddNewVersion = false;
        for (BomDetailPackingVO bomDetailPackingVO : bomDetailPackingList) {
            Long bomId = bomDetailPackingVO.getBomId();
            Long materialId = bomDetailPackingVO.getMaterialId();
            Long versionId = bomDetailPackingVO.getVersionId();
            bomIdPackingMap.computeIfAbsent(bomId, k -> new ArrayList<>()).add(bomDetailPackingVO);
            materialIdPackingMap.computeIfAbsent(materialId, k -> new ArrayList<>()).add(bomDetailPackingVO);
            materialIds.add(materialId);
            if (Objects.equals(packingVersionId, versionId) && !isAlreadyAddNewVersion) {
                TreeMap<Integer, TreeMap<Integer, List<Integer>>> currentMaterialVersionMap = materialIdPackingVersionMap.get(materialId);
                if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                    Integer latestKey = currentMaterialVersionMap.lastKey();
                    currentMaterialVersionMap.put(latestKey + 1, new TreeMap<>());
                }
                if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                    TreeMap<Integer, List<Integer>> currentMaterialAndKitNumberMap = currentMaterialVersionMap.get(versionEntity.getKitNumber());
                    Integer latestKey = currentMaterialAndKitNumberMap.lastKey();
                    currentMaterialAndKitNumberMap.put(latestKey + 1, new ArrayList<>());
                }
                if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                    List<Integer> currentMaterialAndKitAndMainVersionForSubVersionList = currentMaterialVersionMap.get(versionEntity.getKitNumber()).get(versionEntity.getMainVersion());
                    currentMaterialAndKitAndMainVersionForSubVersionList.add(currentMaterialAndKitAndMainVersionForSubVersionList.getLast() + 1);
                }
                isAlreadyAddNewVersion = true;
            }
        }
        // 多个bom/产品引用了同一个包材的相同版本，相同版本的包材升级时应保持升级到同一包材版本。使用Map记录包材版本id和最新包材版本信息
        Map<Long, Integer> versionIdVersionMap = new HashMap<>(bomDetailPackingList.size());
        // 获取每个bom最新包材版本并赋值
        Map<Long, List<BomDetailPackingVO>> bomDetailGroupByMaterialMap = bomDetailPackingList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getMaterialId));
        for (Map.Entry<Long, List<BomDetailPackingVO>> bomDetailEntry : bomDetailGroupByMaterialMap.entrySet()) {
            Long materialId = bomDetailEntry.getKey();
            TreeMap<Integer, TreeMap<Integer, List<Integer>>> kitNumberTreeMap = materialIdPackingVersionMap.get(materialId);
            List<BomDetailPackingVO> currentMaterialPackingList = bomDetailEntry.getValue();
            TreeMap<Integer, List<BomDetailPackingVO>> groupByKitNumber = currentMaterialPackingList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getKitNumber, TreeMap::new, Collectors.toList()));
            for (Map.Entry<Integer, List<BomDetailPackingVO>> kitNumberEntry : groupByKitNumber.entrySet()) {
                Integer kitNumber = kitNumberEntry.getKey();
                TreeMap<Integer, List<Integer>> mainVersionMap = kitNumberTreeMap.get(kitNumber);
                List<BomDetailPackingVO> currentKitNumberList = kitNumberEntry.getValue();
                TreeMap<Integer, List<BomDetailPackingVO>> groupByMainVersion = currentKitNumberList.stream().collect(Collectors.groupingBy(BomDetailPackingVO::getMainVersion, TreeMap::new, Collectors.toList()));
                for (Map.Entry<Integer, List<BomDetailPackingVO>> mainVersionEntry : groupByMainVersion.entrySet()) {
                    Integer mainVersion = mainVersionEntry.getKey();
                    List<Integer> subVersionList = mainVersionMap.get(mainVersion);
                    List<BomDetailPackingVO> currentMainVersionList = mainVersionEntry.getValue();
                    List<BomDetailPackingVO> sortedList = currentMainVersionList.stream().sorted(Comparator.comparing(BomDetailPackingVO::getSubVersion)).toList();
                    for (BomDetailPackingVO bomDetailPackingVO : sortedList) {
                        LocalDate enableDate = bomDetailPackingVO.getEnableDate();
                        LocalDate disableDate = bomDetailPackingVO.getDisableDate();
                        EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
                        if (enableStaus == EnableStaus.DISABLE) {
                            continue;
                        }
                        Long versionId = bomDetailPackingVO.getVersionId();
                        if (Objects.equals(versionId, packingVersionId)) {
                            // 当前的包材版本是要变更的包材版本，跳过
                            continue;
                        }
                        Integer newVersion = versionIdVersionMap.get(versionId);
                        // 变更规则：1套装号变更 将套装号 + 1，子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
                        if (newVersion == null) {
                            if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                                Integer latestKitNumber = kitNumberTreeMap.lastKey();
                                int newKitNumber = latestKitNumber + 1;
                                kitNumberTreeMap.put(newKitNumber, new TreeMap<>());
                                versionIdVersionMap.put(versionId, newKitNumber);
                                bomDetailPackingVO.setNewKitNumber(newKitNumber);
                                bomDetailPackingVO.setMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                                Integer latestMainVersion = mainVersionMap.lastKey();
                                int newMainVersion = latestMainVersion + 1;
                                mainVersionMap.put(newMainVersion, List.of());
                                versionIdVersionMap.put(versionId, newMainVersion);
                                bomDetailPackingVO.setKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setNewMainVersion(newMainVersion);
                                bomDetailPackingVO.setSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                                Integer latestSubVersion = subVersionList.getLast();
                                int newSubVersion = latestSubVersion + 1;
                                subVersionList.add(newSubVersion);
                                versionIdVersionMap.put(versionId, newSubVersion);
                                bomDetailPackingVO.setKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setNewSubVersion(newSubVersion);
                            }
                        } else {
                            if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                                bomDetailPackingVO.setNewKitNumber(newVersion);
                                bomDetailPackingVO.setMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                                bomDetailPackingVO.setKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setNewMainVersion(newVersion);
                                bomDetailPackingVO.setSubVersion(1);
                            }
                            if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                                bomDetailPackingVO.setKitNumber(bomDetailPackingVO.getKitNumber());
                                bomDetailPackingVO.setMainVersion(bomDetailPackingVO.getMainVersion());
                                bomDetailPackingVO.setNewSubVersion(newVersion);
                            }
                        }
                    }
                }
            }
        }
        //查询物料信息
        List<MaterialSimpleVO> materialList = materialMapper.selectSimpleMaterialByIds(materialIds);
        Map<Long, MaterialSimpleVO> materialIdMap = materialList.stream().filter(Objects::nonNull).filter(e -> e.getId() != null).collect(Collectors.toMap(MaterialSimpleVO::getId, Function.identity(), (v1, v2) -> v2));
        //构建result
        List<InvolveBomAndProductVO> involveList = new ArrayList<>();
        LocalDate now = LocalDate.now();
        LocalDate threeYearsLater = now.plusYears(3L);
        for (Long productId : productIds) {
            MaterialSimpleVO materialSimpleVO = materialIdMap.get(productId);
            if (materialSimpleVO == null) {
                log.error("存在不存在的物料：{}", productId);
                continue;
            }
            // 当前产品的所有bom信息
            List<BomEntity> currentBomList = bomGroupByProductMap.get(productId);
            if (currentBomList == null || currentBomList.isEmpty()) {
                log.error("产品id：{} 没有关联bom", productId);
                continue;
            }
            // 按照bom主版本号分组，并对每个分组内的bom按照bom次版本号排序
            TreeMap<Integer, List<Integer>> groupAndSortMap = currentBomList.stream().collect(Collectors.groupingBy(BomEntity::getMainVersion, TreeMap::new, Collectors.collectingAndThen(Collectors.toList(), list -> list.stream().map(BomEntity::getSubVersion).sorted().toList())));
            List<Integer> mainVersionSortedList = new ArrayList<>(groupAndSortMap.keySet());
            // 对bom信息进行排序，先按照bom主版本号排序，再按照bom次版本号排序
            List<BomEntity> sortedBomList = currentBomList.stream().sorted(Comparator.comparing(BomEntity::getMainVersion).thenComparing(BomEntity::getSubVersion)).toList();
            InvolveBomAndProductVO productVO = new InvolveBomAndProductVO();
            productVO.setProductId(productId);
            productVO.setMaterialCode(materialSimpleVO.getMaterialCode());
            productVO.setMaterialName(materialSimpleVO.getMaterialName());
            productVO.setMaterialSpec(materialSimpleVO.getMaterialSpec());
            // 对应的bom信息
            List<InvolveBomVO> involveBomList = new ArrayList<>(currentBomList.size());
            for (BomEntity bomEntity : sortedBomList) {
                LocalDate enableDate = bomEntity.getEnableDate();
                LocalDate disableDate = bomEntity.getDisableDate();
                EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
                if (enableStaus == EnableStaus.DISABLE) {
                    // 跳过已停用的bom
                    continue;
                }
                Integer mainVersion = bomEntity.getMainVersion();
                Integer subVersion = bomEntity.getSubVersion();
                Long bomId = bomEntity.getId();
                List<BomDetailPackingVO> currentPackingList = bomIdPackingMap.get(bomId);
                if (currentPackingList == null || currentPackingList.isEmpty()) {
                    log.error("bom id：{} 没有关联包材版本", bomId);
                    continue;
                }
                InvolveBomVO bomVO = new InvolveBomVO();
                bomVO.setBomId(bomId);
                bomVO.setMainVersion(mainVersion);
                bomVO.setSubVersion(subVersion);
                bomVO.setEnableDate(enableDate);
                bomVO.setDisableDate(disableDate);
                bomVO.setEnableStatus(enableStaus.getCode());
                // 新bom版本号
                // 变更规则：1套装号变更：bom主版本号 +1 包材主版本号，子版本好变更：bom子版本号+1
                // 一个产品有很多个bom, 这些bom都要升级，并不能直接简单的+1
                if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                    Integer latestMainVersion = mainVersionSortedList.getLast();
                    int mianVersion = latestMainVersion + 1;
                    bomVO.setNewMainVersion(mianVersion);
                    bomVO.setNewSubVersion(subVersion);
                    mainVersionSortedList.add(mianVersion);

                }
                if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE || packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                    List<Integer> subVersionList = groupAndSortMap.get(mainVersion);
                    Integer latestSubVersion = subVersionList.getLast();
                    int newSubVersion = latestSubVersion + 1;
                    bomVO.setMainVersion(mainVersion);
                    bomVO.setNewSubVersion(newSubVersion);
                    subVersionList.add(newSubVersion);
                }
                bomVO.setNewEnableDate(now);
                bomVO.setNewDisableDate(threeYearsLater);
                // bom关联的包材版本
                List<InvolvePackingVO> packingList = new ArrayList<>(currentPackingList.size());
                for (BomDetailPackingVO bomDetailPackingVO : currentPackingList) {
                    Long versionId = bomDetailPackingVO.getVersionId();
                    Long materialId = bomDetailPackingVO.getMaterialId();
                    Integer kitNumber = bomDetailPackingVO.getKitNumber();
                    Integer packingMainVersion = bomDetailPackingVO.getMainVersion();
                    Integer packingSubVersion = bomDetailPackingVO.getSubVersion();
                    if (Objects.equals(versionId, packingVersionId)) {
                        continue;
                    }
                    MaterialSimpleVO currentPackingMaterial = materialIdMap.get(materialId);
                    if (currentPackingMaterial == null) {
                        log.error("不存在的物料：{}", materialId);
                        continue;
                    }
                    InvolvePackingVO packingVO = new InvolvePackingVO();
                    packingVO.setPackingId(versionId);
                    packingVO.setKitNumber(kitNumber);
                    packingVO.setMainVersion(packingMainVersion);
                    packingVO.setSubVersion(packingSubVersion);
                    packingVO.setMaterialCode(currentPackingMaterial.getMaterialCode());
                    packingVO.setMaterialName(currentPackingMaterial.getMaterialName());
                    packingVO.setMaterialSpec(currentPackingMaterial.getMaterialSpec());
                    packingVO.setUnitName(currentPackingMaterial.getUnitName());
                    packingVO.setEnableDate(bomDetailPackingVO.getEnableDate());
                    packingVO.setDisableDate(bomDetailPackingVO.getDisableDate());
                    packingVO.setEnableStatus(EnableStaus.calculateStatus(bomDetailPackingVO.getEnableDate(), bomDetailPackingVO.getDisableDate()).getCode());
                    packingVO.setNewKitNumber(bomDetailPackingVO.getKitNumber());
                    packingVO.setNewMainVersion(bomDetailPackingVO.getMainVersion());
                    packingVO.setNewSubVersion(bomDetailPackingVO.getSubVersion());
                }
                bomVO.setPackingList(packingList);
                involveBomList.add(bomVO);
            }
            productVO.setBomList(involveBomList);
            involveList.add(productVO);
        }
        result.setInvolveList(involveList);
        return result;
    }

    /**
     * 获取包材版本对应的包材id
     * @param dataId 包材版本id
     * @return 包材id
     */
    @Override
    public Long getMainLockId(Long dataId) {
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.select(PackingVersionEntity::getMaterialId);
        queryWrapper.eq(PackingVersionEntity::getId, dataId);
        PackingVersionEntity packingVersionEntity = this.getOne(queryWrapper, false);
        if (packingVersionEntity == null || packingVersionEntity.getMaterialId() == null) {
            throw new CommonException("包材版本不存在");
        }
        return packingVersionEntity.getMaterialId();
    }

    /**
     * 根据包材id获取所有关联到的包材版本id
     * @param lockId 包材id
     * @return 包材版本id列表
     */
    @Override
    public List<Long> getRelatedLockIdList(Long lockId) {
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.select(PackingVersionEntity::getId);
        queryWrapper.eq(PackingVersionEntity::getMaterialId, lockId);
        return this.list(queryWrapper).stream().map(PackingVersionEntity::getId).toList();
    }

    @Override
    public String getRelatedBusinessName() {
        return "包材版本";
    }

    /**
     * 根据包材id和物料id集合获取所有可用的包材版本
     * @param kitId 包材id
     * @param materialIdSet 物料id集合
     * @return 包材版本列表
     */
    @Override
    public List<PackingVersionEntity> getAllAvailablePackingVersionByKitAndMaterialIds(Long kitId, Set<Long> materialIdSet) {
        LambdaQueryWrapper<KitDetailEntity> kitDetailQueryWrapper = Wrappers.lambdaQuery(KitDetailEntity.class);
        kitDetailQueryWrapper.eq(KitDetailEntity::getKitId, kitId);
        kitDetailQueryWrapper.in(KitDetailEntity::getMaterialId, materialIdSet);
        List<KitDetailEntity> kitDetailEntityList = kitDetailMapper.selectList(kitDetailQueryWrapper);
        if (kitDetailEntityList.isEmpty()) {
            return List.of();
        }
        List<Long> versionIds = new ArrayList<>(kitDetailEntityList.size());
        kitDetailEntityList.forEach(kitDetailEntity -> versionIds.add(kitDetailEntity.getPackingVersionId()));
        return this.listByIds(versionIds);
    }

    /**
     * 根据关键字查询包材
     * @param queryForm 查询条件
     * @return 包材列表
     */
    @Override
    public PageResult<MaterialSimpleVO> getPackingMaterial(MaterialUnionQueryForm queryForm) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(pageIndex, pageSize);
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectMaterialForPackingByQueryForm(page, queryForm);
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), pageResult);
    }

    @Override
    public List<SourceVO> getBatchSourceInfo(Collection<SourceForm> sourceForms) {
        List<Long> ids = new  ArrayList<>(sourceForms.size() << 1);
        for (SourceForm sourceForm : sourceForms) {
            ids.add(sourceForm.getSourceId());
            ids.add(sourceForm.getDestId());
        }
        List<PackingVersionEntity> packingVersionEntityList = this.listByIds(ids);
        if (packingVersionEntityList.isEmpty()) {
            return List.of();
        }
        Map<Long, PackingVersionEntity> packingVersionIdMap = packingVersionEntityList.stream().collect(Collectors.toMap(PackingVersionEntity::getId, Function.identity(), (v1, v2) -> v1));
        List<SourceVO> result = new ArrayList<>(sourceForms.size());
        for (SourceForm sourceForm : sourceForms) {
            Long sourceId = sourceForm.getSourceId();
            Long destId = sourceForm.getDestId();
            PackingVersionEntity sourceEntity = packingVersionIdMap.get(sourceId);
            PackingVersionEntity destEntity = packingVersionIdMap.get(destId);
            if (sourceEntity == null || destEntity == null) {
                continue;
            }
            SourceVO sourceVO = new SourceVO();
            sourceVO.setSourceId(sourceId);
            sourceVO.setSourceDestId(destId);
            sourceVO.setSourceVersion("T" + String.format("%02d", sourceEntity.getKitNumber()) + "-B" + String.format("%02d", sourceEntity.getMainVersion()) + "-" + String.format("%02d", sourceEntity.getSubVersion()));
            sourceVO.setDestVersion("T" + String.format("%02d", destEntity.getKitNumber()) + "-B" + String.format("%02d", destEntity.getMainVersion()) + "-" + String.format("%02d", destEntity.getSubVersion()));
            result.add(sourceVO);
        }
        return result;
    }

    /**
     * 选择可混用的包材版本号
     * @param kitForm 查询表单
     * @return 可混用的包材版本号列表
     */
    @Override
    public PageResult<PackingVersionSimpleVO> getPackingVersionForKit(PackingVersionKitForm kitForm) {
        Integer pageIndex = kitForm.getPageIndex();
        Integer pageSize = kitForm.getPageSize();
        Page<PackingVersionSimpleVO> page = new Page<>(pageIndex, pageSize);
        List<PackingVersionSimpleVO> list = this.baseMapper.selectPackingVersionSimpleForKit(page, kitForm);
        if (list == null ||  list.isEmpty()) {
            return PageResult.buildEmptyPage();
        }
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), list);
    }
}
