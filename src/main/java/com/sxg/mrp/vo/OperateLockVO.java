package com.sxg.mrp.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author: jisai
 * @date: 2025/11/10 16:18
 */
@Data
@Schema(name = "操作锁信息VO", description = "操作锁信息VO")
public class OperateLockVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 7180617524397838186L;

    @Schema(description = "操作人")
    private String owner;

    @Schema(description = "当前所处步骤")
    private String step;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "最后操作时间")
    private LocalDateTime lastOperateTime;

    @Schema(description = "过期时间")
    private LocalDateTime expireTime;
}
