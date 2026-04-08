package com.sxg.mrp.web.plan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sxg.mrp.web.plan.entity.PlanEntity;
import com.sxg.mrp.web.plan.form.PlanQueryForm;
import com.sxg.mrp.web.plan.vo.PlanVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/4/7 15:37
 */
public interface PlanMapper extends BaseMapper<PlanEntity> {

    /**
     * 根据条件分页查询计划列表
     * @param page 分页对象
     * @param queryForm 查询表单
     * @return 计划列表
     */
    List<PlanVO> selectPlanByPage(Page<PlanVO> page, @Param("queryForm") PlanQueryForm queryForm);
}
