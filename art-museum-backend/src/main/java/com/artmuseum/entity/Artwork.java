package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 艺术品实体
 */
@Data
@TableName("biz_artwork")
public class Artwork implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属美术馆ID
     */
    private Long museumId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 艺术品名称
     */
    private String name;

    /**
     * 作者
     */
    private String author;

    /**
     * 年代
     */
    private String era;

    /**
     * 材质
     */
    private String material;

    /**
     * 尺寸
     */
    private String size;

    /**
     * 描述
     */
    private String description;

    /**
     * 封面图片
     */
    private String coverImage;

    /**
     * 图片列表(JSON)
     */
    private String images;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 创作年份
     */
    @TableField("creation_year")
    private Integer creationYear;

    /**
     * 艺术流派/风格
     */
    @TableField("art_style")
    private String artStyle;

    /**
     * 收藏编号
     */
    @TableField("collection_no")
    private String collectionNo;

    /**
     * 实物状态: 0-在库, 1-展出中, 2-外借, 3-修复中
     */
    @TableField("physical_status")
    private Integer physicalStatus;

    /**
     * 当前位置
     */
    @TableField("current_location")
    private String currentLocation;

    /**
     * 状态: 0-下架, 1-上架
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
