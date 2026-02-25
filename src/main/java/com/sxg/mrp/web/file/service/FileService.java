package com.sxg.mrp.web.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sxg.mrp.web.file.entity.FileEntity;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: jisai
 * @date: 2025/11/3 15:26
 */
public interface FileService extends IService<FileEntity> {

    /**
     * 上传文件
     * @param file 文件
     * @param sessionId 会话ID
     * @return 文件ID
     */
    Long uploadFile(Long sessionId, MultipartFile file);

    /**
     * 删除文件
     * @param sessionId 会话ID
     * @param fileId 文件ID
     */
    void deletedFile(Long sessionId, Long fileId);
}
