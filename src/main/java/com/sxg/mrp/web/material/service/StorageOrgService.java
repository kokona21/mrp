package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.StorageOrgEntity;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/25 16:25
 */
public interface StorageOrgService extends IService<StorageOrgEntity> {

    /**
     * 从GS同步库存组织数据
     */
    void syncFromGS();

    /**
     * 根据组织编码列表获取库存组织列表
     * @param orgCodes 组织编码列表
     * @return 库存组织列表
     */
    List<StorageOrgEntity> listByOrgCodes(Collection<String> orgCodes);
}
