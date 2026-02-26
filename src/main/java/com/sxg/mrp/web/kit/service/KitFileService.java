package com.sxg.mrp.web.kit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.strategy.file.FileStrategy;
import com.sxg.mrp.web.kit.entity.KitFileEntity;

/**
 * @author: jisai
 * @date: 2026/2/3 13:44
 */
public interface KitFileService extends IService<KitFileEntity>, FileStrategy {
    /**
     * 保存套装号文件
     * @param kitId         套装号ID
     * @param fileSessionId 文件会话ID
     */
    void saveKitFile(Long kitId, Long fileSessionId);

    /**
     * 更新套装号文件
     * @param kitId         套装号ID
     * @param fileSessionId 文件会话ID
     */
    void saveKitFileForUpdate(Long kitId, Long fileSessionId);
}
