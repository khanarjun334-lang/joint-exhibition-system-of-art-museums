package com.artmuseum.vo;

import lombok.Data;

/**
 * 分类分布统计
 */
@Data
public class CategoryDistribution {
    /**
     * 分类名称
     */
    private String category;
    
    /**
     * 数量
     */
    private Long count;
}
