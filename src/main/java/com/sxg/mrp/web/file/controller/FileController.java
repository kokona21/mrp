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
 * <h1>文件管理控制器</h1>
 * <h2>1 具体实现方式</h2>
 * <p>1.1 相关表</p>
 * <table style="border-collapse: collapse;">
 *     <tr>
 *         <th align = "center" style="border:1px solid #000;">表名</th>
 *         <th align = "center" style="border:1px solid #000;">描述</th>
 *         <th align = "center" style="border:1px solid #000;">用途</th>
 *     </tr>
 *     <tr>
 *         <td align = "center" style="border:1px solid #000;">file_session</td>
 *         <td align = "center" style="border:1px solid #000;">文件上传会话表</td>
 *         <td align = "center" style="border:1px solid #000;">文件上传会话表，用于管理文件上传会话</td>
 *     </tr>
 *     <tr>
 *         <td align = "center" style="border:1px solid #000;">file</td>
 *         <td align = "center" style="border:1px solid #000;">文件表</td>
 *         <td align = "center" style="border:1px solid #000;">文件表，用于存储文件信息</td>
 *     </tr>
 *     <tr>
 *         <td align = "center" style="border:1px solid #000;">file_temp</td>
 *         <td align = "center" style="border:1px solid #000;">文件临时表</td>
 *         <td align = "center" style="border:1px solid #000;">文件临时表，用于存储临时文件信息</td>
 *     </tr>
 * </table>
 * <h2>2 使用方法</h2>
 * <p>
 *     1.业务新增通过/createUploadSession/{bizType}根据业务类型创建上传会话 <br />
 *     2.业务编辑通过/createEditUploadSession接口创建上传会话 <br />
 *     3.获取到上传会话后，后续上传文件通过/uploadFile/{sessionId}接口上传文件 <br />
 *     4.删除文件通过/deletedFile/{sessionId}/{fileId}接口删除文件 <br />
 *     5.取消上传会话（仅适用于关闭窗口或者取消保存）通过/cancelUploadSession/{sessionId}接口取消上传会话 <br />
 * </p>
 * <h2>3 实现逻辑</h2>
 * <p>
 *     1.获取到上传会话后，将文件信息保存到文件表中，并将文件上传到minIO。并将文件关联关系记录到临时文件表中，关联操作类型为：新增（1） <br />
 *     2.删除文件直接将文件表中记录标记删除，同时将临时文件表中的关联操作类型修改为：删除（2） <br />
 *     3.业务编辑时先根据业务类型将原有文件的关联关系复制到临时文件表中，关联操作类型为：原有文件（0） <br />
 *     4.业务新增时，将操作类型为新增（1）的文件从临时文件表中同步到业务文件关联表中 <br />
 *     5.业务编辑时，将操作类型为删除（2）的文件从临时文件表中同步到业务文件关联表中删除，将操作类型为新增（1）的文件从临时文件表中同步到业务文件关联表中 <br />
 *     6.关闭上传会话
 * </p>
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

    @PostMapping("/completeFileSession/{sessionId}")
    @Operation(summary = "完成上传会话", description = "完成指定ID的上传会话，用于保存时调用")
    public void completeFileSession(@PathVariable @Schema(description = "会话id") Long sessionId) {
        fileSessionService.finishFileSession(sessionId);
    }


}
