package com.sxg.mrp.web.sys.controller;

import com.sxg.common.exception.CommonException;
import com.sxg.mrp.context.UserContext;
import com.sxg.mrp.enums.OperateLockType;
import com.sxg.mrp.helper.OperateLockHelper;
import com.sxg.mrp.strategy.operate.OperateLockStrategy;
import com.sxg.mrp.vo.OperateLockVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/11/12 16:47
 */
@RestController
@RequestMapping("/sys")
@Tag(name = "系统相关接口", description = "系统相关接口")
public class SysController {

    @Resource
    private ApplicationContext applicationContext;

    private final Map<OperateLockType, OperateLockStrategy> operateLockStrategyMap = new HashMap<>(OperateLockType.values().length);

    @Resource
    private OperateLockHelper operateLockHelper;

    @EventListener(ApplicationReadyEvent.class)
    public void initStrategy() {
        OperateLockType[] values = OperateLockType.values();
        for (OperateLockType value : values) {
            Class<? extends OperateLockStrategy> bizServiceClass = value.getBizServiceClass();
            if (bizServiceClass == null) {
                continue;
            }
            OperateLockStrategy strategy = applicationContext.getBean(bizServiceClass);
            operateLockStrategyMap.put(value, strategy);
        }
    }

    @PostMapping("/forceReleaseOperateLock/{type}/{dataId}")
    @Operation(summary = "强制解锁", description = "强制解锁")
    public void forceReleaseOperateLock(@PathVariable @Schema(description = "业务类型") Integer type, @PathVariable @Schema(description = "当前行数据id") Long dataId) {
        OperateLockType operateLockType = OperateLockType.of(type);
        if (operateLockType == null) {
            throw new CommonException("无效的业务类型！");
        }
        OperateLockStrategy operateLockStrategy = operateLockStrategyMap.get(operateLockType);
        if (operateLockStrategy == null) {
            throw new CommonException("暂不支持该业务类型！");
        }
        Long mainLockId = operateLockStrategy.getMainLockId(dataId);
        boolean releaseLock = operateLockHelper.forceReleaseLock(mainLockId, operateLockType);
        if (!releaseLock) {
            throw new CommonException("解锁失败！请稍后再试");
        }
    }

    @GetMapping("/getOperateLockInfo/{type}/{dataId}")
    @Operation(summary = "获取操作锁信息", description = "获取操作锁信息")
    public OperateLockVO getOperateLockInfo(@PathVariable @Schema(description = "业务类型") Integer type, @PathVariable @Schema(description = "当前行数据id") Long dataId) {
        OperateLockType operateLockType = OperateLockType.of(type);
        if (operateLockType == null) {
            throw new CommonException("无效的业务类型！");
        }
        OperateLockStrategy operateLockStrategy = operateLockStrategyMap.get(operateLockType);
        if (operateLockStrategy == null) {
            throw new CommonException("暂不支持该业务类型！");
        }
        Long mainLockId = operateLockStrategy.getMainLockId(dataId);
        return operateLockHelper.getLockDetail(mainLockId, operateLockType);
    }

    @PostMapping("/releaseOperateLock/{type}/{dataId}")
    @Operation(summary = "关闭操作锁", description = "关闭操作锁-用于用户关闭窗口、页面、浏览器等场景调用")
    public boolean closeOperateLock(@PathVariable @Schema(description = "业务类型") Integer type, @PathVariable @Schema(description = "当前行数据id") Long dataId) {
        OperateLockType operateLockType = OperateLockType.of(type);
        if (operateLockType == null) {
            throw new CommonException("无效的业务类型！");
        }
        OperateLockStrategy operateLockStrategy = operateLockStrategyMap.get(operateLockType);
        if (operateLockStrategy == null) {
            throw new CommonException("暂不支持该业务类型！");
        }
        Long mainLockId = operateLockStrategy.getMainLockId(dataId);
        return operateLockHelper.releaseLock(mainLockId, operateLockType, UserContext.getUserId());
    }

}
