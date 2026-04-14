package com.sxg.mrp.web.kit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sxg.mrp.web.file.FileVO;
import com.sxg.mrp.web.kit.entity.KitFileEntity;

import java.util.List;

/**
 * @author: jisai
 * @date: 2026/2/3 13:44
 */
public interface KitFileMapper extends BaseMapper<KitFileEntity> {

    /**
     * 根据套装号ID获取文件列表
     * @param kitId 套装号ID
     * @return 文件列表
     */
    List<FileVO> selectKitFileByKitId(Long kitId);
}
