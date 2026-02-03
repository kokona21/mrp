package com.sxg.mrp.web.kit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.kit.entity.KitDetailEntity;
import com.sxg.mrp.web.kit.entity.KitEntity;
import com.sxg.mrp.web.kit.mapper.KitMapper;
import com.sxg.mrp.web.kit.service.KitDetailService;
import com.sxg.mrp.web.kit.service.KitFileService;
import com.sxg.mrp.web.kit.service.KitService;
import com.sxg.mrp.web.kit.vo.KitAddVO;
import com.sxg.mrp.web.kit.vo.KitDetailAddVO;
import com.sxg.mrp.web.material.service.MaterialService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author: jisai
 * @date: 2026/2/3 13:46
 */
@Slf4j
@Service
public class KitServiceImpl extends ServiceImpl<KitMapper, KitEntity> implements KitService {

    @Resource
    private MaterialService materialService;

    @Resource
    private KitDetailService kitDetailService;

    @Resource
    private KitFileService kitFileService;

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void addKit(KitAddVO kitAddVO) {
        Long materialId = kitAddVO.getMaterialId();
        boolean isProduction = materialService.isProduction(materialId);
        if (!isProduction) {
            throw new CommonException("非产成品物料不能添加套装号");
        }
        List<KitDetailAddVO> details = kitAddVO.getDetails();
        Set<String> kitDetailSet = new HashSet<>(details.size());
        for (KitDetailAddVO detail : details) {
            String key = detail.getMaterialId() + "-" + detail.getPackingVersionId();
            if (!kitDetailSet.add(key)) {
                throw new CommonException("套装号明细重复");
            }
        }
        List<Long> materialIds = new ArrayList<>(details.size());
        for (KitDetailAddVO detail : details) {
            materialIds.add(detail.getMaterialId());
        }
        boolean isAllPacking = materialService.isAllPacking(materialIds);
        if (!isAllPacking) {
            throw new CommonException("套装号明细中存在非包材物料");
        }
        KitEntity kitEntity = new KitEntity();
        kitEntity.setMaterialId(materialId);
        kitEntity.setKitNumber(kitAddVO.getKitNumber());
        kitEntity.setDescription(kitAddVO.getDescription());
        this.save(kitEntity);
        Long kitId = kitEntity.getId();
        Long fileSessionId = kitAddVO.getFileSessionId();
        if (fileSessionId != null) {
            this.kitFileService.saveKitFile(kitId, fileSessionId);
        }
        List<KitDetailEntity> detailEntities = new ArrayList<>(details.size());
        for (KitDetailAddVO detail : details) {
            KitDetailEntity detailEntity = new KitDetailEntity();
            detailEntity.setKitId(kitId);
            detailEntity.setMaterialId(detail.getMaterialId());
            detailEntity.setPackingVersionId(detail.getPackingVersionId());
            detailEntities.add(detailEntity);
        }
        this.kitDetailService.saveBatch(detailEntities);
    }
}
