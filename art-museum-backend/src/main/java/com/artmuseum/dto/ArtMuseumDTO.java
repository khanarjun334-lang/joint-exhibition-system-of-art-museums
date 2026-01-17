package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 美术馆DTO
 */
@Data
public class ArtMuseumDTO {

    private Long id;

    @NotBlank(message = "美术馆名称不能为空")
    private String name;

    private String description;

    private String coverImage;

    private String address;

    private String phone;

    private String openTime;

    private Integer status;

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
}
