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
     * 展览包含的艺术品列表
     */
    private List<ArtworkVO> artworks;
}
