package com.artmuseum.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class PageTemplateDTO {
    private Long id;

    @NotBlank(message = "模板名称不能为空")
    private String name;

    @NotBlank(message = "模板编码不能为空")
    private String code;

    @NotBlank(message = "模板类型不能为空")
    private String type;

    private String description;
    private String previewImage;
    private String fieldSchema;
    private Integer status;
    private Integer sort;
}
