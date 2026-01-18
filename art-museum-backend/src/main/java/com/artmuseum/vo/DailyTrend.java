package com.artmuseum.vo;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 每日趋势统计
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DailyTrend {
    /**
     * 日期（格式：yyyy-MM-dd）
     */
    private String date;
    
    /**
     * 数量
     */
    private Long count;
}
