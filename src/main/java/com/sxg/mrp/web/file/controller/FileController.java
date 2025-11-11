package com.sxg.mrp.web.file.controller;

import com.sxg.mrp.web.file.service.FileService;
import com.sxg.mrp.web.file.service.FileUploadSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: jisai
 * @date: 2025/11/3 15:34
 */
@RestController
@Tag(name = "文件管理", description = "文件管理相关接口")
@RequestMapping("/file")
public class FileController {

    @Resource
    private FileService fileService;

    @Resource
    private FileUploadSessionService fileUploadSessionService;

    @PostMapping(value = "/uploadFile")
    @Operation(summary = "上传文件", description = "上传文件并返回文件ID")
    public Long uploadFile(@RequestParam("file") MultipartFile file) {
        return fileService.uploadFile(file);
    }

    @PostMapping("/createUploadSession")
    @Operation(summary = "创建上传会话", description = "创建一个上传会话并返回会话ID")
    public Long createUploadSession() {
        return fileUploadSessionService.createUploadSession();
    }
}
