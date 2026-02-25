package com.sxg.mrp.web.file.controller;

import com.sxg.common.exception.CommonException;
import com.sxg.mrp.web.file.enums.FileUploadBizType;
import com.sxg.mrp.web.file.form.EditUploadSessionForm;
import com.sxg.mrp.web.file.service.FileService;
import com.sxg.mrp.web.file.service.FileSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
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
    private FileSessionService fileSessionService;

    @PostMapping(value = "/uploadFile/{sessionId}")
    @Operation(summary = "上传文件", description = "上传文件并返回文件ID")
    public Long uploadFile(@PathVariable @Schema(description = "会话id") Long sessionId, @Schema(description = "文件") @RequestParam("file") MultipartFile file) {
        return fileService.uploadFile(sessionId, file);
    }

    @PostMapping("/createUploadSession/{bizType}")
    @Operation(summary = "创建上传会话", description = "创建一个上传会话并返回会话ID")
    public Long createUploadSession(@PathVariable @Schema(description = "业务类型 1：套装号管理 2：包材版本管理") Integer bizType) {
        FileUploadBizType uploadBizType = FileUploadBizType.of(bizType);
        if (uploadBizType == null) {
            throw new CommonException("无效的业务类型");
        }
        return fileSessionService.createUploadSession(uploadBizType);
    }

    @PostMapping("/deletedFile/{sessionId}/{fileId}")
    @Operation(summary = "删除文件", description = "删除指定ID的文件")
    public void deletedFile(@PathVariable @Schema(description = "会话id") Long sessionId, @PathVariable @Schema(description = "文件id") Long fileId) {
        fileService.deletedFile(sessionId, fileId);
    }

    @PostMapping("/createEditUploadSession")
    @Operation(summary = "创建编辑上传会话", description = "创建一个编辑上传会话并返回会话ID")
    public Long createEditUploadSession(@Valid @RequestBody EditUploadSessionForm sessionForm) {
        return fileSessionService.createEditUploadSession(sessionForm);
    }

    @PostMapping("/cancelUploadSession/{sessionId}")
    @Operation(summary = "取消上传会话", description = "关闭指定ID的上传会话，用于未点击保存，直接关闭窗口或取消保存时调用。后续该会话直接不可用")
    public void cancelUploadSession(@PathVariable @Schema(description = "会话id") Long sessionId) {
        fileSessionService.cancelUploadSession(sessionId);
    }


}
