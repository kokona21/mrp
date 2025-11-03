package com.sxg.mrp.helper;

import com.sxg.common.exception.CommonException;
import io.minio.*;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

/**
 * @author: jisai
 * @date: 2025/3/15 16:10
 */
@Slf4j
public record MinIoHelper(MinioClient minioClient, String bucketName) {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd/");

    public String uploadFile(InputStream inputStream, String fileExtension) {
        String filePath = formatter.format(LocalDate.now(ZoneId.of("+8"))) + UUID.randomUUID() + fileExtension;
        try {
            ObjectWriteResponse response = minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(filePath)
                            .stream(inputStream, inputStream.available(), -1)
                            .build()
            );
            return response.object();
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new CommonException("文件上传失败", e);
        }
    }

    /**
     * 删除文件
     *
     * @param filePath 文件路径
     */
    public void deleteFile(String filePath) {
        log.info("暂不删除，后续再说");
    }

    public String downloadFile(String filePath) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            GetObjectResponse objectResponse = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(filePath)
                            .build()
            );
            byte[] buf = new byte[1024];
            int length;
            while ((length = objectResponse.read(buf)) != -1) {
                outputStream.write(buf, 0, length);
            }
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new CommonException("文件下载失败", e);
        }
    }

    /**
     * 获取文件对象
     *
     * @param filePath 文件路径
     * @return GetObjectResponse 文件对象响应
     */
    public GetObjectResponse getObject(String filePath) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(filePath)
                            .build()
            );
        } catch (Exception e) {
            log.error("获取文件失败", e);
            return null;
        }
    }
}
