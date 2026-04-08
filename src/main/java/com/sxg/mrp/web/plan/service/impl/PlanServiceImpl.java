package com.sxg.mrp.web.plan.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.plan.entity.PlanEntity;
import com.sxg.mrp.web.plan.enums.PlanType;
import com.sxg.mrp.web.plan.form.PlanQueryForm;
import com.sxg.mrp.web.plan.mapper.PlanMapper;
import com.sxg.mrp.web.plan.service.PlanService;
import com.sxg.mrp.web.plan.vo.PlanVO;
import com.sxg.mrp.web.user.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author: jisai
 * @date: 2026/4/7 15:38
 */
@Slf4j
@Service
public class PlanServiceImpl extends ServiceImpl<PlanMapper, PlanEntity> implements PlanService {

    @Resource
    private UserService userService;

    /**
     * 根据条件分页查询计划列表
     * @param queryForm 查询表单
     * @return 计划列表
     */
    @Override
    public PageResult<PlanVO> getByPage(PlanQueryForm queryForm) {
        Integer pageIndex = queryForm.getPageIndex();
        Integer pageSize = queryForm.getPageSize();
        Page<PlanVO> page = new Page<>(pageIndex, pageSize);
        List<PlanVO> planList = this.baseMapper.selectPlanByPage(page, queryForm);
        if (planList == null || planList.isEmpty()) {
            return PageResult.buildEmptyPage();
        }
        Set<Long> userIds = new HashSet<>(planList.size());
        planList.forEach(plan -> {
            userIds.add(plan.getCreator());
            userIds.add(plan.getEditor());
        });
        Map<Long, String> userIdNameMap = userService.getUserIdNameMapByIds(userIds);
        for (PlanVO planVO : planList) {
            Integer typeCode = planVO.getTypeCode();
            PlanType planType = PlanType.of(typeCode);
            if (planType != null) {
                planVO.setPlanType(planType.getDesc());
            }
            Long creator = planVO.getCreator();
            String creatorName = userIdNameMap.get(creator);
            planVO.setCreatorName(creatorName);
            Long editor = planVO.getEditor();
            String editorName = userIdNameMap.get(editor);
            planVO.setEditorName(editorName);
        }
        return PageResult.buildPage(pageIndex, pageSize, page.getTotal(), page.getPages(), planList);
    }
}
