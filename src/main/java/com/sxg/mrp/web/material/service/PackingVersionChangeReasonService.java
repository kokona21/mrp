package com.sxg.mrp.web.material.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.material.entity.PackingVersionChangeReasonEntity;
import com.sxg.mrp.web.material.vo.PackingVersionChangeReasonVO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/11/8 11:07
 */
public interface PackingVersionChangeReasonService extends IService<PackingVersionChangeReasonEntity> {

    /**
     * 根据变更原因id列表获取变更原因Map
     * @param changeIds 变更原因id列表
     * @return 变更原因id -> name Map
     */
    Map<Long, String> getChangeReasonMapByIds(List<Long> changeIds);

    /**
     * 根据变更类型获取变更原因
     * @param changeType 变更类型
     * @return 变更原因
     */
    List<PackingVersionChangeReasonVO> getChangeReasonByChangeType(@NotNull(message = "变更类型不能为空") @Min(value = 1, message = "变更类型不合法") @Max(value = 3, message = "变更类型不合法") Integer changeType);
}
