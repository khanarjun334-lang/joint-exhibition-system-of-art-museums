package com.artmuseum.vo;

import lombok.Data;
import java.util.Map;

/**
 * 展览统计数据
 */
@Data
public class ExhibitionStatsVO {
    /**
     * 展览状态分布（Map格式，兼容前端）
     */
    private Map<String, Long> statusStats;
}
