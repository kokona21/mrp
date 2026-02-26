package com.sxg.mrp.web.kit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;

/**
 * @author: jisai
 * @date: 2026/2/26 16:31
 */
@Data
@TableName("kit_approval")
@EqualsAndHashCode(callSuper = true)
public class KitApprovalEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 4666361930943413097L;

    /**
     * 套装id
     */
    @TableField("kit_id")
    private Long kitId;

    /**
     * 审批状态
     */
    @TableField("approval_status")
    private Integer approvalStatus;

    /**
     * 审批id
     */
    @TableField("approval_id")
    private Long approvalId;

    /**
     * 最后审批时间
     */
    @TableField("last_approval_time")
    private LocalDate lastApprovalTime;
}
