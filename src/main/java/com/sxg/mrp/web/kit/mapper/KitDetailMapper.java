package com.sxg.mrp.web.kit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.vo.KitPackingDetailVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/3 13:43
 */
public interface KitDetailMapper extends BaseMapper<KitDetailEntity> {

    /**
     * 根据套装号id查询套装号详情
     * @param kitId 套装号id
     * @return 套装号详情
     */
    List<KitPackingDetailVO> selectPackingDetailByKitId(@Param("kitId") Long kitId);
}
