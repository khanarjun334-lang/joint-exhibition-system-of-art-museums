package com.artmuseum.vo;

import lombok.Data;

/**
 * 可用时段VO
 * 用于用户端展示可预约的时段信息
 */
@Data
public class AvailableTimeSlotVO {

    /**
     * 时段（如：10:00-12:00）
     */
    private String time;

    /**
     * 该时段的最大容量
     */
    private Integer maxCapacity;

    /**
     * 当前预约人数
     */
    private Integer currentCount;

    /**
     * 是否可预约
     */
    private Boolean available;
}
