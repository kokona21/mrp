package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.sxg.common.Result;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.GatewayHelper;
import com.sxg.mrp.utils.CglibBeanUtils;
import com.sxg.mrp.vo.GsTableResult;
import com.sxg.mrp.vo.GsWarehouseVO;
import com.sxg.mrp.web.material.entity.WarehouseEntity;
import com.sxg.mrp.web.material.mapper.WarehouseMapper;
import com.sxg.mrp.web.material.service.WarehouseService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/10/21 15:14
 */
@Slf4j
@Service
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, WarehouseEntity> implements WarehouseService {

    @Resource
    private GatewayHelper gatewayHelper;

    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void syncFromGS() {
        log.info("开始同步GS仓库数据");
        String requestBody = """
                {
                  "whNo": "",
                  "whLevel": "",
                  "whName": ""
                }
                """;
        try {
            Result<GsTableResult<GsWarehouseVO>> gsTableResultResult = gatewayHelper.sendPostRequest("gs/cwbase/ossi/wapi/ossi_opendata/whSave", requestBody, new TypeReference<>() {
            }, null);
            if (gsTableResultResult == null) {
                throw new CommonException("获取GS仓库数据失败，返回结果为空");
            }
            GsTableResult<GsWarehouseVO> gsTableData = gsTableResultResult.getData();
            if (gsTableData == null) {
                throw new CommonException("获取GS仓库数据失败，数据为空");
            }
            List<GsWarehouseVO> gsWarehouseVOList = gsTableData.getTable();
            if (gsWarehouseVOList == null || gsWarehouseVOList.isEmpty()) {
                throw new CommonException("获取GS仓库数据失败，数据列表为空");
            }
            List<WarehouseEntity> all = this.list();
            Map<String, WarehouseEntity> localCodeMap = all.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode())).collect(Collectors.toMap(WarehouseEntity::getCode, Function.identity(), (v1, v2) -> v2));
            List<WarehouseEntity> insertList = new ArrayList<>();
            List<WarehouseEntity> updateList = new ArrayList<>();
            Map<String, GsWarehouseVO> gsCodeMap = new HashMap<>();
            for (GsWarehouseVO gsWarehouseVO : gsWarehouseVOList) {
                if (gsWarehouseVO == null || StringUtils.isBlank(gsWarehouseVO.getCode())) {
                    // 跳过无效数据
                    continue;
                }
                gsCodeMap.put(gsWarehouseVO.getCode(), gsWarehouseVO);
                WarehouseEntity existingEntity = localCodeMap.get(gsWarehouseVO.getCode());
                if (existingEntity == null) {
                    // 新增仓库
                    WarehouseEntity warehouse = CglibBeanUtils.copy(gsWarehouseVO, WarehouseEntity::new);
                    insertList.add(warehouse);
                    continue;
                }
                // 更新已有仓库信息
                String name = existingEntity.getName();
                String gsName = gsWarehouseVO.getName();
                if (!StringUtils.equals(name, gsName)) {
                    WarehouseEntity updateEntity = new WarehouseEntity();
                    updateEntity.setId(existingEntity.getId());
                    updateEntity.setName(gsName);
                    updateEntity.setVersion(existingEntity.getVersion());
                    updateList.add(updateEntity);
                }
            }
            // 需要删除的数据
            List<String> needToDeleteCodeList = all.stream().filter(e -> e != null && !gsCodeMap.containsKey(e.getCode())).map(WarehouseEntity::getCode).toList();
            if (!insertList.isEmpty()) {
                log.info("同步GS仓库数据，新增仓库数量：{}", insertList.size());
                this.saveBatch(insertList);
            }
            if (!updateList.isEmpty()) {
                log.info("同步GS仓库数据，更新仓库数量：{}", updateList.size());
                this.updateBatchById(updateList);
            }
            if (!needToDeleteCodeList.isEmpty()) {
                log.info("同步GS仓库数据，删除仓库数量：{}", needToDeleteCodeList.size());
                this.lambdaUpdate().in(WarehouseEntity::getCode, needToDeleteCodeList).remove();
            }
            log.info("同步GS仓库数据完成");
        } catch (Exception e) {
            log.error("同步GS仓库数据失败", e);
            throw new CommonException("同步GS仓库数据失败", e);
        }
    }

    /**
     * 通过仓库编码列表获取仓库信息列表
     * @param warehouseCodes 仓库编码列表
     * @return 仓库信息列表
     */
    @Override
    public List<WarehouseEntity> listByWarehouseCodes(Collection<String> warehouseCodes) {
        if (warehouseCodes == null || warehouseCodes.isEmpty()) {
            return Collections.emptyList();
        }
        return this.lambdaQuery().in(WarehouseEntity::getCode, warehouseCodes).list();
    }
}
