package com.sxg.mrp.web.kit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.mapper.KitDetailMapper;
import com.sxg.mrp.web.kit.service.KitDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author: jisai
 * @date: 2026/2/3 13:45
 */
@Slf4j
@Service
public class KitDetailServiceImpl extends ServiceImpl<KitDetailMapper, KitDetailEntity> implements KitDetailService {
}
