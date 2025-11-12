package com.sxg.mrp.web.sys.controller;

import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.OperateLockHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
