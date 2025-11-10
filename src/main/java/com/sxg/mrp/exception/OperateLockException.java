package com.sxg.mrp.exception;

import com.sxg.mrp.vo.OperateLockVO;
import lombok.Getter;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2025/11/10 15:57
 */
@Getter
public class OperateLockException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 4793681725730827576L;

    private final OperateLockVO lockInfo;

    public OperateLockException(String message, OperateLockVO lockInfo) {
        super(message);
        this.lockInfo = lockInfo;
    }
}
