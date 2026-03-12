package com.sxg.mrp.web.kit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.enums.EnableStaus;
import com.sxg.mrp.web.approval.enums.ApprovalBizType;
import com.sxg.mrp.web.approval.enums.ApprovalOperateType;
import com.sxg.mrp.web.approval.form.ApprovalForm;
import com.sxg.mrp.web.approval.service.ApprovalService;
import com.sxg.mrp.web.approval.vo.ApprovalResult;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.form.*;
import com.sxg.mrp.web.kit.mapper.KitMapper;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.service.KitFileService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.form.KitDetailAddForm;
import com.sxg.mrp.web.kit.vo.KitLatestAvailableVersionVO;
import com.sxg.mrp.web.kit.vo.KitResultVO;
import com.sxg.mrp.web.kit.vo.KitUpgradePreviewVO;
import com.sxg.mrp.web.material.entity.MaterialEntity;
import com.sxg.mrp.web.material.service.MaterialService;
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
        for (KitResultVO kitResultVO : result) {
            userIds.add(kitResultVO.getCreator());
            userIds.add(kitResultVO.getEditor());
            materialIds.add(kitResultVO.getMaterialId());
        }
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.select(KitEntity::getId, KitEntity::getMaterialId, KitEntity::getCreated);
        queryWrapper.in(KitEntity::getMaterialId, materialIds);
        List<KitEntity> kitEntityList = this.list(queryWrapper);
        List<UserEntity> userEntityList = userService.listByIds(userIds);
        Map<Long, String> userIdNameMap = userEntityList.stream().collect(Collectors.toMap(UserEntity::getId, UserEntity::getUsername, (v1, v2) -> v2));
        for (KitResultVO kitResultVO : result) {
            Long materialId = kitResultVO.getMaterialId();
            LocalDateTime created = kitResultVO.getCreated();
            kitResultVO.setCreatorName(userIdNameMap.get(kitResultVO.getCreator()));
            kitResultVO.setEditorName(userIdNameMap.get(kitResultVO.getEditor()));
            kitResultVO.setHistoryKitNumber((int) kitEntityList.stream().filter(e -> Objects.equals(e.getMaterialId(), materialId) && e.getCreated().isBefore(created)).count());
        }
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), result);
    }

    /**
     * 更新套装号启用日期
     * @param statusForm 套装号启用日期
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void updateKitEnableDate(KitStatusForm statusForm) {
        Long id = statusForm.getId();
        LocalDate date = statusForm.getDate();
        KitEntity kitEntity = this.getById(id);
        if (kitEntity == null) {
            throw new CommonException("套装号不存在，无法更新启用日期");
        }
        KitEntity updateEntity = new KitEntity();
        updateEntity.setId(id);
        updateEntity.setVersion(kitEntity.getVersion());
        updateEntity.setEnableDate(date);
        this.updateById(updateEntity);
    }

    /**
     * 更新套装号禁用日期
     * @param statusForm 套装号禁用日期
     */
    @Override
    public void updateKitDisableDate(KitStatusForm statusForm) {
        Long id = statusForm.getId();
        LocalDate date = statusForm.getDate();
        KitEntity kitEntity = this.getById(id);
        if (kitEntity == null) {
            throw new CommonException("套装号不存在，无法更新禁用日期");
        }
        KitEntity updateEntity = new KitEntity();
        updateEntity.setId(id);
        updateEntity.setVersion(kitEntity.getVersion());
        updateEntity.setDisableDate(date);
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
        KitEntity newKitEntity = new KitEntity();
        newKitEntity.setMaterialId(materialId);
        newKitEntity.setKitNumber(newKitNumber);
        newKitEntity.setDescription(upgradeForm.getDescription());
        newKitEntity.setFromId(originId);
        this.save(newKitEntity);
        Long newKitId = newKitEntity.getId();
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

    /**
     * 获取套装号最新可用版本
     * 可用的版本：
     * 1.未启用（待启用）的版本
     * 2.已启用的版本
     * @param kitId 套装号ID
     * @return 套装号下一个可用版本
     */
    @Override
    public KitLatestAvailableVersionVO getKitLatestAvailableVersion(Long kitId) {
        KitEntity currentKit = this.getById(kitId);
        if (currentKit == null) {
            throw new CommonException("套装号不存在");
        }
        KitLatestAvailableVersionVO availableVersion = new KitLatestAvailableVersionVO();
        List<KitEntity> allSubList = new ArrayList<>();
        this.getAllSubVersion(kitId, allSubList);
        List<KitEntity> availableList = new ArrayList<>();
        // 过滤所有可用的子版本并找到最新的子版本（子版本判断：最新创建的可用版本）
        KitEntity latestAvailableKit = currentKit;
        for (KitEntity kitEntity : allSubList) {
            if (kitEntity == null) {
                continue;
            }
            LocalDate enableDate = kitEntity.getEnableDate();
            LocalDate disableDate = kitEntity.getDisableDate();
            EnableStaus enableStaus = EnableStaus.calculateStatus(enableDate, disableDate);
            if (enableStaus == EnableStaus.WAIT_ENABLE || enableStaus == EnableStaus.ENABLE) {
                LocalDateTime latestCreated = latestAvailableKit.getCreated();
                LocalDateTime currentCreated = kitEntity.getCreated();
                if (currentCreated.isAfter(latestCreated)) {
                    latestAvailableKit = kitEntity;
                }
                availableList.add(kitEntity);
            }
        }
        availableVersion.setAvailableList(availableList);
        availableVersion.setLatestKit(latestAvailableKit);
        return availableVersion;
    }

    /**
      * 获取指定套装号的所有子版本
     * @param kitId 套装号ID
     * @param allSubList 可用的版本列表
     */
    private void getAllSubVersion(Long kitId, List<KitEntity> allSubList) {
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.eq(KitEntity::getFromId, kitId);
        List<KitEntity> kitEntityList = this.list(queryWrapper);
        allSubList.addAll(kitEntityList);
        if (!kitEntityList.isEmpty()) {
            for (KitEntity kitEntity : kitEntityList) {
                this.getAllSubVersion(kitEntity.getId(), allSubList);
            }
        }
    }

    /**
     * 批量获取套装号最新可用版本
     * @param kitIds 套装号ID集合
     * @return 套装号最新可用版本映射，key为套装号ID，value为套装号最新可用版本信息
     */
    @Override
    public Map<Long, KitLatestAvailableVersionVO> getKitLatestAvailableVersionByKitIds(Collection<Long> kitIds) {
        if (kitIds == null || kitIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, KitLatestAvailableVersionVO> kitLatestAvailableVersionMap = new HashMap<>(kitIds.size());
        for (Long kitId : kitIds) {
            KitLatestAvailableVersionVO kitLatestAvailableVersion = this.getKitLatestAvailableVersion(kitId);
            kitLatestAvailableVersionMap.put(kitId, kitLatestAvailableVersion);
        }
        return kitLatestAvailableVersionMap;
    }

    /**
     * 校验套装号是否存在
     * @param kitIds 套装号id集合
     * @return 套装号id 是否存在的映射，key为套装号id，value为是否存在
     */
    @Override
    public Map<Long, Boolean> checkKitIdsExists(List<Long> kitIds) {
        if (kitIds == null || kitIds.isEmpty()) {
            return Map.of();
        }
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.select(KitEntity::getId);
        queryWrapper.in(KitEntity::getId, kitIds);
        List<KitEntity> kitEntities = this.list(queryWrapper);
        Map<Long, KitEntity> kitIdMap = kitEntities.stream().filter(e -> e != null && e.getId() != null).collect(Collectors.toMap(KitEntity::getId, Function.identity(), (v1, v2) -> v2));
        Map<Long, Boolean> kitIdExistsMap = new HashMap<>(kitIdMap.size());
        for (Long kitId : kitIds) {
            kitIdExistsMap.put(kitId, kitIdMap.containsKey(kitId));
        }
        return kitIdExistsMap;
    }

    @Override
    public boolean checkKitIdExists(Long kitId) {
        LambdaQueryWrapper<KitEntity> queryWrapper = Wrappers.lambdaQuery(KitEntity.class);
        queryWrapper.eq(KitEntity::getId, kitId);
        return this.exists(queryWrapper);
    }
}
