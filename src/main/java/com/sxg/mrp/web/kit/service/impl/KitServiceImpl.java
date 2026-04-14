package com.sxg.mrp.web.kit.service.impl;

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
import com.sxg.mrp.web.approval.form.ApprovalForm;
import com.sxg.mrp.web.approval.service.ApprovalService;
import com.sxg.mrp.web.approval.vo.ApprovalResult;
import com.sxg.mrp.web.file.FileVO;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.form.*;
import com.sxg.mrp.web.kit.mapper.KitMapper;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.service.KitFileService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.form.KitDetailAddForm;
import com.sxg.mrp.web.kit.vo.KitResultVO;
import com.sxg.mrp.web.kit.vo.KitUpgradePreviewVO;
import com.sxg.mrp.web.kit.vo.KitVO;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.service.MaterialService;
import com.sxg.mrp.web.material.vo.MaterialSimpleVO;
import com.sxg.mrp.web.user.entity.UserEntity;
import com.sxg.mrp.web.user.service.UserService;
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
 * @date: 2026/2/3 13:46
 */
@Slf4j
@Service
public class KitServiceImpl extends ServiceImpl<KitMapper, KitEntity> implements KitService {

    @Resource
    private MaterialService materialService;

    @Resource
    private KitDetailService kitDetailService;

    @Resource
    private KitFileService kitFileService;

    @Resource
    private UserService userService;

    @Resource
    private ApprovalService approvalService;

    @Resource
    private SnowflakeService snowflakeService;

