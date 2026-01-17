package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首页轮播图实体
 */
@Data
@TableName("cms_banner")
public class Banner implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 副标题
     */
    private String subtitle;

    /**
     * 图片URL
     */
    private String image;

    /**
     * 移动端图片URL
     */
    private String mobileImage;

    /**
     * 链接类型：news-新闻，exhibition-展览，artwork-艺术品，museum-美术馆，external-外部链接
     */
    private String linkType;

    /**
     * 关联ID（根据linkType）
     */
    private Long linkId;

    /**
     * 外部链接URL
     */
    private String linkUrl;

    /**
     * 展示位置：home-首页，user-用户首页
     */
    private String position;

    /**
     * 排序（数字越大越靠前）
     */
    private Integer sortOrder;

    /**
     * 背景颜色
     */
    private String backgroundColor;

    /**
     * 文字颜色
     */
    private String textColor;

    /**
     * 按钮文字
     */
    private String buttonText;

    /**
     * 按钮颜色
     */
    private String buttonColor;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 点击次数
     */
    private Integer clickCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
