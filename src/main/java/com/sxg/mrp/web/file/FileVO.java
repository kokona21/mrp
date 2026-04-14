package com.sxg.mrp.web.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: jisai
 * @date: 2026/4/13 15:43
 */
@Data
@Schema(name = "文件值对象", description = "文件值对象")
public class FileVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1837128347885385245L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "文件名")
    private String fileName;
}
