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

    private Integer status;

    private LocalDateTime createTime;
}
