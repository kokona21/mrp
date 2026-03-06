package com.sxg.mrp.web.bom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sxg.mrp.web.bom.entity.BomDetailEntity;
import com.sxg.mrp.web.bom.vo.BomDetailPackingVO;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @author: jisai
 * @date: 2025/10/30 17:08
 */
public interface BomDetailMapper extends BaseMapper<BomDetailEntity> {

    /**
     * 根据BOM ID列表查询BOM详情和包材版本信息
     * @param bomIds BOM ID列表
     * @return BOM详情和打包信息列表
     */
    List<BomDetailPackingVO> selectBomDetailAndPackingByBomIds(@Param("bomIds") Collection<Long> bomIds);
}
