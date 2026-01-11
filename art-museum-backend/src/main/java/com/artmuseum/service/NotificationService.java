package com.artmuseum.service;

import com.artmuseum.vo.NotificationVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface NotificationService {
    
    void create(Long userId, String title, String content, Integer type);
    
    IPage<NotificationVO> getList(Long userId, Integer pageNum, Integer pageSize);
    
    Integer getUnreadCount(Long userId);
    
    void markAsRead(Long id, Long userId);
    
    void markAllAsRead(Long userId);
    
    void delete(Long id, Long userId);
}
