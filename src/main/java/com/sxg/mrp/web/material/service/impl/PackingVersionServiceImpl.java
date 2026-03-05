package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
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
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.vo.KitForPackingVO;
import com.sxg.mrp.web.kit.vo.KitLatestAvailableVersionVO;
import com.sxg.mrp.web.kit.vo.KitSimpleVO;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.enums.PackingChangeType;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.mapper.MaterialMapper;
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
    private KitService kitService;

    @Resource
    private BomService bomService;

    @Resource
    private BomDetailMapper bomDetailMapper;

    @Resource
    private MaterialMapper materialMapper;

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
        // 变更规则：1套装号变更 将套装号 + 1，子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
        PackingVersionPreviewChangeVO previewChangeVO = CglibBeanUtils.copy(packingVersionEntity, PackingVersionPreviewChangeVO::new);
        if (PackingChangeType.KIT_NUMBER_CHANGE.getCode().equals(changeType)) {
            KitLatestAvailableVersionVO latestVersion = kitService.getKitLatestAvailableVersion(packingVersionEntity.getKitId());
            KitEntity latestKit = latestVersion.getLatestKit();
            if (latestKit == null || Objects.equals(latestKit.getId(), packingVersionEntity.getKitId())) {
                //todo 提示词优化
                throw new CommonException("不存在比当前套装号更新的套装号，请先升级套装号后再升级包材版本");
            }
            KitForPackingVO kitVO = new KitForPackingVO();
            kitVO.setLatestKit(CglibBeanUtils.copy(latestKit, KitSimpleVO::new));
            kitVO.setAvailableList(CglibBeanUtils.copyList(latestVersion.getAvailableList(), KitSimpleVO::new));
            previewChangeVO.setSubVersion(1);
        }
        if (PackingChangeType.MAIN_VERSION_CHANGE.getCode().equals(changeType)) {
            previewChangeVO.setMainVersion(packingVersionEntity.getMainVersion() + 1);
            previewChangeVO.setSubVersion(1);
        }
        if (PackingChangeType.SUB_VERSION_CHANGE.getCode().equals(changeType)) {
            previewChangeVO.setSubVersion(packingVersionEntity.getSubVersion() + 1);
        }
        return  previewChangeVO;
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
     * @param changeForm 包材版本变更表单
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void savePackingVersionChange(PackingVersionChangeForm changeForm) {
        //todo 逻辑待确认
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
        List<BomEntity> bomList = bomService.getAvailBomByProductIds(productIds);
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
        Map<Long, List<BomDetailPackingVO>> bomIdPackingMap = new HashMap<>(64);
        Set<Long> KitIds = new HashSet<>(bomDetailPackingList.size());
        for (BomDetailPackingVO bomDetailPackingVO : bomDetailPackingList) {
            materialIds.add(bomDetailPackingVO.getMaterialId());
            bomIdPackingMap.computeIfAbsent(bomDetailPackingVO.getBomId(), k -> new ArrayList<>()).add(bomDetailPackingVO);
            KitIds.add(bomDetailPackingVO.getKitId());
        }
        //查询包材版本对应的最新套装号
        Map<Long, KitLatestAvailableVersionVO> kitLatestAvailableVersionMap = new HashMap<>();
        if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
            kitLatestAvailableVersionMap = kitService.getKitLatestAvailableVersionByKitIds(KitIds);
            for (Long kitId : KitIds) {
                if (!kitLatestAvailableVersionMap.containsKey(kitId) || kitLatestAvailableVersionMap.get(kitId).getLatestKit() == null || Objects.equals(kitLatestAvailableVersionMap.get(kitId).getLatestKit().getId(), kitId)) {
                    // todo 提示词优化
                    throw new CommonException("存在没有新套装号的包材版本！");
                }
            }
        }
        List<KitEntity> kitEntityList = kitService.listByIds(KitIds);
        Map<Long, KitEntity> kitIdMap = kitEntityList.stream().filter(Objects::nonNull).filter(e -> e.getId() != null).collect(Collectors.toMap(KitEntity::getId, Function.identity(), (v1, v2) -> v2));
        //查询物料信息
        List<MaterialSimpleVO> materialList = materialMapper.selectSimpleMaterialByIds(materialIds);
        Map<Long, MaterialSimpleVO> materialIdMap = materialList.stream().filter(Objects::nonNull).filter(e -> e.getId() != null).collect(Collectors.toMap(MaterialSimpleVO::getId, Function.identity(), (v1, v2) -> v2));
        //构建result
        List<InvolveBomAndProductVO> involveList = new ArrayList<>();
        LocalDate now = LocalDate.now();
        LocalDate threeYearsLater = now.plusYears(3);
        for (Long productId : productIds) {
            MaterialSimpleVO materialSimpleVO = materialIdMap.get(productId);
            if (materialSimpleVO == null) {
                log.error("存在不存在的物料：{}", productId);
                continue;
            }
            List<BomEntity> currentBomList = bomGroupByProductMap.get(productId);
            if (currentBomList == null || currentBomList.isEmpty()) {
                log.error("产品id：{} 没有关联bom", productId);
                continue;
            }
            InvolveBomAndProductVO productVO = new InvolveBomAndProductVO();
            productVO.setProductId(productId);
            productVO.setMaterialCode(materialSimpleVO.getMaterialCode());
            productVO.setMaterialName(materialSimpleVO.getMaterialName());
            productVO.setMaterialSpec(materialSimpleVO.getMaterialSpec());
            // 对应的bom信息
            List<InvolveBomVO> involveBomList = new ArrayList<>(currentBomList.size());
            for (BomEntity bomEntity : currentBomList) {
                Long bomId = bomEntity.getId();
                List<BomDetailPackingVO> currentPackingList = bomIdPackingMap.get(bomId);
                if (currentPackingList == null || currentPackingList.isEmpty()) {
                    log.error("bom id：{} 没有关联包材版本", bomId);
                    continue;
                }
                InvolveBomVO bomVO = new InvolveBomVO();
                bomVO.setBomId(bomId);
                bomVO.setMainVersion(bomEntity.getMainVersion());
                bomVO.setSubVersion(bomEntity.getSubVersion());
                bomVO.setEnableDate(bomEntity.getEnableDate());
                bomVO.setDisableDate(bomEntity.getDisableDate());
                bomVO.setEnableStatus(EnableStaus.calculateStatus(bomEntity.getEnableDate(), bomEntity.getDisableDate()).getCode());
                // 新bom版本号
                // 变更规则：1套装号变更：bom主版本号 +1 包材主版本号，子版本好变更：bom子版本号+1
                if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                    bomVO.setNewMainVersion(bomEntity.getMainVersion() + 1);
                    bomVO.setNewSubVersion(bomEntity.getSubVersion());
                }
                if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE || packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                    bomVO.setMainVersion(bomEntity.getMainVersion());
                    bomVO.setNewSubVersion(bomEntity.getSubVersion() + 1);
                }
                bomVO.setNewEnableDate(now);
                bomVO.setNewDisableDate(threeYearsLater);
                // bom关联的包材版本
                List<InvolvePackingVO> packingList = new ArrayList<>(currentPackingList.size());
                for (BomDetailPackingVO bomDetailPackingVO : currentPackingList) {
                    Long kitId = bomDetailPackingVO.getKitId();
                    KitEntity kitEntity = kitIdMap.get(kitId);
                    if (kitEntity == null) {
                        log.error("不存在的套装号：{}", kitId);
                        continue;
                    }
                    KitLatestAvailableVersionVO kitLatestAvailableVersion = new KitLatestAvailableVersionVO();
                    if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                        kitLatestAvailableVersion = kitLatestAvailableVersionMap.get(kitId);
                        if (kitLatestAvailableVersion == null || kitLatestAvailableVersion.getLatestKit() == null || Objects.equals(kitLatestAvailableVersion.getLatestKit().getId(), kitId)) {
                            log.error("套装号id：{} 没有最新套装号", kitId);
                            continue;
                        }
                    }
                    MaterialSimpleVO currentPackingMaterial = materialIdMap.get(bomDetailPackingVO.getMaterialId());
                    if (currentPackingMaterial == null) {
                        log.error("不存在的物料：{}", bomDetailPackingVO.getMaterialId());
                        continue;
                    }
                    InvolvePackingVO packingVO = new InvolvePackingVO();
                    packingVO.setPackingId(bomDetailPackingVO.getVersionId());
                    KitSimpleVO kitSimpleVO = new KitSimpleVO();
                    kitSimpleVO.setKitId(kitEntity.getId());
                    kitSimpleVO.setKitNumber(kitEntity.getKitNumber());
                    packingVO.setKitSimpleVO(kitSimpleVO);
                    packingVO.setMainVersion(bomDetailPackingVO.getMainVersion());
                    packingVO.setSubVersion(bomDetailPackingVO.getSubVersion());
                    packingVO.setMaterialCode(currentPackingMaterial.getMaterialCode());
                    packingVO.setMaterialName(currentPackingMaterial.getMaterialName());
                    packingVO.setMaterialSpec(currentPackingMaterial.getMaterialSpec());
                    packingVO.setUnitName(currentPackingMaterial.getUnitName());
                    packingVO.setEnableDate(bomDetailPackingVO.getEnableDate());
                    packingVO.setDisableDate(bomDetailPackingVO.getDisableDate());
                    packingVO.setEnableStatus(EnableStaus.calculateStatus(bomDetailPackingVO.getEnableDate(), bomDetailPackingVO.getDisableDate()).getCode());
                    // 变更规则：1套装号变更 将套装号 + 1，子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
                    if (packingChangeType == PackingChangeType.KIT_NUMBER_CHANGE) {
                        KitEntity latestKit = kitLatestAvailableVersion.getLatestKit();
                        KitForPackingVO kitForPackingVO = new KitForPackingVO();
                        KitSimpleVO latestKitSimpleVO = new KitSimpleVO();
                        latestKitSimpleVO.setKitId(latestKit.getId());
                        latestKitSimpleVO.setKitNumber(latestKit.getKitNumber());
                        kitForPackingVO.setLatestKit(latestKitSimpleVO);
                        List<KitEntity> availableList = kitLatestAvailableVersion.getAvailableList();
                        List<KitSimpleVO> kitSimpleVOList = new ArrayList<>(availableList.size());
                        availableList.forEach(availableKit -> {
                            KitSimpleVO simpleVO = new KitSimpleVO();
                            simpleVO.setKitId(availableKit.getId());
                            simpleVO.setKitNumber(availableKit.getKitNumber());
                            kitSimpleVOList.add(simpleVO);
                        });
                        kitForPackingVO.setAvailableList(kitSimpleVOList);
                        packingVO.setNewKit(kitForPackingVO);
                        packingVO.setNewMainVersion(bomDetailPackingVO.getMainVersion());
                        packingVO.setNewSubVersion(1);
                    }
                    if (packingChangeType == PackingChangeType.MAIN_VERSION_CHANGE) {
                        packingVO.setNewMainVersion(bomDetailPackingVO.getMainVersion() + 1);
                        packingVO.setNewSubVersion(1);
                    }
                    if (packingChangeType == PackingChangeType.SUB_VERSION_CHANGE) {
                        packingVO.setNewSubVersion(bomDetailPackingVO.getSubVersion() + 1);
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
