package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.leaf.snowflake.SnowflakeService;
import com.sxg.mrp.enums.EnableStaus;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.web.approval.enums.ApprovalBizType;
import com.sxg.mrp.web.approval.enums.ApprovalOperateType;
import com.sxg.mrp.web.approval.form.ApprovalForm;
import com.sxg.mrp.web.approval.service.ApprovalService;
import com.sxg.mrp.web.approval.vo.ApprovalResult;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.mapper.BomDetailMapper;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.BomDetailPackingVO;
import com.sxg.mrp.web.bom.vo.BomSimpleVO;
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
        for (PackingVersionResultVO packingVersionResultVO : result) {
            packingVersionIds.add(packingVersionResultVO.getId());
            changeIds.add(packingVersionResultVO.getChangeReason());
        }
        //查询变更原因描述
        Map<Long, String> changeReasonMap = packingVersionChangeReasonService.getChangeReasonMapByIds(changeIds);
        //查询包材版本被产成品引用次数
        List<IdCountVO> idCountVOList = this.baseMapper.countProductReferenceTimes(packingVersionIds);
        Map<Long, Long> idCountMap = idCountVOList.stream().collect(java.util.stream.Collectors.toMap(IdCountVO::getId, IdCountVO::getTimes));
        //查询关联文件
        for (PackingVersionResultVO packingVersionResultVO : result) {
            packingVersionResultVO.setUnionProductNumber(idCountMap.get(packingVersionResultVO.getId()));
            packingVersionResultVO.setChangeReasonDesc(changeReasonMap.get(packingVersionResultVO.getChangeReason()));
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
     * @param setNumber 套装号
     * @param mainVersion 主版本号
     * @param subVersion 子版本号
     */
    @Override
    public void validatePackingVersionAvailable(Long packingMaterialId, Integer setNumber, Integer mainVersion, Integer subVersion) {
        LambdaQueryWrapper<PackingVersionEntity> queryWrapper = Wrappers.lambdaQuery(PackingVersionEntity.class);
        queryWrapper.eq(PackingVersionEntity::getMaterialId, packingMaterialId);
        //todo 套装号查询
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
        PackingVersionEntity upgradeEntity = new PackingVersionEntity();
        upgradeEntity.setMaterialId(versionEntity.getMaterialId());
        upgradeEntity.setEnableDate(changeForm.getNewEnableDate());
        upgradeEntity.setDisableDate(changeForm.getNewDisableDate());
        upgradeEntity.setChangeType(changeType);
        upgradeEntity.setChangeReason(changeReasonId);
        upgradeEntity.setFromVersionId(versionEntity.getId());
        upgradeEntity.setDescription(changeForm.getChangeDescription());
        upgradeEntity.setRemark(changeForm.getRemark());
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
        Map<Long, Integer> latestVersionMap = new HashMap<>(128);
        //开始生成
        // todo 明天继续，按照产品分组并排序
        List<BomForPackingUpgradeForm> bomFormList = changeForm.getBomFormList();
        List<Long> bomIds = bomFormList.stream().map(BomForPackingUpgradeForm::getBomId).toList();
        List<BomEntity> originBomList = bomService.listByIds(bomIds);
        Map<Long, BomEntity> originBomMap = originBomList.stream().collect(Collectors.toMap(BomEntity::getId, Function.identity(), (v1, v2) -> v2));
        int bomSize = bomFormList.size();
        int bomDetailSize = bomSize << 1;
        List<BomEntity> bomInsertList = new ArrayList<>(bomSize);
        List<BomEntity> bomUpdateList = new ArrayList<>(bomSize);
        List<PackingVersionEntity> packingInsertList = new ArrayList<>(bomDetailSize);
        List<PackingVersionEntity> packingUpdateList = new ArrayList<>(bomDetailSize);
        for (BomForPackingUpgradeForm upgradeForm : bomFormList) {
            Long bomId = upgradeForm.getBomId();
            if (!bomIdSet.contains(bomId)) {
                throw new CommonException("BOM ID 为" + bomId + "不在当前包材版本所关联的BOM中");
            }
            BomEntity originBom = originBomMap.get(bomId);
            //新版本是否保留
            Boolean newVersionRetained = upgradeForm.getNewVersionRetained();
            if (!newVersionRetained) {
                LocalDate disableDate = upgradeForm.getDisableDate();
                if (disableDate != null) {
                    BomEntity updateEntity = new BomEntity();
                    updateEntity.setId(originBom.getId());
                    updateEntity.setVersion(originBom.getVersion());
                    updateEntity.setDisableDate(disableDate);
                    bomUpdateList.add(updateEntity);
                }
                continue;
            }
            long newBomId = snowflakeService.getId();
            LocalDate newEnableDate = upgradeForm.getNewEnableDate();
            LocalDate newDisableDate = upgradeForm.getNewDisableDate();
            BomEntity newBom = new BomEntity();
            newBom.setId(newBomId);
            newBom.setMaterialId(originBom.getMaterialId());
            newBom.setEnableDate(newEnableDate);
            newBom.setDisableDate(newDisableDate);
            newBom.setEnableStatus(EnableStaus.calculateStatus(newEnableDate, newDisableDate).getCode());
            newBom.setFromId(originBom.getId());
            // 新bom版本号
            // 变更规则：1套装号变更：bom主版本号 +1 包材主版本号，子版本好变更：bom子版本号+1
            if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                //todo 明天继续
            }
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
        // 多个bom引用了同一个包材的相同版本，只生成一个，考虑使用Map, key为包材版本id，value为最新的包材版本信息
        Map<Long, Integer> latestVersionMap = new HashMap<>(128);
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
                    List<Integer> mianVersionList = groupAndSortMap.get(mainVersion);
                    Integer latestSubVersion = mianVersionList.getLast();
                    int newSubVersion = latestSubVersion + 1;
                    bomVO.setMainVersion(mainVersion);
                    bomVO.setNewSubVersion(newSubVersion);
                    mianVersionList.add(newSubVersion);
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
                    TreeMap<Integer, TreeMap<Integer, List<Integer>>> currentMaterialVersionMap = materialIdPackingVersionMap.get(materialId);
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
                    // 变更规则：1套装号变更 将套装号 + 1，子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
                    Integer latestVersion = latestVersionMap.get(versionId);
                    if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                        if (latestVersion != null) {
                            packingVO.setKitNumber(latestVersion);
                        } else {
                            Integer currentLatestKitNumber = currentMaterialVersionMap.lastKey();
                            int latestKitNumber = currentLatestKitNumber + 1;
                            packingVO.setKitNumber(latestKitNumber);
                            latestVersionMap.put(versionId, latestKitNumber);
                            currentMaterialVersionMap.put(latestKitNumber, new TreeMap<>());
                        }
                        packingVO.setSubVersion(1);

                    }
                    if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                        if (latestVersion != null) {
                            packingVO.setNewMainVersion(latestVersion);
                        } else {
                            TreeMap<Integer, List<Integer>> currentMainVersionMap = currentMaterialVersionMap.get(kitNumber);
                            Integer currentLatestMainVersion = currentMainVersionMap.lastKey();
                            int latestMainVersion = currentLatestMainVersion + 1;
                            packingVO.setNewMainVersion(latestMainVersion);
                            latestVersionMap.put(versionId, latestMainVersion);
                            currentMainVersionMap.put(latestMainVersion, new ArrayList<>());
                        }
                        packingVO.setSubVersion(1);
                    }
                    if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                        if (latestVersion != null) {
                            packingVO.setNewSubVersion(latestVersion);
                        } else {
                            TreeMap<Integer, List<Integer>> currentMainVersionMap = currentMaterialVersionMap.get(kitNumber);
                            List<Integer> currentSubVersionList = currentMainVersionMap.get(packingMainVersion);
                            Integer currentLatestSubVersion = currentSubVersionList.getLast();
                            int latestSubVersion = currentLatestSubVersion + 1;
                            packingVO.setNewSubVersion(latestSubVersion);
                            latestVersionMap.put(versionId, latestSubVersion);
                            currentSubVersionList.add(latestSubVersion);
                        }
                    }
                }
                bomVO.setPackingList(packingList);
                involveBomList.add(bomVO);
            }
            productVO.setBomList(involveBomList);
            involveList.add(productVO);
        }
        //bom关联的包材版本 可能存在重复的包材版本。操作可能存在冲突，这个如何解决
        //bom关联的包材版本要升级，牵扯到一开始最初的包材版本升级的一些列问题
        result.setInvolveList(involveList);
        return result;
    }
}
