package com.sxg.mrp.web.kit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.vo.KitDetailVO;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/3 13:45
 */
public interface KitDetailService extends IService<KitDetailEntity> {

    /**
     * 根据套装号id查询套装号详情
     * @param kitId 套装号id
     * @return 套装号详情
     */
    List<KitDetailVO> getDetailByKitId(Long kitId);
}
