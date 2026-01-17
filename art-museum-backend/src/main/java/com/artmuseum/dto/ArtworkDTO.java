package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 艺术品DTO
 */
@Data
public class ArtworkDTO {

    private Long id;

    @NotNull(message = "所属美术馆不能为空")
    private Long museumId;

    private Long categoryId;

    @NotBlank(message = "艺术品名称不能为空")
    private String name;

    private String author;

    private String era;

    private String material;

    private String size;

    private String description;

    private String coverImage;

    private String images;

    private Integer status;

    /**
     * 创作年份
     */
    private Integer creationYear;

    /**
     * 艺术流派
     */
    private String artStyle;

    /**
     * 收藏编号
     */
    private String collectionNo;

    /**
     * 实物状态（1-在库，2-展出中，3-借出，4-修复中）
     */
    private Integer physicalStatus;

    /**
     * 当前位置
     */
    private String currentLocation;
}
