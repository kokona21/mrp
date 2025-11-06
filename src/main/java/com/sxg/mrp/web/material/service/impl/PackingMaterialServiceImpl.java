package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.service.FileService;
import com.sxg.mrp.web.material.entity.PackingMaterialEntity;
import com.sxg.mrp.web.material.enums.PackingChangeType;
import com.sxg.mrp.web.material.form.PackingMaterialForm;
import com.sxg.mrp.web.material.form.PackingMaterialQueryForm;
import com.sxg.mrp.web.material.mapper.PackingMaterialMapper;
import com.sxg.mrp.web.material.service.PackingMaterialService;
import com.sxg.mrp.web.material.vo.PackingMaterialResultVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/10/28 14:38
 */
@Slf4j
@Service
public class PackingMaterialServiceImpl extends ServiceImpl<PackingMaterialMapper, PackingMaterialEntity> implements PackingMaterialService {

    @Resource
    private FileService fileService;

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
        PackingMaterialEntity packingMaterialEntity = this.getById(packingMaterialId);
        if (packingMaterialEntity == null) {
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
    public PageResult<PackingMaterialResultVO> getPackingMaterialByPage(PackingMaterialQueryForm queryForm) {
        return null;
    }
}
