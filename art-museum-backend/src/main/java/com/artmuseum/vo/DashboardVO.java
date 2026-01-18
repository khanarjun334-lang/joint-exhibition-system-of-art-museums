package com.artmuseum.vo;

import lombok.Data;

/**
 * 仪表盘统计数据
 */
@Data
public class DashboardVO {
    /**
     * 用户总数（仅超级管理员可见）
     */
    private Long userCount;
    
    /**
     * 美术馆总数（仅超级管理员可见）
     */
    private Long museumCount;
    
    /**
     * 艺术品总数
     */
    private Long artworkCount;
    
    /**
     * 展览总数
     */
    private Long exhibitionCount;
    
    /**
     * 进行中展览数
     */
    private Long ongoingExhibitionCount;
    
    /**
     * 今日预约数
     */
    private Long todayReservationCount;
    
    /**
     * 艺术家总数（全局共享）
     */
    private Long artistCount;
    
    /**
     * 今日签到数
     */
    private Long checkinCount;
}
