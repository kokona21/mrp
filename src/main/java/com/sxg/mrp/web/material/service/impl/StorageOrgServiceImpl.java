package com.sxg.mrp.web.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.sxg.common.Result;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.GatewayHelper;
import com.sxg.mrp.vo.GsStorageOrgVO;
import com.sxg.mrp.vo.GsTableResult;
import com.sxg.mrp.web.material.entity.StorageOrgEntity;
import com.sxg.mrp.web.material.mapper.StorageOrgMapper;
import com.sxg.mrp.web.material.service.StorageOrgService;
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
 * @date: 2025/10/25 16:25
 */
@Slf4j
@Service
public class StorageOrgServiceImpl extends ServiceImpl<StorageOrgMapper, StorageOrgEntity> implements StorageOrgService {

    @Resource
    private GatewayHelper gatewayHelper;

    /**
     * 从GS同步库存组织数据
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void syncFromGS() {
        log.info("开始从GS同步库存组织数据");
        String requestBody = """
                {
                  "orgName": "",
                  "orgId": "",
                  "OrganizationType": "3",
                  "orgNo": ""
                }
                """;
        try {
            Result<GsTableResult<GsStorageOrgVO>> gsTableResultResult = gatewayHelper.sendPostRequest("gs/cwbase/ossi/wapi/ossi_opendata/orgSave", requestBody, new TypeReference<>() {}, null);
            if (gsTableResultResult == null) {
                throw new CommonException("从GS获取库存组织数据失败，返回结果为空");
            }
            GsTableResult<GsStorageOrgVO> gsTableResult = gsTableResultResult.getData();
            if (gsTableResult == null) {
                throw new CommonException("从GS获取库存组织数据失败，返回数据为空");
            }
            List<GsStorageOrgVO> gsStorageOrgList = gsTableResult.getTable();
            if (gsStorageOrgList == null || gsStorageOrgList.isEmpty()) {
                log.warn("从GS获取库存组织数据为空");
                return;
            }
            List<StorageOrgEntity> all = this.list();
            Map<String, StorageOrgEntity> localCodeMap = all.stream().filter(e -> e != null && StringUtils.isNotBlank(e.getCode())).collect(Collectors.toMap(StorageOrgEntity::getCode, Function.identity(), (v1, v2) -> v2));
            Map<String, GsStorageOrgVO> gsCodeMap = new HashMap<>();
            List<StorageOrgEntity> insertList = new ArrayList<>();
            List<StorageOrgEntity> updateList = new ArrayList<>();
            for (GsStorageOrgVO gsStorageOrgVO : gsStorageOrgList) {
                String code = gsStorageOrgVO.getCode();
                String name = gsStorageOrgVO.getName();
                if (StringUtils.isBlank(code)) {
                    log.warn("库存组织编码为空，跳过该条数据: {}", gsStorageOrgVO);
                    continue;
                }
                gsCodeMap.put(code, gsStorageOrgVO);
                StorageOrgEntity existingEntity = localCodeMap.get(code);
                if (existingEntity == null) {
                    //新增
                    StorageOrgEntity newEntity = new StorageOrgEntity();
                    newEntity.setCode(code);
                    newEntity.setName(name);
                    insertList.add(newEntity);
                    continue;
                }
                //更新
                if (!StringUtils.equals(existingEntity.getName(), name)) {
                    StorageOrgEntity updateEntity = new StorageOrgEntity();
                    updateEntity.setId(existingEntity.getId());
                    updateEntity.setVersion(existingEntity.getVersion());
                    updateEntity.setName(name);
                    updateList.add(updateEntity);
                }
            }
            List<Long> deleteIdList = all.stream().filter(e -> e != null && !gsCodeMap.containsKey(e.getCode())).map(StorageOrgEntity::getId).toList();
            if (!insertList.isEmpty()) {
                this.saveBatch(insertList);
                log.info("从GS同步库存组织数据，新增{}条数据", insertList.size());
            }
            if (!updateList.isEmpty()) {
                this.updateBatchById(updateList);
                log.info("从GS同步库存组织数据，更新{}条数据", updateList.size());
            }
            if (!deleteIdList.isEmpty()) {
                this.removeByIds(deleteIdList);
                log.info("从GS同步库存组织数据，删除{}条数据", deleteIdList.size());
            }
            log.info("从GS同步库存组织数据完成");
        } catch (Exception e) {
            log.error("从GS同步仓储组织数据失败", e);
            throw new CommonException("从GS同步仓储组织数据失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StorageOrgEntity> listByOrgCodes(Collection<String> orgCodes) {
        if (orgCodes == null || orgCodes.isEmpty()) {
            return Collections.emptyList();
        }
        return this.lambdaQuery().in(StorageOrgEntity::getCode, orgCodes).list();
    }
}
