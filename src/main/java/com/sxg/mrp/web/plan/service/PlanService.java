package com.sxg.mrp.web.plan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.plan.entity.PlanEntity;
import com.sxg.mrp.web.plan.form.PlanQueryForm;
import com.sxg.mrp.web.plan.vo.PlanVO;
import jakarta.validation.Valid;

/**
 * @author: jisai
 * @date: 2026/4/7 15:38
 */
public interface PlanService extends IService<PlanEntity> {

    /**
     * 分页获取计划列表
     * @param queryForm 查询表单
     * @return 计划列表
     */
    PageResult<PlanVO> getByPage(@Valid PlanQueryForm queryForm);
}
