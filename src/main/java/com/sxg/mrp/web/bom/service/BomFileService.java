package com.sxg.mrp.web.bom.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.strategy.file.FileStrategy;
import com.sxg.mrp.web.bom.entity.BomFileEntity;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/3/13 16:36
 */
public interface BomFileService extends IService<BomFileEntity>, FileStrategy {

    /**
     * 保存 Bom 文件
     * @param bomIds Bom ID 列表
     * @param fileSessionId 文件会话 ID
     */
    void saveBomFile(List<Long> bomIds, Long fileSessionId);
}
