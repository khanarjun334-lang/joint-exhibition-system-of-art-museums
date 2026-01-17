package com.artmuseum.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 新闻DTO
 */
@Data
public class NewsDTO {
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
    private Long exhibitionId;
    private Long artworkId;
    private Integer isFeatured;
    private Integer isTop;
    private Integer status;
    private LocalDateTime publishTime;
}
