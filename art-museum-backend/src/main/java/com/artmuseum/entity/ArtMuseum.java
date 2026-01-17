package com.artmuseum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 美术馆实体
 */
@Data
@TableName("biz_art_museum")
public class ArtMuseum implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 美术馆名称
     */
    private String name;

    /**
     * 美术馆简介
     */
    private String description;

    /**
     * 封面图片
     */
    private String coverImage;

    /**
     * 地址
     */
    private String address;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 开放时间描述
     */
    private String openTime;

    /**
     * 工作日开放时间
     */
    @TableField("weekday_open_time")
    private String weekdayOpenTime;

    /**
     * 周末开放时间
     */
    @TableField("weekend_open_time")
    private String weekendOpenTime;

    /**
     * 休息日
     */
    @TableField("closed_days")
    private String closedDays;

    /**
     * 节假日开放时间
     */
    @TableField("holiday_open_time")
    private String holidayOpenTime;

    /**
     * 设施列表（JSON格式）
     */
    @TableField("facilities")
    private String facilities;

    /**
     * 交通指南
     */
    @TableField("transportation")
    private String transportation;

    /**
     * 停车信息
     */
    @TableField("parking_info")
    private String parkingInfo;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 官网
     */
    @TableField("website")
    private String website;

    /**
     * 图片列表（JSON格式）
     */
    @TableField("images")
    private String images;

    /**
     * 状态: 0-关闭, 1-开放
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

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
