package com.sxg.mrp.web.bom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewVO;

/**
 * @author: jisai
 * @date: 2025/9/19 15:33
 */
public interface BomService extends IService<BomEntity> {

    /**
     * 预览包材版本变更引起BOM更新
     * @param packingVersionId 包材版本id
     * @param changeType 变更类型
     * @return 包材版本变更引起BOM更新预览VO
     */
    PackingVersionChangeBomPreviewVO previewChange(Long packingVersionId, Integer changeType);
}
