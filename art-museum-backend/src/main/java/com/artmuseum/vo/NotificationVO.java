package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationVO {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type;
    private String typeText;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}
