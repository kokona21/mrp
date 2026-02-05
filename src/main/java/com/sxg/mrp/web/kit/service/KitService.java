package com.sxg.mrp.web.kit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.common.PageResult;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.form.KitQueryForm;
import com.sxg.mrp.web.kit.vo.KitAddVO;
import com.sxg.mrp.web.kit.vo.KitResultVO;
import jakarta.validation.Valid;

/**
 * @author: jisai
 * @date: 2026/2/3 13:46
 */
public interface KitService extends IService<KitEntity> {

    /**
     * 添加套装号
     * @param kitAddVO 套装号信息
     */
    void addKit(@Valid KitAddVO kitAddVO);

    /**
     * 分页查询套装号
     * @param queryForm 查询条件
     * @return 套装号列表
     */
    PageResult<KitResultVO> getKitByPage(@Valid KitQueryForm queryForm);

    /**
     * 修改套装号状态
     * @param kitId 套装号id
     * @param enabled 是否启用
     */
    void changeEnabledStatus(Long kitId, boolean enabled);
}
