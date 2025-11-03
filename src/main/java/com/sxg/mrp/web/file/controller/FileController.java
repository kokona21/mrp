package com.sxg.mrp.web.file.controller;

import com.sxg.mrp.web.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author: jisai
 * @date: 2025/11/3 15:34
 */
@RestController
@Tag(name = "文件管理", description = "文件管理相关接口")
public class FileController {

    @Resource
    private FileService fileService;

    @PostMapping(value = "/uploadFile")
    @Operation(summary = "上传文件", description = "上传文件并返回文件ID")
    public Long uploadFile(@RequestParam("file") MultipartFile file) {
        return fileService.uploadFile(file);
    }
}
