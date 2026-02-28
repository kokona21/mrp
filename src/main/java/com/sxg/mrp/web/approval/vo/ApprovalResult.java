package com.sxg.mrp.web.approval.vo;

import com.sxg.mrp.web.approval.enums.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/2/27 15:19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 2068436193537682950L;

    /**
     * 审批ID
     */
    private Long approvalId;

    /**
     * 审批结果
     */
    private ApprovalStatus approvalStatus;
}
