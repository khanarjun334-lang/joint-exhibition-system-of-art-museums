package com.artmuseum.vo;

import lombok.Data;

/**
 * 时段VO
 * 用于展示可预约的时段信息，包含容量和可用性
 */
@Data
public class TimeSlotVO {
    /**
     * 时段标识 (e.g., "09:00-10:00")
     */
    private String timeSlot;
    
    /**
     * 总容量
     */
    private Integer totalCapacity;
    
    /**
     * 已预约数量
     */
    private Integer bookedCount;
    
    /**
     * 剩余容量
     */
    private Integer availableCount;
    
    /**
     * 是否可预约
     */
    private Boolean available;
}
