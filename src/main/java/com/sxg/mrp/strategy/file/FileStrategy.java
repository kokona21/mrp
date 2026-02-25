package com.sxg.mrp.strategy.file;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/25 16:24
 */
public interface FileStrategy {

    /**
     * 根据业务ID获取文件ID列表
     * @param bizId 业务ID
     * @return 文件ID列表
     */
    List<Long> getFileIdByBizId(Long bizId);
}
