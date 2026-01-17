package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 轮播图VO
 */
@Data
public class BannerVO {
    private Long id;
    private String title;
    private String subtitle;
    private String image;
    private String mobileImage;
    private String linkType;
    private Long linkId;
    private String linkUrl;
    private String position;
    private Integer sortOrder;
    private String backgroundColor;
    private String textColor;
    private String buttonText;
    private String buttonColor;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer viewCount;
    private Integer clickCount;
    private LocalDateTime createTime;
}
