package com.sxg.mrp.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotRoleException;
import com.sxg.common.Result;
import com.sxg.mrp.exception.OperateLockException;
import com.sxg.springboot.handler.GlobalExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * @author: jisai
 * @date: 2025/5/19 13:48
 */
@Slf4j
@RestControllerAdvice
public class CustomerExceptionHandler extends GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(NotLoginException.class)
    public Result<?> handleNotLoginException() {
        return Result.fail(401, "未登录");
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(NotRoleException.class)
    public Result<?> handleNotRoleException() {
        return Result.fail(403, "没有权限");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<?> handleMaxUploadSizeExceededException() {
        return Result.fail("上传文件需小于200M");
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(OperateLockException.class)
    public Result<?> handleOperateLockException(OperateLockException e) {
        log.error("operate lock exception", e);
        return Result.fail(403, e.getMessage(), e.getLockInfo());
    }
}
