package com.sxg.mrp.web.sys.controller;

import com.sxg.common.exception.CommonException;
import com.sxg.mrp.context.UserContext;
import com.sxg.mrp.helper.OperateLockHelper;
import com.sxg.mrp.vo.OperateLockVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * @author: jisai
 * @date: 2025/11/12 16:47
 */
@RestController
@RequestMapping("/sys")
@Tag(name = "系统相关接口", description = "系统相关接口")
public class SysController {

    @Resource
    private OperateLockHelper operateLockHelper;

    @PostMapping("/unLockPackingVersionChangeOperateLock/{dataId}")
    @Operation(summary = "强制解锁操版本变更操作", description = "强制解锁操版本变更操作")
    public void unLockPackingVersionChangeOperateLock(@PathVariable("dataId") Long dataId) {
        String key = "operate:lock:packingVersionAndBomChange:" + dataId;
        boolean releaseLock = operateLockHelper.forceReleaseLock(key);
        if (!releaseLock) {
            throw new CommonException("解锁失败！请稍后再试");
        }
    }

    @GetMapping("/getPackingVersionChangeOperateLockInfo/{dataId}")
    @Operation(summary = "获取包材版本变更操作锁信息", description = "获取包材版本变更操作锁信息")
    public OperateLockVO getPackingVersionChangeOperateLockInfo(@PathVariable("dataId") @Schema(description = "当前行数据id") Long dataId) {
        String key = "operate:lock:packingVersionAndBomChange:" + dataId;
        return operateLockHelper.getLockDetail(key);
    }

    @PostMapping("/closePackingVersionChangeOperateLock/{dataId}")
    @Operation(summary = "关包材版本变更操作锁", description = "关闭包材版本变更操作锁-用于用户关闭窗口、页面、浏览器等场景调用")
    public boolean closePackingVersionChangeOperateLock(@PathVariable("dataId") Long dataId) {
        String key = "operate:lock:packingVersionAndBomChange:" + dataId;
        return operateLockHelper.releaseLock(key, UserContext.getUserId());
    }

}