    @Resource
    private SourceTypeHelper sourceTypeHelper;

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void addKit(KitAddForm kitAddForm) {
        Long materialId = kitAddForm.getMaterialId();
        boolean isProduction = materialService.isProduction(materialId);
        if (!isProduction) {
            throw new CommonException("非产成品物料不能添加套装号");
        }
        //校验该产成品是否存在过套装号记录
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.eq(KitEntity::getMaterialId, materialId);
        queryWrapper.last("limit 1");
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new CommonException("该产成品已存在套装号记录,请从现有套装号中升级或编辑");
        }
        List<KitDetailAddForm> details = kitAddForm.getDetails();
        Set<String> kitDetailSet = new HashSet<>(details.size());
        for (KitDetailAddForm detail : details) {
            String key = detail.getMaterialId() + "-" + detail.getPackingVersionId();
            if (!kitDetailSet.add(key)) {
                throw new CommonException("套装号明细重复");
            }
        }
        List<Long> materialIds = new ArrayList<>(details.size());
        for (KitDetailAddForm detail : details) {
            materialIds.add(detail.getMaterialId());
        }
        boolean isAllPacking = materialService.isAllPacking(materialIds);
        if (!isAllPacking) {
            throw new CommonException("套装号明细中存在非包材物料");
        }
        KitEntity kitEntity = new KitEntity();
        kitEntity.setMaterialId(materialId);
        kitEntity.setKitNumber(kitAddForm.getKitNumber());
        kitEntity.setEnableDate(kitAddForm.getEnableDate());
        kitEntity.setDisableDate(kitAddForm.getDisableDate());
        kitEntity.setEnableStatus(EnableStaus.calculateStatus(kitAddForm.getEnableDate(), kitAddForm.getDisableDate()).getCode());
        kitEntity.setDescription(kitAddForm.getDescription());
        this.save(kitEntity);
        Long kitId = kitEntity.getId();
        Long fileSessionId = kitAddForm.getFileSessionId();
        if (fileSessionId != null) {
            this.kitFileService.saveKitFile(kitId, fileSessionId);
        }
        List<KitDetailEntity> detailEntities = new ArrayList<>(details.size());
        for (KitDetailAddForm detail : details) {
            KitDetailEntity detailEntity = new KitDetailEntity();
            detailEntity.setKitId(kitId);
            detailEntity.setMaterialId(detail.getMaterialId());
            detailEntity.setPackingVersionId(detail.getPackingVersionId());
            detailEntities.add(detailEntity);
        }
        this.kitDetailService.saveBatch(detailEntities);
        this.approvalKit(kitEntity, ApprovalOperateType.ADD);
    }

    /**
     * 分页查询套装号
     * @param queryForm 查询条件
     * @return 套装号列表
     */
    @Override
    public PageResult<KitResultVO> getKitByPage(KitQueryForm queryForm) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        Page<?> page = new Page<>(pageIndex, pageSize);
        List<KitResultVO> result = this.baseMapper.selectKitByPage(page, queryForm);
        if (result == null || result.isEmpty()) {
            return PageResult.buildEmptyPage(pageIndex, pageSize);
        }
        Set<Long> userIds = new HashSet<>(result.size());
        Set<Long> materialIds = new HashSet<>(result.size());
        Map<Integer, List<SourceForm>> sourceFormMap = new HashMap<>();
        for (KitResultVO kitResultVO : result) {
            userIds.add(kitResultVO.getCreator());
            userIds.add(kitResultVO.getEditor());
            materialIds.add(kitResultVO.getMaterialId());
            Long sourceId = kitResultVO.getSourceId();
            Long destId = kitResultVO.getSourceDestId();
            if (sourceId != null && destId != null) {
                sourceFormMap.computeIfAbsent(kitResultVO.getSourceType(), k -> new ArrayList<>()).add(new SourceForm(sourceId, destId));
            }
        }
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.select(KitEntity::getId, KitEntity::getMaterialId, KitEntity::getCreated);
        queryWrapper.in(KitEntity::getMaterialId, materialIds);
        List<KitEntity> kitEntityList = this.list(queryWrapper);
        List<UserEntity> userEntityList = userService.listByIds(userIds);
        Map<Long, String> userIdNameMap = userEntityList.stream().collect(Collectors.toMap(UserEntity::getId, UserEntity::getUsername, (v1, v2) -> v2));
        Map<SourceOptionKey, SourceVO> sourceInfoMap = sourceTypeHelper.getSourceInfo(sourceFormMap);
        for (KitResultVO kitResultVO : result) {
            Long materialId = kitResultVO.getMaterialId();
            LocalDateTime created = kitResultVO.getCreated();
            kitResultVO.setCreatorName(userIdNameMap.get(kitResultVO.getCreator()));
            kitResultVO.setEditorName(userIdNameMap.get(kitResultVO.getEditor()));
            kitResultVO.setHistoryKitNumber((int) kitEntityList.stream().filter(e -> Objects.equals(e.getMaterialId(), materialId) && e.getCreated().isBefore(created)).count());
            Integer sourceType = kitResultVO.getSourceType();
            Long sourceId = kitResultVO.getSourceId();
            Long destId = kitResultVO.getSourceDestId();
            if (sourceType != null && sourceId != null && destId != null) {
                SourceType type = SourceType.of(sourceType);
                SourceVO sourceVO = sourceInfoMap.get(new SourceOptionKey(sourceType, sourceId, destId));
                kitResultVO.setSourceTypeDesc(type.getDesc());
                kitResultVO.setSourceVersion(sourceVO.getSourceVersion());
                kitResultVO.setDestVersion(sourceVO.getDestVersion());
            }
        }
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), result);
    }

    /**
     * 更新套装号日期
     * @param statusForm 套装号日期
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void updateKitDate(KitStatusForm statusForm) {
        Long id = statusForm.getId();
        LocalDate enableDate = statusForm.getEnableDate();
        LocalDate disableDate = statusForm.getDisableDate();
        if (enableDate != null && disableDate != null) {
            if (enableDate.isAfter(disableDate)) {
                throw new CommonException("启用日期不能晚于禁用日期");
            }
        }
        KitEntity kitEntity = this.getById(id);
        if (kitEntity == null) {
            throw new CommonException("套装号不存在，无法更新启用日期");
        }
        KitEntity updateEntity = new KitEntity();
        updateEntity.setId(id);
        updateEntity.setVersion(kitEntity.getVersion());
        updateEntity.setEnableDate(enableDate);
        updateEntity.setDisableDate(disableDate);
        updateEntity.setEnableStatus(EnableStaus.calculateStatus(enableDate, disableDate).getCode());
        this.updateById(updateEntity);
    }

    @Override
    public KitUpgradePreviewVO previewKitUpgrade(Long kitId) {
        KitEntity kitEntity = this.getById(kitId);
        if (kitEntity == null) {
            throw new CommonException("套装号不存在");
        }
        Long materialId = kitEntity.getMaterialId();
        MaterialEntity materialEntity = materialService.getById(materialId);
        KitUpgradePreviewVO previewVO = new KitUpgradePreviewVO();
        previewVO.setKitNumber(kitEntity.getKitNumber());
        previewVO.setMaterialName(materialEntity.getMaterialName());
        previewVO.setMaterialCode(materialEntity.getMaterialCode());
        previewVO.setMaterialSpec(materialEntity.getMaterialSpec());
        previewVO.setDescription(kitEntity.getDescription());
        previewVO.setNewKitNumber(kitEntity.getKitNumber() + 1);
        return previewVO;
    }

    /**
     * 套装号升级
     * @param upgradeForm 套装号升级参数
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void upgradeKit(KitUpgradeForm upgradeForm) {
        Long originId = upgradeForm.getOriginId();
        KitEntity originKitEntity = this.getById(originId);
        if (originKitEntity == null) {
            throw new CommonException("原套装号不存在");
        }
        int newKitNumber = originKitEntity.getKitNumber() + 1;
        Long materialId = originKitEntity.getMaterialId();
        List<KitDetailAddForm> details = upgradeForm.getDetails();
        Set<String> detailSet = new HashSet<>(details.size());
        for (KitDetailAddForm detail : details) {
            String key = detail.getMaterialId() + "-" + detail.getPackingVersionId();
            if (!detailSet.add(key)) {
                throw new CommonException("套装号明细重复");
            }
        }
        List<Long> materialIds = new ArrayList<>(details.size());
        for (KitDetailAddForm detail : details) {
            materialIds.add(detail.getMaterialId());
        }
        boolean isAllPacking = materialService.isAllPacking(materialIds);
        if (!isAllPacking) {
            throw new CommonException("套装号明细中存在非包材物料");
        }
        long newKitId = snowflakeService.getId();
        KitEntity newKitEntity = new KitEntity();
        newKitEntity.setId(newKitId);
        newKitEntity.setMaterialId(materialId);
        newKitEntity.setKitNumber(newKitNumber);
        newKitEntity.setDescription(upgradeForm.getDescription());
        newKitEntity.setFromId(originId);
        newKitEntity.setSourceType(SourceType.KIT_NUMBER_UPGRADE.getType());
        newKitEntity.setSourceId(originId);
        newKitEntity.setSourceDestId(newKitId);
        this.save(newKitEntity);
        Long fileSessionId = upgradeForm.getFileSessionId();
        if (fileSessionId != null) {
            //保存文件
            this.kitFileService.saveKitFile(newKitId, fileSessionId);
        }
        List<KitDetailEntity> detailEntities = new ArrayList<>(details.size());
        for (KitDetailAddForm detail : details) {
            KitDetailEntity detailEntity = new KitDetailEntity();
            detailEntity.setKitId(newKitId);
            detailEntity.setMaterialId(detail.getMaterialId());
            detailEntity.setPackingVersionId(detail.getPackingVersionId());
            detailEntities.add(detailEntity);
        }
        //保存套装号明细
        this.kitDetailService.saveBatch(detailEntities);
    }

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void deleteKit(Long kitId) {
        this.removeById(kitId);
    }

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void updateKit(KitUpdateForm updateForm) {
        Long id = updateForm.getId();
        KitEntity kitEntity = this.getById(id);
        if (kitEntity == null) {
            throw new CommonException("套装号不存在，无法更新");
        }
        KitEntity updateEntity = new KitEntity();
        updateEntity.setId(id);
        updateEntity.setVersion(kitEntity.getVersion());
        LocalDate enableDate = updateForm.getEnableDate();
        if (enableDate != null && !enableDate.isEqual(kitEntity.getEnableDate())) {
            updateEntity.setEnableDate(enableDate);
        }
        LocalDate disableDate = updateForm.getDisableDate();
        if (disableDate != null && !disableDate.isEqual(kitEntity.getDisableDate())) {
            updateEntity.setDisableDate(disableDate);
        }
        String description = updateForm.getDescription();
        if (StringUtils.isNotBlank(description) && !StringUtils.equals(description, kitEntity.getDescription())) {
            updateEntity.setDescription(description);
        }
        this.updateById(updateEntity);
        Long fileSessionId = updateForm.getFileSessionId();
        if (fileSessionId != null) {
            //保存文件
            this.kitFileService.saveKitFileForUpdate(id, fileSessionId);
        }
        List<KitDetailAddForm> details = updateForm.getDetails();
        if (details == null || details.isEmpty()) {
            this.kitDetailService.removeByKitId(id);
            this.approvalKit(kitEntity, ApprovalOperateType.EDIT);
            return;
        }
        Set<String> kitDetailSet = new HashSet<>(details.size());
        for (KitDetailAddForm detail : details) {
            String key = detail.getMaterialId() + "-" + detail.getPackingVersionId();
            if (!kitDetailSet.add(key)) {
                throw new CommonException("套装号明细重复");
            }
        }
        this.kitDetailService.updateKitDetailByKitIdAndDetail(id, details);
        this.approvalKit(kitEntity, ApprovalOperateType.EDIT);
    }

    /**
     * 审批套装号
     * @param kitEntity 套装号
     */
    private void approvalKit(KitEntity kitEntity, ApprovalOperateType operateType) {
        Long kitId = kitEntity.getId();
        ApprovalForm approvalForm = new ApprovalForm();
        approvalForm.setBizId(kitId);
        approvalForm.setOperateType(operateType);
        approvalForm.setBizType(ApprovalBizType.KIT_MANAGEMENT);
        ApprovalResult approvalResult = approvalService.saveBizApproval(approvalForm);
        KitEntity updateEntity = new KitEntity();
        updateEntity.setId(kitId);
        updateEntity.setApprovalId(approvalResult.getApprovalId());
        updateEntity.setApprovalStatus(approvalResult.getApprovalStatus().getCode());
        updateEntity.setLatestApprovalTime(LocalDateTime.now());
        this.updateById(updateEntity);
    }

    @Override
    public boolean checkKitIdExists(Long kitId) {
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.eq(KitEntity::getId, kitId);
        return this.exists(queryWrapper);
    }

    /**
     * 获取套装号物料
     * @param queryForm 查询表单
     * @return 套装号物料分页结果
     */
    @Override
    public PageResult<MaterialSimpleVO> getKitMaterial(MaterialUnionQueryForm queryForm) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        Page<MaterialSimpleVO> page = new Page<>(pageIndex, pageSize);
        List<MaterialSimpleVO> pageResult = this.baseMapper.selectMaterialForKitByQueryForm(page, queryForm);
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), pageResult);
    }

    /**
     * 获取主锁ID
     * 套装号升级，是对某一个套装号升级，主数据id为对应的产成品id
     * @param dataId 数据ID
     * @return 主锁ID
     */
    @Override
    public Long getMainLockId(Long dataId) {
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.select(KitEntity::getMaterialId);
        queryWrapper.eq(KitEntity::getId, dataId);
        KitEntity kitEntity = this.getOne(queryWrapper, false);
        if (kitEntity == null || kitEntity.getMaterialId() == null) {
            throw new CommonException("套装号不存在");
        }
        return kitEntity.getMaterialId();
    }

    /**
     * 获取相关锁ID列表
     * 锁id为产成品id，关联的则为改产成品下的所有套装号id集合
     * @param lockId 锁ID
     * @return 相关锁ID列表
     */
    @Override
    public List<Long> getRelatedLockIdList(Long lockId) {
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.select(KitEntity::getId);
        queryWrapper.eq(KitEntity::getMaterialId, lockId);
        List<KitEntity> kitEntities = this.list(queryWrapper);
        return kitEntities.stream().map(KitEntity::getId).toList();
    }

    /**
     * 获取相关业务名称
     * @return 相关业务名称
     */
    @Override
    public String getRelatedBusinessName() {
        return "套装号升级";
    }

    /**
     * 批量获取来源信息
     * @param sourceForms 源表单
     * @return 源信息列表
     */
    @Override
    public List<SourceVO> getBatchSourceInfo(Collection<SourceForm> sourceForms) {
        List<Long> ids = new ArrayList<>(sourceForms.size() << 1);
        for (SourceForm sourceForm : sourceForms) {
            ids.add(sourceForm.getSourceId());
            ids.add(sourceForm.getDestId());
        }
        List<KitEntity> kitEntityList = this.listByIds(ids);
        if (kitEntityList.isEmpty()) {
            return List.of();
        }
        Map<Long, KitEntity> kitEntityMap = kitEntityList.stream().collect(Collectors.toMap(KitEntity::getId, Function.identity()));
        List<SourceVO> sourceVOList = new ArrayList<>(sourceForms.size());
        for (SourceForm sourceForm : sourceForms) {
            Long sourceId = sourceForm.getSourceId();
            Long destId = sourceForm.getDestId();
            KitEntity sourceKitEntity = kitEntityMap.get(sourceId);
            KitEntity destKitEntity = kitEntityMap.get(destId);
            if (sourceKitEntity == null || destKitEntity == null) {
                continue;
            }
            SourceVO sourceVO = new SourceVO();
            sourceVO.setSourceId(sourceId);
            sourceVO.setSourceDestId(destId);
            sourceVO.setSourceVersion("T" + String.format("%02d", sourceKitEntity.getKitNumber()));
            sourceVO.setDestVersion("T" + String.format("%02d", destKitEntity.getKitNumber()));
            sourceVOList.add(sourceVO);
        }
        return sourceVOList;
    }

    /**
     * 根据套装号ID获取套装号VO
     * @param kitId 套装号ID
     * @return 套装号VO
     */
    @Override
    public KitVO getKitVoByKitId(Long kitId) {
        KitVO kitVO = this.baseMapper.selectKitVoByKitId(kitId);
        if (kitVO == null) {
            throw new CommonException("套装号不存在");
        }
        List<FileVO> files = this.kitFileService.getKitFileByKitId(kitId);
        kitVO.setFiles(files);
        return kitVO;
    }
}
