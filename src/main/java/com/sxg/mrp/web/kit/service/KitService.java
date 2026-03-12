package com.sxg.mrp.web.kit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.strategy.approval.ApprovalStrategy;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.form.*;
import com.sxg.mrp.web.kit.vo.KitLatestAvailableVersionVO;
import com.sxg.mrp.web.kit.vo.KitResultVO;
import com.sxg.mrp.web.kit.vo.KitUpgradePreviewVO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2026/2/3 13:46
 */
public interface KitService extends IService<KitEntity>, ApprovalStrategy {

    /**
     * 添加套装号
     * @param kitAddForm 套装号信息
     */
    void addKit(@Valid KitAddForm kitAddForm);

    /**
     * 分页查询套装号
     * @param queryForm 查询条件
     * @return 套装号列表
     */
    PageResult<KitResultVO> getKitByPage(@Valid KitQueryForm queryForm);

    /**
     * 更新套装号启用日期
     * @param statusForm 套装号启用日期信息
     */
    void updateKitEnableDate(@Valid KitStatusForm statusForm);

    /**
     * 更新套装号停用日期
     * @param statusForm 套装号停用日期信息
     */
    void updateKitDisableDate(@Valid KitStatusForm statusForm);

    /**
     * 套装号升级预览
     * @param kitId 套装号id
     * @return 套装号升级预览信息
     */
    KitUpgradePreviewVO previewKitUpgrade(Long kitId);

    /**
     * 升级套装号
     * @param upgradeForm 升级套装号信息
     */
    void upgradeKit(@Valid KitUpgradeForm upgradeForm);

    /**
     * 删除套装号
     * @param kitId 套装号id
     */
    void deleteKit(Long kitId);

    /**
     * 更新套装号
     * @param updateForm 套装号信息
     */
    void updateKit(@Valid KitUpdateForm updateForm);

    /**
     * 获取套装号最新可用版本
     * @param kitId 套装号id
      * @return 套装号最新可用版本
     */
    KitLatestAvailableVersionVO getKitLatestAvailableVersion(Long kitId);

    /**
      * 批量获取套装号最新可用版本
      * @param kitIds 套装号id集合
      * @return 套装号最新可用版本
     */
    Map<Long, KitLatestAvailableVersionVO> getKitLatestAvailableVersionByKitIds(Collection<Long> kitIds);

    /**
     * 检查套装号是否存在
     * @param kitIds 套装号id集合
     * @return 套装号id是否存在Map映射
     */
    Map<Long, Boolean> checkKitIdsExists(List<Long> kitIds);

    /**
     * 检查套装号是否存在
     * @param kitId 套装号id
     * @return 套装号id是否存在
     */
    boolean checkKitIdExists(Long kitId);
}
