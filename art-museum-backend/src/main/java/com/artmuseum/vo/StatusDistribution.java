package com.artmuseum.vo;

import lombok.Data;

/**
 * 状态分布统计
 */
@Data
public class StatusDistribution {
    /**
     * 状态名称
     */
    private String status;
    
    /**
     * 数量
     */
    private Long count;
}
