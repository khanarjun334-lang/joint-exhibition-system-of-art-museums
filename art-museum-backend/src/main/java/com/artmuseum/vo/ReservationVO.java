package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约VO
 */
@Data
public class ReservationVO {

    private Long id;

    private String reservationNo;

    private Long userId;

    private String username;

    private Long exhibitionId;

    private String exhibitionName;

    private String museumName;

    private LocalDate visitDate;

    /**
     * 参观时段
     */
    private String visitTime;

    private String visitorName;

    private String visitorPhone;

    private Integer visitorCount;

    /**
     * 预约备注
     */
    private String remarks;

    private Integer status;

    private String statusText;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
