package com.sxg.mrp.web.approval.form;

import com.sxg.mrp.web.approval.enums.ApprovalBizType;
import com.sxg.mrp.web.approval.enums.ApprovalOperateType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * @author: jisai
 * @date: 2026/3/17 16:31
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ApprovalForUpgradeForm extends ApprovalForm {

    @Serial
    private static final long serialVersionUID = -3613676080350636321L;

    /**
     * 审批ID-先生成用于创建关联关系
     */
    private Long approvalId;

    public ApprovalForUpgradeForm(ApprovalBizType bizType, Long bizId, ApprovalOperateType operateType, Long originalId, Long approvalId) {
        super(bizType, bizId, operateType, originalId);
        this.approvalId = approvalId;
    }
}
