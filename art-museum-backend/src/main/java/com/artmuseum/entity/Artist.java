package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 艺术家实体
 */
@Data
@TableName("biz_artist")
public class Artist implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 艺术家姓名
     */
    private String name;

    /**
     * 英文名
     */
    private String nameEn;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 国籍
     */
    private String nationality;

    /**
     * 出生年份
     */
    private String birthYear;

    /**
     * 逝世年份
     */
    private String deathYear;

    /**
     * 艺术流派
     */
    private String artStyle;

    /**
     * 简介
     */
    private String biography;

    /**
     * 详细介绍
     */
    private String description;

    /**
     * 代表作品(JSON数组)
     */
    private String masterpieces;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
