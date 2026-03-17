package com.sxg.mrp.web.approval.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.approval.entity.ApprovalEntity;
import com.sxg.mrp.web.approval.enums.ApprovalBizType;
import com.sxg.mrp.web.approval.enums.ApprovalStatus;
import com.sxg.mrp.web.approval.form.ApprovalForUpgradeForm;
import com.sxg.mrp.web.approval.form.ApprovalForm;
import com.sxg.mrp.web.approval.mapper.ApprovalMapper;
import com.sxg.mrp.web.approval.service.ApprovalService;
import com.sxg.mrp.web.approval.vo.ApprovalResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/26 16:19
 */
@Slf4j
@Service
public class ApprovalServiceImpl extends ServiceImpl<ApprovalMapper, ApprovalEntity> implements ApprovalService {

    /**
     * 保存业务审批
     * @param approvalForm 审批表单
     * @return 审批ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public ApprovalResult saveBizApproval(ApprovalForm approvalForm) {
        Long bizId = approvalForm.getBizId();
        ApprovalBizType bizType = approvalForm.getBizType();
        ApprovalEntity approvalEntity = new ApprovalEntity();
        approvalEntity.setBizId(bizId);
        approvalEntity.setBizType(bizType.getType());
        approvalEntity.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
        approvalEntity.setRemark("自动审批通过");
        this.save(approvalEntity);
        return new ApprovalResult(approvalEntity.getId(), ApprovalStatus.APPROVED);
    }

    /**
     * 保存升级审批
     * @param approvalList 审批表单
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void saveUpgradeApprovalList(List<ApprovalForUpgradeForm> approvalList) {
        List<ApprovalEntity> approvalEntityList = new ArrayList<>(approvalList.size());
        for (ApprovalForUpgradeForm approvalForm : approvalList) {
            ApprovalEntity approvalEntity = new ApprovalEntity();
            approvalEntity.setId(approvalForm.getApprovalId());
            approvalEntity.setBizId(approvalForm.getBizId());
            approvalEntity.setBizType(approvalForm.getBizType().getType());
            approvalEntity.setApprovalStatus(ApprovalStatus.APPROVED.getCode());
            approvalEntity.setRemark("自动审批通过");
            approvalEntityList.add(approvalEntity);
        }
        this.saveBatch(approvalEntityList);
    }
}
