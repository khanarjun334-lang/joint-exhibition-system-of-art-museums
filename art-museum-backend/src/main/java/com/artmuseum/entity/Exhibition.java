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
     * 状态: 0-草稿, 1-已发布, 2-进行中, 3-已结束
     */
    private Integer status;

    /**
     * 是否联展
     */
    private Integer isJoint;

    /**
     * 联展ID
     */
    private Long jointExhibitionId;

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
