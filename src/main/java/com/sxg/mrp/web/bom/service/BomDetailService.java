package com.sxg.mrp.web.bom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.bom.entity.BomDetailEntity;
import com.sxg.mrp.web.bom.vo.BomDetailVO;

import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/30 17:08
 */
public interface BomDetailService extends IService<BomDetailEntity> {

    /**
     * 获取BOM明细
     * @param bomId BOM id
     * @return BOM明细列表
     */
    List<BomDetailVO> getBomDetail(Long bomId);
}
