package com.sxg.mrp.web.kit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.form.KitDetailAddForm;
import com.sxg.mrp.web.kit.vo.KitPackingDetailVO;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/3 13:45
 */
public interface KitDetailService extends IService<KitDetailEntity> {

    /**
     * 根据套装号id查询套装号详情
     * @param kitId 套装号id
     * @return 套装号详情
     */
    List<KitPackingDetailVO> getPackingDetailByKitId(Long kitId);

    /**
     * 根据套装号id删除套装号详情
     * @param kitId 套装号id
     */
    void removeByKitId(Long kitId);

    /**
     * 根据套装号id和详情id更新套装号详情
     * @param kitId 套装号id
     * @param details 套装号详情
     */
    void updateKitDetailByKitIdAndDetail(Long kitId, List<KitDetailAddForm> details);

    /**
     * 检查所有物料是否都在套装号中
     * @param materials 物料列表
     * @param kitId 套装号id
     * @return 是否都在套装号中
     */
    boolean checkAllMaterialInKit(Collection<Long> materials, Long kitId);
}
