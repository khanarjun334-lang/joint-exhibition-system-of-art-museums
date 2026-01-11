package com.artmuseum.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TimeSlotDTO {
    private Long id;
    private Long exhibitionId;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer totalQuota;
    private Integer status;
}
