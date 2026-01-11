package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 预约时段实体
 */
@Data
@TableName("biz_reservation_time_slot")
public class ReservationTimeSlot {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 展览ID */
    private Long exhibitionId;

    /** 日期 */
    private LocalDate slotDate;

    /** 开始时间 */
    private LocalTime startTime;

    /** 结束时间 */
    private LocalTime endTime;

    /** 总名额 */
    private Integer totalQuota;

    /** 已用名额 */
    private Integer usedQuota;

    /** 状态(0关闭1开放) */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
