package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.material.entity.PackingVersionEntity;
import com.sxg.mrp.web.material.form.*;
import com.sxg.mrp.web.material.vo.PackingVersionDetailVO;
import com.sxg.mrp.web.material.vo.PackingVersionPreviewChangeVO;
import com.sxg.mrp.web.material.vo.PackingVersionResultVO;
import jakarta.validation.Valid;

/**
 * @author: jisai
 * @date: 2025/10/28 14:38
 */
public interface PackingVersionService extends IService<PackingVersionEntity> {

    /**
     * 包材版本变更预览
     * @param packingVersionChangePreviewForm 包材变更表单
     * @return 包材版本预览变更VO
     */
    PackingVersionPreviewChangeVO previewPackingVersionChange(@Valid PackingVersionChangePreviewForm packingVersionChangePreviewForm);

    /**
     * 分页获取包材列表
     * @param queryForm 包材查询表单
     * @return 包材列表
     */
    PageResult<PackingVersionResultVO> getPackingVersionByPage(@Valid PackingVersionQueryForm queryForm);

    /**
     * 新增包材版本
     * @param addForm 包材版本新增表单
     */
    void addPackingVersion(@Valid PackingVersionAddForm addForm);

    /**
     * 更新包材版本
     * @param updateForm 包材版本更新表单
     */
    void updatePackingVersion(@Valid PackingVersionUpdateForm updateForm);

    /**
     * 验证包材版本是否可用
     * @param packingMaterialId 包材物料id
     * @param setNumber 套装号
     * @param mainVersion 主版本号
     * @param subVersion 子版本号
     */
    void validatePackingVersionAvailable(Long packingMaterialId, Integer setNumber, Integer mainVersion, Integer subVersion);

    /**
     * 保存包材版本变更
     * @param changeForm 包材版本变更表单
     */
    void savePackingVersionChange(@Valid PackingVersionChangeForm changeForm);

    /**
     * 获取包材版本详情
     * @param packingVersionId 包材版本ID
     * @return 包材版本详情VO
     */
    PackingVersionDetailVO getPackingVersionDetail(Long packingVersionId);

    /**
     * 删除包材版本文件
     * @param packingVersionId 包材版本id
     * @param fileId 文件id
     */
    void deletePackingVersionFile(Long packingVersionId, Long fileId);
}
