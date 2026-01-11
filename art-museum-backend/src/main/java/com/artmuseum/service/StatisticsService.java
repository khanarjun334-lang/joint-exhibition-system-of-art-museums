package com.artmuseum.service;

import java.util.Map;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取仪表盘数据
     */
    Map<String, Object> getDashboard();

    /**
     * 获取展览统计
     */
    Map<String, Object> getExhibitionStats();

    /**
     * 获取预约统计
     */
    Map<String, Object> getReservationStats();
}
