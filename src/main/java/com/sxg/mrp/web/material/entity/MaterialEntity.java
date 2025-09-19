package com.sxg.mrp.web.material.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sxg.mybatisplus.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 从GS同步
 * @author: jisai
 * @date: 2025/9/19 16:02
 */
@Data
@TableName("material")
@EqualsAndHashCode(callSuper = true)
public class MaterialEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -4361569730046948210L;

}
