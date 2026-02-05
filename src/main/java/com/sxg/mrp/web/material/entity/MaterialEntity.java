package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 从GS同步
 * 数据，以及数据关系从WMS获取
 * 记录物料所属仓库和物料库存信息
 * 04 开头 包材，06 开头 成品
 * @author: jisai
 * @date: 2025/9/19 16:02
 */
@Data
@TableName("material")
@EqualsAndHashCode(callSuper = true)
public class MaterialEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -4361569730046948210L;

    /**
     * 物料名称
     */
    @TableField("material_name")
    private String materialName;

    /**
     * 物料编码
     */
    @TableField("material_code")
    private String materialCode;

    /**
     * 物料类别
     */
    @TableField("material_type")
    private Long materialType;

    /**
     * 物料规格
     */
    @TableField("material_spec")
    private String materialSpec;

    /**
     * 助记码
     */
    @TableField("mnemonic_code")
    private String mnemonicCode;

    /**
     * 状态
     */
    @TableField("status")
    private Boolean status;

    /**
     * 单位名称
     */
    @TableField("unit_name")
    private String unitName;

    /**
     * 体积 无对应字段
     */
    @TableField("volume")
    private BigDecimal volume;

    /**
     * 单重
     */
    @TableField("unit_weight")
    private BigDecimal unitWeight;

    /**
     * 防窜标识
     */
    @TableField("channeling_flag")
    private Boolean channelingFlag;

    /**
     * 溢量百分比
     */
    @TableField("overflow_percentage")
    private BigDecimal overflowPercentage;

    /**
     * 发货溢量百分比
     */
    @TableField("delivery_overflow_percentage")
    private BigDecimal deliveryOverflowPercentage;

    /**
     * 零售价
     */
    @TableField("retail_price")
    private BigDecimal retailPrice;

    /**
     * 初验标识 无对应字段
     */
    @TableField("init_check_flag")
    private Boolean initCheckFlag;

    /**
     * 检验标识 无对应字段
     */
    @TableField("check_flag")
    private Boolean checkFlag;

    /**
     * 抽检比例 无对应字段
     */
    @TableField("check_ratio")
    private BigDecimal checkRatio;

    /**
     * 产地
     */
    @TableField("origin_place")
    private String originPlace;

}
