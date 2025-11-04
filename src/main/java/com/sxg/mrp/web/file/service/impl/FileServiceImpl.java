package com.sxg.mrp.web.file.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.helper.MinIoHelper;
import com.sxg.mrp.web.file.entity.FileEntity;
import com.sxg.mrp.web.file.mapper.FileMapper;
import com.sxg.mrp.web.file.service.FileService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author: jisai
 * @date: 2025/11/3 15:27
 */
@Slf4j
@Service
public class FileServiceImpl extends ServiceImpl<FileMapper, FileEntity> implements FileService {

    @Resource
    private MinIoHelper minIoHelper;

    /**
     * 上传文件
     * @param file 文件
     * @return 文件ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public Long uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CommonException("文件有误，请重新上传");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new CommonException("文件有误，请重新上传");
        }
        // 获取文件扩展名
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        try {
            String result = minIoHelper.uploadFile(file.getInputStream(), fileExtension);
            FileEntity fileEntity = new FileEntity();
            fileEntity.setFileName(originalFilename);
            fileEntity.setFilePath(result);
            fileEntity.setFileSize(file.getSize());
            this.save(fileEntity);
            return fileEntity.getId();
        } catch (Exception e) {
           log.error("upload file error", e);
           throw new CommonException("文件上传失败，请稍后再试", e);
        }
    }

    /**
     * 根据文件ID集合，批量检查文件是否存在
     * @param fileIds 文件ID集合
     * @return 文件ID与是否存在的映射关系
     */
    @Override
    public Map<Long, Boolean> checkFilesExistenceByIds(Collection<Long> fileIds) {
        List<FileEntity> fileEntities = this.listByIds(fileIds);
        return fileEntities.stream()
                .collect(Collectors.toMap(FileEntity::getId, fileEntity -> true));
    }
}
