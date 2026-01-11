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
}
