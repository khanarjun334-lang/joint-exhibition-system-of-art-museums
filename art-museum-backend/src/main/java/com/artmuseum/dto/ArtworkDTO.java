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
}
