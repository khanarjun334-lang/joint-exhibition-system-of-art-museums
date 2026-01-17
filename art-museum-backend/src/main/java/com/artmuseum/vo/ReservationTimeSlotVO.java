package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 预约时段VO
 * 用于表示数据库中的预约时段记录
 */
@Data
public class ReservationTimeSlotVO {
    private Long id;
    private Long exhibitionId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer totalQuota;
    private Integer usedQuota;
    private Integer remainingQuota;
    private Integer status;
    private String statusText;
    private LocalDateTime createTime;
}
