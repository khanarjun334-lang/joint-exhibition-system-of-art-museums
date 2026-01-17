package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 艺术品VO
 */
@Data
public class ArtworkVO {

    private Long id;

    private Long museumId;

    private String museumName;

    private Long categoryId;

    private String categoryName;

    private String name;

    private String author;

    private String era;

    private String material;

    private String size;

    private String description;

    private String coverImage;

    private String images;

    private Integer viewCount;

    /**
     * 创作年份
     */
    private Integer creationYear;

    /**
     * 艺术流派/风格
     */
    private String artStyle;

    /**
     * 收藏编号
     */
    private String collectionNo;

    /**
     * 实物状态: 0-在库, 1-展出中, 2-外借, 3-修复中
     */
    private Integer physicalStatus;

    /**
     * 当前位置
     */
    private String currentLocation;

    /**
     * 相关艺术品推荐列表
     */
    private java.util.List<ArtworkVO> relatedArtworks;

    /**
     * 展览中的排序顺序 (仅在展览艺术品列表中使用)
     */
    private Integer sort;

    private Integer status;

    private LocalDateTime createTime;
}
