package com.sxg.mrp.web.approval.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2026/2/26 15:46
 */
@Data
@TableName("approval")
@EqualsAndHashCode(callSuper = true)
public class ApprovalEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -1571249381978073147L;

    /**
     * 业务审批id
     */
    @TableField("biz_id")
    private Long bizId;

    /**
     * 业务类型
     */
    @TableField("biz_type")
    private Integer bizType;

    /**
     * oa流程id
     */
    @TableField("oa_request_id")
    private Long oaRequestId;

    /**
     * 审批状态 MRP系统的状态
     */
    @TableField("approval_status")
    private Integer approvalStatus;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

}
