package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class ArtistDTO {
    private Long id;

    @NotBlank(message = "艺术家姓名不能为空")
    private String name;

    private String nameEn;
    private String avatar;
    private String nationality;
    private String birthYear;
    private String deathYear;
    private String artStyle;
    private String biography;
    private String description;
    private String masterpieces;
    private Integer status;
}
