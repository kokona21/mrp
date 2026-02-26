package com.sxg.mrp.web.file.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sxg.common.exception.CommonException;
import com.sxg.mrp.context.UserContext;
import com.sxg.mrp.helper.MinIoHelper;
import com.sxg.mrp.web.file.entity.FileEntity;
import com.sxg.mrp.web.file.entity.FileSessionEntity;
import com.sxg.mrp.web.file.enums.FileSessionStatus;
import com.sxg.mrp.web.file.mapper.FileMapper;
import com.sxg.mrp.web.file.mapper.FileSessionMapper;
import com.sxg.mrp.web.file.mapper.FileTempMapper;
import com.sxg.mrp.web.file.service.FileService;
import com.sxg.mrp.web.file.service.FileSessionService;
import com.sxg.mrp.web.file.service.FileTempService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: jisai
 * @date: 2025/11/3 15:27
 */
@Slf4j
@Service
public class FileServiceImpl extends ServiceImpl<FileMapper, FileEntity> implements FileService {

    @Resource
    private MinIoHelper minIoHelper;

    @Resource
    private FileSessionService fileSessionService;

    @Resource
    private FileTempService fileTempService;

    @Resource
    private FileSessionMapper fileSessionMapper;

    @Resource
    private FileTempMapper fileTempMapper;

    /**
     * 上传文件
     * @param file 文件
     * @return 文件ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public Long uploadFile(Long sessionId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CommonException("文件有误，请重新上传");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new CommonException("文件有误，请重新上传");
        }
        // 获取会话信息，检查是否允许上传
        FileSessionEntity fileSession = fileSessionMapper.selectByIdForUpdate(sessionId);
        if (fileSession == null) {
            throw new CommonException("上传会话不存在，请重新创建上传会话");
        }
        if (!FileSessionStatus.UPLOADING.getStatus().equals(fileSession.getStatus())) {
            throw new CommonException("上传会话已关闭，无法上传文件");
        }
        int uploadedCount = fileTempMapper.selectCountBySessionIdForUpdate(sessionId);
        if (uploadedCount >= fileSession.getMaxFiles()) {
            throw new CommonException("上传文件数量已达上限，无法继续上传");
        }
        Long creator = fileSession.getCreator();
        if (!UserContext.getUserId().equals(creator)) {
            throw new CommonException("当前会话不属于您，无法上传文件");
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
            // 更新会话的已上传文件数量
            fileSessionService.updateUploadedFileCount(sessionId);
            // 更新临时文件表
            fileTempService.saveTempFileRecord(fileEntity.getId(), sessionId);
            return fileEntity.getId();
        } catch (Exception e) {
           log.error("upload file error", e);
           throw new CommonException("文件上传失败，请稍后再试", e);
        }
    }

    /**
     * 删除文件
     * @param sessionId 会话ID
     * @param fileId 文件ID
     */
    @Override
    @Transactional(rollbackFor = {CommonException.class, Exception.class})
    public void deletedFile(Long sessionId, Long fileId) {
        this.removeById(fileId);
        fileTempService.deletedUploadFile(sessionId, fileId);
        fileSessionService.subFileCount(sessionId);
    }
}
