package com.sxg.mrp.web.kit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.vo.KitAddVO;
import jakarta.validation.Valid;

/**
 * @author: jisai
 * @date: 2026/2/3 13:46
 */
public interface KitService extends IService<KitEntity> {

    /**
     * 添加套装号
     * @param kitAddVO 套装号信息
     */
    void addKit(@Valid KitAddVO kitAddVO);
}
