package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.enums.PackingChangeType;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.mapper.PackingVersionMapper;
import com.sxg.mrp.web.material.service.PackingVersionChangeReasonService;
import com.sxg.mrp.web.material.service.PackingVersionFileService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.material.vo.IdCountVO;
import com.sxg.mrp.web.material.vo.PackingVersionDetailVO;
import com.sxg.mrp.web.material.vo.PackingVersionPreviewChangeVO;
import com.sxg.mrp.web.material.vo.PackingVersionResultVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
        // 变更规则：1套装号变更 将套装号 + 1，主版本号和子版本号置为1；2主版本号变更 主版本号 + 1，子版本号置为1；3子版本号变更 子版本号 + 1
        PackingVersionPreviewChangeVO previewChangeVO = CglibBeanUtils.copy(packingVersionEntity, PackingVersionPreviewChangeVO::new);
        if (PackingChangeType.SET_CODE_CHANGE.getCode().equals(changeType)) {
            previewChangeVO.setSetNumber(packingVersionEntity.getSetNumber() + 1);
            previewChangeVO.setMainVersion(1);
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
        PackingVersionEntity versionEntity = CglibBeanUtils.copy(addForm, PackingVersionEntity::new);
        this.save(versionEntity);
        Long fileSessionId = addForm.getFileSessionId();
        if (fileSessionId != null) {
            packingVersionFileService.savePackingVersionFile(versionEntity.getId(), fileSessionId);
        }
    }

    @Override
    @Transactional(rollbackFor =  {CommonException.class, Exception.class})
    public void updatePackingVersion(PackingVersionUpdateForm updateForm) {
        Long id = updateForm.getId();
        PackingVersionEntity packingVersionEntity = this.getById(id);
        if (packingVersionEntity == null) {
            throw new CommonException("包材版本不存在，无法更新");
        }
        String remark = updateForm.getRemark();
        PackingVersionEntity updateEntity = new PackingVersionEntity();
        updateEntity.setId(id);
        updateEntity.setVersion(packingVersionEntity.getVersion());
        boolean update = false;
        if (!StringUtils.equals(remark, packingVersionEntity.getRemark())) {
            updateEntity.setRemark(remark);
            update = true;
        }
        if (!StringUtils.equals(packingVersionEntity.getChangeDescription(), updateEntity.getChangeDescription())) {
            updateEntity.setChangeDescription(updateForm.getChangeDescription());
            update = true;
        }
        if (update) {
            this.updateById(updateEntity);
        }
        if (updateForm.getFileSessionId() != null) {
            packingVersionFileService.savePackingVersionFile(id, updateForm.getFileSessionId());
        }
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
        queryWrapper.eq(PackingVersionEntity::getSetNumber, setNumber);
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
     * 删除包材版本文件
     * @param packingVersionId 包材版本id
     * @param fileId 文件id
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void deletePackingVersionFile(Long packingVersionId, Long fileId) {
        boolean exists = this.lambdaQuery().eq(PackingVersionEntity::getId, packingVersionId).exists();
        if (!exists) {
            throw new CommonException("包材版本不存在，无法删除文件");
        }
        packingVersionFileService.deletePackingVersionFile(packingVersionId, fileId);
    }
}
