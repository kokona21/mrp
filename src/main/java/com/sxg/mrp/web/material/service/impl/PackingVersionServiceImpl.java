package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.web.file.service.FileService;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.enums.PackingChangeType;
import com.sxg.mrp.web.material.form.PackingMaterialForm;
import com.sxg.mrp.web.material.form.PackingVersionAddForm;
import com.sxg.mrp.web.material.form.PackingVersionQueryForm;
import com.sxg.mrp.web.material.form.PackingVersionUpdateForm;
import com.sxg.mrp.web.material.mapper.PackingVersionMapper;
import com.sxg.mrp.web.material.service.PackingVersionChangeReasonService;
import com.sxg.mrp.web.material.service.PackingVersionFileService;
import com.sxg.mrp.web.material.service.PackingVersionService;
import com.sxg.mrp.web.material.vo.IdCountVO;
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
    private FileService fileService;

    @Resource
    private PackingVersionFileService packingVersionFileService;

    @Resource
    private PackingVersionChangeReasonService packingVersionChangeReasonService;

    /**
     * 包材版本变更
     * @param packingMaterialForm 包材变更表单
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void changePackingMaterialVersion(PackingMaterialForm packingMaterialForm) {
        Long packingMaterialId = packingMaterialForm.getPackingMaterialId();
        Integer changeType = packingMaterialForm.getChangeType();
        List<Long> fileIds = packingMaterialForm.getFileIds();
        PackingVersionEntity packingVersionEntity = this.getById(packingMaterialId);
        if (packingVersionEntity == null) {
            throw new CommonException("包材版本不存在，无法变更");
        }
        if (!PackingChangeType.validateCode(changeType)) {
            throw new CommonException("包材变更类型不合法");
        }
        Map<Long, Boolean> fileExistsMap = fileService.checkFilesExistenceByIds(fileIds);
        boolean anyMatch = fileIds.stream().anyMatch(fileId -> fileExistsMap.getOrDefault(fileId, false).equals(Boolean.FALSE));
        if (anyMatch) {
            throw new CommonException("文件不存在，无法变更包材版本");
        }
    //    todo 未完待续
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
        List<Long> fileIds = addForm.getFileIds();
        boolean haveFile = fileIds != null && !fileIds.isEmpty();
        if (haveFile) {
            Map<Long, Boolean> fileExistsMap = fileService.checkFilesExistenceByIds(fileIds);
            boolean anyMatch = fileIds.stream().anyMatch(fileId -> fileExistsMap.getOrDefault(fileId, false).equals(Boolean.FALSE));
            if (anyMatch) {
                throw new CommonException("文件不存在，无法新增包材版本");
            }
        }
        PackingVersionEntity versionEntity = CglibBeanUtils.copy(addForm, PackingVersionEntity::new);
        this.save(versionEntity);
        if (haveFile) {
            packingVersionFileService.savePackingVersionFiles(versionEntity.getId(), fileIds);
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
        if (update) {
            this.updateById(updateEntity);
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
}
