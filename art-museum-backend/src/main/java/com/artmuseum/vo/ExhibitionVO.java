package com.artmuseum.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 展览VO
 */
@Data
public class ExhibitionVO {

    private Long id;

    private Long museumId;

    private String museumName;

    private String name;

    private String description;

    private String coverImage;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer dailyLimit;

    private BigDecimal ticketPrice;

    private Integer status;

    private String statusText;

    private Integer isJoint;

    private Long jointExhibitionId;

    private LocalDateTime createTime;

    /**
     * 每日开放时间
     */
    private String dailyOpenTime;

    /**
     * 休息日
     */
    private String closedDays;

    /**
     * 策展人
     */
    private String curator;

    /**
     * 策展人寄语
     */
    private String curatorNote;

    /**
     * 参观须知
     */
    private String visitNotice;

    /**
     * 展览主题
     */
    private String theme;

    /**
     * 展览亮点
     */
    private String highlights;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 展览包含的艺术品列表
     */
    private List<ArtworkVO> artworks;
}
