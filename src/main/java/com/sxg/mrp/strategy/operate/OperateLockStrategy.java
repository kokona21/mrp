package com.sxg.mrp.strategy.operate;

import java.util.List;

/**
 * 操作锁策略
 * @author: jisai
 * @date: 2026/3/6 9:33
 */
public interface OperateLockStrategy {

    /**
     * 获取主锁ID
     * @param dataId 数据ID
     * @return 主锁ID
     */
    Long getMainLockId(Long dataId);

    /**
     * 获取关联锁id集合
     * @param lockId 数据ID
     * @return 关联锁id集合
     */
    List<Long> getRelatedLockIdList(Long lockId);

    /**
     * 获取关联数据的业务名称
     * @return 关联数据的业务名称
     */
    String getRelatedBusinessName();
}
