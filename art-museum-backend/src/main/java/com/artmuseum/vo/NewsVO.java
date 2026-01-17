package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 新闻VO
 */
@Data
public class NewsVO {
    private Long id;
    private String title;
    private String subtitle;
    private String coverImage;
    private String summary;
    private String content;
    private String category;
    private String tags;
    private String author;
    private Long museumId;
    private String museumName;
    private Long exhibitionId;
    private String exhibitionName;
    private Long artworkId;
    private String artworkName;
    private Integer viewCount;
    private Integer isFeatured;
    private Integer isTop;
    private Integer status;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
}
