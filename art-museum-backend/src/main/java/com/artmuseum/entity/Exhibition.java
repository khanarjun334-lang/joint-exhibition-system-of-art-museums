package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 展览实体
 */
@Data
@TableName("biz_exhibition")
public class Exhibition implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 美术馆ID
     */
    private Long museumId;

    /**
     * 展览名称
     */
    private String name;

    /**
     * 展览描述
     */
    private String description;

    /**
     * 封面图片
     */
    private String coverImage;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 每日限额
     */
    private Integer dailyLimit;

    /**
     * 票价
     */
    private BigDecimal ticketPrice;

    /**
     * 状态: 0-草稿, 1-待审核, 2-已发布, 3-进行中, 4-已结束, 5-已拒绝
     */
    private Integer status;

    /**
     * 拒绝原因
     */
    private String rejectReason;

    /**
     * 展厅ID
     */
    private Long hallId;

    /**
     * 是否联展
     */
    private Integer isJoint;

    /**
     * 联展ID
     */
    private Long jointExhibitionId;

    /**
     * 每日开放时间（如：09:00-17:00）
     */
    @TableField("daily_open_time")
    private String dailyOpenTime;

    /**
     * 休息日（如：周一闭馆）
     */
    @TableField("closed_days")
    private String closedDays;

    /**
     * 策展人
     */
    @TableField("curator")
    private String curator;

    /**
     * 策展人寄语
     */
    @TableField("curator_note")
    private String curatorNote;

    /**
     * 参观须知
     */
    @TableField("visit_notice")
    private String visitNotice;

    /**
     * 展览主题
     */
    @TableField("theme")
    private String theme;

    /**
     * 展览亮点
     */
    @TableField("highlights")
    private String highlights;

    /**
     * 浏览次数
     */
    @TableField("view_count")
    private Integer viewCount;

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

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
