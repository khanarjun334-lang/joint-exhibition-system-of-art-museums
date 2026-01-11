package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 候补预约实体
 */
@Data
@TableName("biz_reservation_waitlist")
public class ReservationWaitlist {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 展览ID */
    private Long exhibitionId;

    /** 时段ID */
    private Long timeSlotId;

    /** 排队序号 */
    private Integer queueNumber;

    /** 状态(0已取消1排队中2已转正3已过期) */
    private Integer status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
