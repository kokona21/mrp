package com.sxg.mrp.web.kit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.mapper.KitDetailMapper;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.vo.KitDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/3 13:45
 */
@Slf4j
@Service
public class KitDetailServiceImpl extends ServiceImpl<KitDetailMapper, KitDetailEntity> implements KitDetailService {

    /**
     * 根据套装号id查询套装号详情
     * @param kitId 套装号id
     * @return 套装号详情
     */
    @Override
    public List<KitDetailVO> getDetailByKitId(Long kitId) {
        return this.baseMapper.selectDetailByKitId(kitId);
    }
}
