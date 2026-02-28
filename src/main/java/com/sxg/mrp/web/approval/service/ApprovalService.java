package com.sxg.mrp.web.approval.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.approval.entity.ApprovalEntity;
import com.sxg.mrp.web.approval.form.ApprovalForm;
import com.sxg.mrp.web.approval.vo.ApprovalResult;

/**
 * @author: jisai
 * @date: 2026/2/26 16:18
 */
public interface ApprovalService extends IService<ApprovalEntity> {

    /**
     * 保存业务审批
     * @param approvalForm 审批表单
     * @return 审批ID
     */
    ApprovalResult saveBizApproval(ApprovalForm approvalForm);
}
