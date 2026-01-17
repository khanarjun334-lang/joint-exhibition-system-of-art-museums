package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 展览DTO
 */
@Data
public class ExhibitionDTO {

    private Long id;

    @NotNull(message = "美术馆不能为空")
    private Long museumId;

    @NotBlank(message = "展览名称不能为空")
    private String name;

    private String description;

    private String coverImage;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer dailyLimit;

    private BigDecimal ticketPrice;

    private Integer status;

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
}
