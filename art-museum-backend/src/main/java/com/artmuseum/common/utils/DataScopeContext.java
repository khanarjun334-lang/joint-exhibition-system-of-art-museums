package com.artmuseum.common.utils;

/**
 * 数据范围上下文
 * 用于在Service层自动过滤数据
 */
public class DataScopeContext {
    
    private static final ThreadLocal<Long> MUSEUM_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SKIP_FILTER_HOLDER = new ThreadLocal<>();
    
    /**
     * 设置美术馆ID
     */
    public static void setMuseumId(Long museumId) {
        MUSEUM_ID_HOLDER.set(museumId);
    }
    
    /**
     * 获取美术馆ID
     */
    public static Long getMuseumId() {
        return MUSEUM_ID_HOLDER.get();
    }
    
    /**
     * 设置跳过过滤（用于超级管理员）
     */
    public static void setSkipFilter(boolean skip) {
        SKIP_FILTER_HOLDER.set(skip);
    }
    
    /**
     * 是否跳过过滤
     */
    public static boolean isSkipFilter() {
        Boolean skip = SKIP_FILTER_HOLDER.get();
        return skip != null && skip;
    }
    
    /**
     * 清除上下文
     */
    public static void clear() {
        MUSEUM_ID_HOLDER.remove();
        SKIP_FILTER_HOLDER.remove();
    }
}
