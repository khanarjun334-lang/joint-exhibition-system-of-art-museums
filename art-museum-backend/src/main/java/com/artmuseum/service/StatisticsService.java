package com.artmuseum.service;

import com.artmuseum.vo.DashboardVO;
import com.artmuseum.vo.ExhibitionStatsVO;
import com.artmuseum.vo.ReservationStatsVO;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取仪表盘数据（根据用户角色自动过滤）
     */
    DashboardVO getDashboard();

    /**
     * 获取展览统计数据（根据用户角色自动过滤）
     */
    ExhibitionStatsVO getExhibitionStats();

    /**
     * 获取预约统计数据（根据用户角色自动过滤）
     */
    ReservationStatsVO getReservationStats();
}
