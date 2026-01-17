package com.artmuseum.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 美术馆VO
 */
@Data
public class ArtMuseumVO {

    private Long id;

    private String name;

    private String description;

    private String coverImage;

    private String address;

    private String phone;

    private String openTime;

    /**
     * 工作日开放时间
     */
    private String weekdayOpenTime;

    /**
     * 周末开放时间
     */
    private String weekendOpenTime;

    /**
     * 休息日
     */
    private String closedDays;

    /**
     * 节假日开放时间
     */
    private String holidayOpenTime;

    /**
     * 设施列表（JSON格式）
     */
    private String facilities;

    /**
     * 交通指南
     */
    private String transportation;

    /**
     * 停车信息
     */
    private String parkingInfo;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 官网
     */
    private String website;

    /**
     * 图片列表（JSON格式）
     */
    private String images;

    /**
     * 设施列表（解析后）
     */
    private java.util.List<String> facilitiesList;

    /**
     * 图片列表（解析后）
     */
    private java.util.List<String> imagesList;

    private Integer status;

    private LocalDateTime createTime;
}
