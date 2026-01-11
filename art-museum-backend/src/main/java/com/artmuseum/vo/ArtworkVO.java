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

    private Integer status;

    private LocalDateTime createTime;
}
