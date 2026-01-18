package com.artmuseum.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 预约统计数据
 */
@Data
public class ReservationStatsVO {
    /**
     * 近7日预约趋势
     */
    private List<DailyTrend> trend;
    
    /**
     * 预约状态分布（Map格式，兼容前端）
     */
    private Map<String, Long> statusStats;
}
