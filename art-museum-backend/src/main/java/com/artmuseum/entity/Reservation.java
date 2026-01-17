package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体
 */
@Data
@TableName("biz_reservation")
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 预约编号
     */
    private String reservationNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 展览ID
     */
    private Long exhibitionId;

    /**
     * 参观日期
     */
    private LocalDate visitDate;

    /**
     * 参观人姓名
     */
    private String visitorName;

    /**
     * 参观人电话
     */
    private String visitorPhone;

    /**
     * 参观人数
     */
    private Integer visitorCount;

    /**
     * 参观时段
     */
    private String visitTime;

    /**
     * 预约备注
     */
    private String remarks;

    /**
     * 状态: 0-已取消, 1-已预约, 2-已签到
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
