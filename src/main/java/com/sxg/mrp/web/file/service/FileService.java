package com.sxg.mrp.web.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.file.entity.FileEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.Map;

/**
 * @author: jisai
 * @date: 2025/11/3 15:26
 */
public interface FileService extends IService<FileEntity> {

    /**
     * 上传文件
     * @param file 文件
     * @return 文件ID
     */
    Long uploadFile(MultipartFile file);

    /**
     * 根据文件ID集合，批量检查文件是否存在
     * @param fileIds 文件ID集合
     * @return 文件ID与是否存在的映射关系
     */
    Map<Long, Boolean> checkFilesExistenceByIds(Collection<Long> fileIds);
}
