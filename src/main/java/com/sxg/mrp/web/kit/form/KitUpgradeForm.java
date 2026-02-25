package com.sxg.mrp.web.kit.form;

import com.sxg.mrp.web.kit.vo.KitDetailAddVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 套装号升级表单
 * @author: jisai
 * @date: 2026/2/24 16:13
 */
@Data
@Schema(name = "套装号升级表单", description = "套装号升级表单")
public class KitUpgradeForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 5705908357521080765L;

    @Schema(description = "原套装号ID")
    @NotNull(message = "原套装号ID不能为空")
    private Long originId;

    @Schema(description = "启用时间")
    private LocalDate enableDate;

    @Schema(description = "停用时间")
    private LocalDate disableDate;

    @Schema(description = "文件上传会话id")
    @NotNull(message = "文件上传会话id不能为空")
    private Long fileSessionId;

    @Schema(description = "描述")
    private String description;

    @Valid
    @Schema(description = "套装号明细集合")
    @NotBlank(message = "套装号明细集合不能为空")
    private List<KitDetailAddVO> details;

}
