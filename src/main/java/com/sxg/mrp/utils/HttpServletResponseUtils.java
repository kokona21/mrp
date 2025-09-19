package com.sxg.mrp.utils;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * httpServletResponse工具类 主要用来下载文件
 * @author: jisai
 * @date: 2025/3/29 9:09
 */
public final class HttpServletResponseUtils {

    private HttpServletResponseUtils() {}

    public static void downloadExcelFile(String fileName, File file, HttpServletResponse response) {
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        response.setHeader("Content-Length", String.valueOf(file.length()));
        try (BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
                ServletOutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = bufferedInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
