package com.sxg.mrp.web.approval.form;

import com.sxg.mrp.web.approval.enums.ApprovalBizType;
import com.sxg.mrp.web.approval.enums.ApprovalOperateType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 审批表单
 * @author: jisai
 * @date: 2026/2/27 15:33
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 5707437048150298945L;

    /**
     * 业务类型
     */
    private ApprovalBizType bizType;

    /**
     * 业务ID
     */
    private Long bizId;

    /**
     * 操作类型
     */
    private ApprovalOperateType operateType;

    /**
     * 原始ID（升级时使用）
     */
    private Long originalId;
}
