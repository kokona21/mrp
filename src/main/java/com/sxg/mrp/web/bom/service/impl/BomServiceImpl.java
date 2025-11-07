package com.sxg.mrp.web.bom.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.mrp.web.bom.entity.BomEntity;
import com.sxg.mrp.web.bom.mapper.BomMapper;
import com.sxg.mrp.web.bom.service.BomService;
import com.sxg.mrp.web.bom.vo.PackingVersionChangeBomPreviewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * BOM服务实现类
 * @author: jisai
 * @date: 2025/9/19 15:34
 */
@Slf4j
@Service
public class BomServiceImpl extends ServiceImpl<BomMapper, BomEntity> implements BomService {

    /**
     * 预览包材版本变更引起BOM更新
     * @param packingVersionId 包材版本id
     * @param changeType 变更类型
     * @return 包材版本变更引起BOM更新预览VO
     */
    @Override
    public PackingVersionChangeBomPreviewVO previewChange(Long packingVersionId, Integer changeType) {
        //todo 明日继续
        return null;
    }
}
