package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class TimeSlotVO {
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
