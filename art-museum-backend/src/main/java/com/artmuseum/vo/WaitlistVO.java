package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WaitlistVO {
    private Long id;
    private Long userId;
    private String userName;
    private Long exhibitionId;
    private String exhibitionName;
    private Long timeSlotId;
    private Integer queueNumber;
    private Integer status;
    private String statusText;
    private LocalDateTime createTime;
}
