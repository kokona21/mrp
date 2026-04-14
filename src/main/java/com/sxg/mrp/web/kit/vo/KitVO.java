package com.sxg.mrp.web.kit.vo;

import com.sxg.mrp.web.file.FileVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @author: jisai
 * @date: 2026/4/13 15:37
 */
@Data
@Schema(name = "套装号值对象", description = "套装号值对象")
public class KitVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 4643768681286870743L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "规格型号")
    private String materialSpec;

    /**
     * 套装号
     */
    @Schema(description = "套装号")
    private Integer kitNumber;

    /**
     * 启用时间
     */
    @Schema(description = "启用时间")
    private LocalDate enableDate;

    /**
     * 停用时间
     */
    @Schema(description = "停用时间")
    private LocalDate disableDate;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "文件列表")
    private List<FileVO> files;
}
